package org.co.framework.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.co.framework.annotation.DistributedLock;
import org.co.framework.util.RedissonUtil;
import org.redisson.api.RLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;

/**
 * 分布式锁 AOP 切面
 * 
 * 处理 @DistributedLock 注解，支持 EL 表达式动态生成锁的 key
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Aspect
@Component
public class DistributedLockAspect {

    private static final Logger log = LoggerFactory.getLogger(DistributedLockAspect.class);

    @Autowired
    private RedissonUtil redissonUtil;

    /**
     * SpEL 表达式解析器
     */
    private final ExpressionParser parser = new SpelExpressionParser();

    /**
     * 参数名发现器（用于获取方法参数名）
     */
    private final DefaultParameterNameDiscoverer nameDiscoverer = new DefaultParameterNameDiscoverer();

    /**
     * 环绕通知：在方法执行前后加锁和解锁
     */
    @Around("@annotation(distributedLock)")
    public Object around(ProceedingJoinPoint joinPoint, DistributedLock distributedLock) throws Throwable {
        // 解析锁的 key（支持 EL 表达式）
        String lockKey = parseKey(distributedLock.key(), joinPoint);
        
        // 获取锁对象
        RLock lock = redissonUtil.getLock(lockKey);
        
        // 获取锁配置
        long waitTime = distributedLock.waitTime();
        long leaseTime = distributedLock.leaseTime();
        TimeUnit timeUnit = distributedLock.timeUnit();
        boolean throwExceptionIfFailed = distributedLock.throwExceptionIfFailed();
        
        boolean lockAcquired = false;
        try {
            // 尝试获取锁
            if (waitTime == 0) {
                // 不等待，立即尝试获取
                lockAcquired = lock.tryLock();
            } else if (waitTime == -1) {
                // 一直等待直到获取到锁
                if (leaseTime == -1) {
                    lock.lock();
                } else {
                    lock.lock(leaseTime, timeUnit);
                }
                lockAcquired = true;
            } else {
                // 等待指定时间
                if (leaseTime == -1) {
                    lockAcquired = lock.tryLock(waitTime, timeUnit);
                } else {
                    lockAcquired = lock.tryLock(waitTime, leaseTime, timeUnit);
                }
            }

            if (lockAcquired) {
                log.debug("获取分布式锁成功: {}", lockKey);
                // 执行目标方法
                return joinPoint.proceed();
            } else {
                // 获取锁失败
                String errorMessage = parseKey(distributedLock.errorMessage(), joinPoint);
                log.warn("获取分布式锁失败: {}, 错误消息: {}", lockKey, errorMessage);
                
                if (throwExceptionIfFailed) {
                    throw new RuntimeException(errorMessage);
                } else {
                    // 不抛出异常，返回 null（仅对返回类型为 void 的方法有效）
                    MethodSignature signature = (MethodSignature) joinPoint.getSignature();
                    Method method = signature.getMethod();
                    Class<?> returnType = method.getReturnType();
                    if (returnType == void.class || returnType == Void.class) {
                        return null;
                    } else {
                        throw new RuntimeException(errorMessage);
                    }
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            String errorMessage = parseKey(distributedLock.errorMessage(), joinPoint);
            log.error("获取分布式锁被中断: {}, 错误消息: {}", lockKey, errorMessage, e);
            throw new RuntimeException(errorMessage, e);
        } finally {
            // 释放锁
            if (lockAcquired && lock.isHeldByCurrentThread()) {
                lock.unlock();
                log.debug("释放分布式锁: {}", lockKey);
            }
        }
    }

    /**
     * 解析 EL 表达式
     * 
     * @param keyExpression EL 表达式字符串
     * @param joinPoint     连接点
     * @return 解析后的字符串
     */
    private String parseKey(String keyExpression, ProceedingJoinPoint joinPoint) {
        try {
            // 如果 keyExpression 不包含 EL 表达式特征（如 #、$、{}），直接返回
            if (!keyExpression.contains("#") && !keyExpression.contains("$") && !keyExpression.contains("{")) {
                return keyExpression;
            }

            // 获取方法签名
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();
            
            // 获取方法参数名
            String[] paramNames = nameDiscoverer.getParameterNames(method);
            if (paramNames == null) {
                // 如果无法获取参数名，尝试使用反射（需要编译时保留参数名，或使用 -parameters 编译选项）
                paramNames = new String[method.getParameterCount()];
                for (int i = 0; i < paramNames.length; i++) {
                    paramNames[i] = "p" + i;
                }
            }

            // 获取方法参数值
            Object[] args = joinPoint.getArgs();

            // 创建评估上下文
            EvaluationContext context = new StandardEvaluationContext();
            
            // 将方法参数添加到上下文中
            for (int i = 0; i < paramNames.length; i++) {
                context.setVariable(paramNames[i], args[i]);
                // 同时支持 #p0, #p1, #p2 等格式
                context.setVariable("p" + i, args[i]);
            }

            // 解析表达式
            Expression expression = parser.parseExpression(keyExpression);
            Object value = expression.getValue(context);
            
            return value != null ? value.toString() : keyExpression;
        } catch (Exception e) {
            log.warn("解析 EL 表达式失败: {}, 使用原始字符串", keyExpression, e);
            return keyExpression;
        }
    }
}
