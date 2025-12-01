package org.co.framework.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.co.framework.entity.SysOperateLog;
import org.co.framework.annotation.OperateLog;
import org.co.framework.util.IpUtil;
import org.co.framework.util.UserContext;
import org.co.common.service.ISysOperateLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

/**
 * 操作日志 AOP 切面
 * 
 * 处理 @OperateLog 注解，自动记录操作日志
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Aspect
@Component
public class OperateLogAspect {
    
    private static final Logger log = LoggerFactory.getLogger(OperateLogAspect.class);
    
    @Autowired(required = false)
    private ISysOperateLogService sysOperateLogService;
    
    @Autowired(required = false)
    private ObjectMapper objectMapper;
    
    /**
     * 环绕通知：在方法执行前后记录操作日志
     */
    @Around("@annotation(operateLog)")
    public Object around(ProceedingJoinPoint joinPoint, OperateLog operateLog) throws Throwable {
        long startTime = System.currentTimeMillis();
        SysOperateLog sysOperateLog = new SysOperateLog();
        Object result = null;
        Exception exception = null;
        
        try {
            // 获取请求信息
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            HttpServletRequest request = attributes != null ? attributes.getRequest() : null;
            
            // 设置基本信息
            sysOperateLog.setUserId(UserContext.getUserId());
            sysOperateLog.setUsername(UserContext.getUsername());
            sysOperateLog.setModule(operateLog.module());
            sysOperateLog.setOperateType(operateLog.operateType());
            sysOperateLog.setContent(operateLog.content());
            
            if (request != null) {
                sysOperateLog.setMethod(request.getMethod());
                sysOperateLog.setUrl(request.getRequestURI());
                sysOperateLog.setIp(IpUtil.getClientIp(request));
                sysOperateLog.setUserAgent(request.getHeader("User-Agent"));
                
                // 记录请求参数
                if (operateLog.recordParams()) {
                    sysOperateLog.setParams(getParams(joinPoint));
                }
            }
            
            // 执行目标方法
            result = joinPoint.proceed();
            
            // 记录返回结果
            if (operateLog.recordResult() && result != null) {
                sysOperateLog.setResult(getResult(result));
            }
            
            sysOperateLog.setStatus(1); // 成功
        } catch (Exception e) {
            exception = e;
            sysOperateLog.setStatus(0); // 失败
            sysOperateLog.setErrorMsg(e.getMessage());
            throw e;
        } finally {
            // 计算执行时间
            long executionTime = System.currentTimeMillis() - startTime;
            sysOperateLog.setExecutionTime(executionTime);
            sysOperateLog.setCreateTime(LocalDateTime.now());
            
            // 异步记录日志
            if (sysOperateLogService != null) {
                try {
                    sysOperateLogService.recordLog(sysOperateLog);
                } catch (Exception e) {
                    log.error("记录操作日志失败", e);
                }
            }
        }
        
        return result;
    }
    
    /**
     * 获取请求参数
     */
    private String getParams(ProceedingJoinPoint joinPoint) {
        try {
            Object[] args = joinPoint.getArgs();
            if (args == null || args.length == 0) {
                return null;
            }
            
            // 过滤掉 HttpServletRequest 和 HttpServletResponse
            Object[] filteredArgs = new Object[args.length];
            int index = 0;
            for (Object arg : args) {
                if (arg != null && 
                    !arg.getClass().getName().startsWith("jakarta.servlet") &&
                    !arg.getClass().getName().startsWith("org.springframework.web")) {
                    filteredArgs[index++] = arg;
                }
            }
            
            if (index == 0) {
                return null;
            }
            
            ObjectMapper mapper = objectMapper != null ? objectMapper : new ObjectMapper();
            return mapper.writeValueAsString(filteredArgs);
        } catch (Exception e) {
            log.warn("序列化请求参数失败", e);
            return null;
        }
    }
    
    /**
     * 获取返回结果
     */
    private String getResult(Object result) {
        try {
            ObjectMapper mapper = objectMapper != null ? objectMapper : new ObjectMapper();
            return mapper.writeValueAsString(result);
        } catch (Exception e) {
            log.warn("序列化返回结果失败", e);
            return result.toString();
        }
    }
    
}
