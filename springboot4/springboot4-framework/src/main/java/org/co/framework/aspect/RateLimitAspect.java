package org.co.framework.aspect;

import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.co.framework.annotation.RateLimit;
import org.co.framework.config.RateLimitProperties;
import org.co.framework.exception.BusinessException;
import org.co.framework.util.IpUtil;
import org.co.framework.util.RateLimitUtil;
import org.co.framework.util.UserContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;

/**
 * 限流切面
 * 
 * 实现基于注解的接口限流功能，防止DDOS和CC攻击
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Aspect
@Component
@Order(1) // 优先级高于其他切面
public class RateLimitAspect {
    
    private static final Logger log = LoggerFactory.getLogger(RateLimitAspect.class);
    
    @Autowired
    private RateLimitUtil rateLimitUtil;
    
    @Autowired(required = false)
    private RateLimitProperties rateLimitProperties;
    
    @Around("@annotation(org.co.framework.annotation.RateLimit)")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        HttpServletRequest request = getRequest();
        if (request == null) {
            return point.proceed();
        }
        
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();
        RateLimit rateLimit = method.getAnnotation(RateLimit.class);
        
        if (rateLimit == null) {
            return point.proceed();
        }
        
        // 从注解或配置获取限流参数
        int limit = getLimit(rateLimit);
        int window = getWindow(rateLimit);
        String message = getMessage(rateLimit);
        
        // 构建限流key
        String key = buildKey(rateLimit, method, request);
        
        // 执行限流检查
        boolean allowed = rateLimitUtil.tryAcquire(key, limit, window);
        
        if (!allowed) {
            log.warn("限流触发: key={}, limit={}, window={}", key, limit, window);
            throw new BusinessException(429, message);
        }
        
        return point.proceed();
    }
    
    /**
     * 获取限流阈值（优先使用注解值，如果为0则从配置读取）
     */
    private int getLimit(RateLimit rateLimit) {
        if (rateLimit.limit() > 0) {
            return rateLimit.limit();
        }
        // 如果注解中limit为0，尝试从配置读取默认值
        if (rateLimitProperties != null) {
            return rateLimitProperties.getGlobalIp().getLimit();
        }
        return 100; // 默认值
    }
    
    /**
     * 获取时间窗口（优先使用注解值，如果为0则从配置读取）
     */
    private int getWindow(RateLimit rateLimit) {
        if (rateLimit.window() > 0) {
            return rateLimit.window();
        }
        // 如果注解中window为0，尝试从配置读取默认值
        if (rateLimitProperties != null) {
            return rateLimitProperties.getGlobalIp().getWindow();
        }
        return 60; // 默认值
    }
    
    /**
     * 获取提示信息（优先使用注解值，如果为空则从配置读取）
     */
    private String getMessage(RateLimit rateLimit) {
        if (rateLimit.message() != null && !rateLimit.message().isEmpty()) {
            return rateLimit.message();
        }
        // 如果注解中message为空，尝试从配置读取默认值
        if (rateLimitProperties != null) {
            return rateLimitProperties.getGlobalIp().getMessage();
        }
        return "请求过于频繁，请稍后再试"; // 默认值
    }
    
    /**
     * 构建限流key
     */
    private String buildKey(RateLimit rateLimit, Method method, HttpServletRequest request) {
        String key = rateLimit.key();
        
        // 如果指定了key，直接使用
        if (key != null && !key.isEmpty()) {
            return "rate_limit:" + key;
        }
        
        // 根据限流类型构建key
        String prefix = "rate_limit:" + method.getDeclaringClass().getName() + ":" + method.getName();
        
        switch (rateLimit.type()) {
            case IP:
                String ip = IpUtil.getClientIp(request);
                return prefix + ":ip:" + ip;
                
            case USER:
                Long userId = UserContext.getUserId();
                if (userId == null) {
                    // 如果没有用户ID，使用IP作为fallback
                    String fallbackIp = IpUtil.getClientIp(request);
                    return prefix + ":ip:" + fallbackIp;
                }
                return prefix + ":user:" + userId;
                
            case IP_USER:
                String userIp = IpUtil.getClientIp(request);
                Long userUserId = UserContext.getUserId();
                if (userUserId == null) {
                    return prefix + ":ip:" + userIp;
                }
                return prefix + ":ip:" + userIp + ":user:" + userUserId;
                
            case GLOBAL:
                return prefix + ":global";
                
            default:
                String defaultIp = IpUtil.getClientIp(request);
                return prefix + ":ip:" + defaultIp;
        }
    }
    
    /**
     * 获取HttpServletRequest
     */
    private HttpServletRequest getRequest() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                return attributes.getRequest();
            }
        } catch (Exception e) {
            log.warn("获取HttpServletRequest失败", e);
        }
        return null;
    }
}
