package org.co.config.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.co.framework.entity.SysAccessLog;
import org.co.framework.util.IpUtil;
import org.co.framework.util.UserContext;
import org.co.service.record.RecordService;
import org.co.service.record.enums.RecordType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * 访问日志拦截
 * 
 * 记录所有API访问日志
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Component
public class AccessLogInterceptor implements HandlerInterceptor {
    
    private static final Logger log = LoggerFactory.getLogger(AccessLogInterceptor.class);
    
    @Autowired
    private RecordService recordService;
    
    @Autowired(required = false)
    private ObjectMapper objectMapper;
    
    /**
     * 排除的路径（不记录访问日志）
     */
    private static final List<String> EXCLUDE_PATHS = Arrays.asList(
        "/error",
        "/favicon.ico",
        "/swagger-ui",
        "/v3/api-docs",
        "/actuator"
    );
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 排除不需要记录的路径
        String path = request.getRequestURI();
        if (EXCLUDE_PATHS.stream().anyMatch(path::startsWith)) {
            return true;
        }
        
        // 记录开始时
        request.setAttribute("startTime", System.currentTimeMillis());
        return true;
    }
    
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 排除不需要记录的路径
        String path = request.getRequestURI();
        if (EXCLUDE_PATHS.stream().anyMatch(path::startsWith)) {
            return;
        }
        
        try {
            // 计算执行时间
            Long startTime = (Long) request.getAttribute("startTime");
            long executionTime = startTime != null ? System.currentTimeMillis() - startTime : 0;
            
            // 创建访问日志
            SysAccessLog accessLog = new SysAccessLog();
            accessLog.setUserId(UserContext.getUserId());
            accessLog.setUsername(UserContext.getUsername());
            accessLog.setMethod(request.getMethod());
            accessLog.setUrl(path);
            accessLog.setParams(getParams(request));
            accessLog.setStatusCode(response.getStatus());
            accessLog.setExecutionTime(executionTime);
            accessLog.setIp(IpUtil.getClientIp(request));
            accessLog.setUserAgent(request.getHeader("User-Agent"));
            accessLog.setReferer(request.getHeader("Referer"));
            accessLog.setCreateTime(LocalDateTime.now());
            
            // 使用统一记录服务记录日志（异步执行）
            recordService.record(RecordType.ACCESS_LOG, accessLog);
        } catch (Exception e) {
            log.error("记录访问日志失败", e);
        }
    }
    
    /**
     * 获取请求参数
     */
    private String getParams(HttpServletRequest request) {
        try {
            String method = request.getMethod();
            if ("GET".equals(method) || "DELETE".equals(method)) {
                return request.getQueryString();
            } else {
                // POST、PUT等请求的参数在请求体中，这里只记录简单的参数
                return null;
            }
        } catch (Exception e) {
            return null;
        }
    }
    
}


