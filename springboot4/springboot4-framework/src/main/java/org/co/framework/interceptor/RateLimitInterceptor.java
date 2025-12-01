package org.co.framework.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.co.framework.config.RateLimitProperties;
import org.co.framework.exception.BusinessException;
import org.co.framework.util.IpUtil;
import org.co.framework.util.RateLimitUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * IP限流拦截器
 * 
 * 全局IP限流，防止DDOS攻击
 * 在Controller方法执行前进行限流检查
 * 限流配置从配置文件读取
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Component
public class RateLimitInterceptor implements HandlerInterceptor {
    
    private static final Logger log = LoggerFactory.getLogger(RateLimitInterceptor.class);
    
    @Autowired
    private RateLimitUtil rateLimitUtil;
    
    @Autowired
    private RateLimitProperties rateLimitProperties;
    
    /**
     * 登录接口路径集合（从配置读取）
     */
    private Set<String> loginPaths;
    
    /**
     * 注册接口路径集合（从配置读取）
     */
    private Set<String> registerPaths;
    
    /**
     * 初始化登录和注册接口路径集合
     */
    private void initPaths() {
        if (loginPaths == null) {
            loginPaths = new HashSet<>();
            if (StringUtils.hasText(rateLimitProperties.getLogin().getPaths())) {
                String[] paths = rateLimitProperties.getLogin().getPaths().split(",");
                loginPaths.addAll(Arrays.asList(paths));
            }
        }
        
        if (registerPaths == null) {
            registerPaths = new HashSet<>();
            if (StringUtils.hasText(rateLimitProperties.getRegister().getPaths())) {
                String[] paths = rateLimitProperties.getRegister().getPaths().split(",");
                registerPaths.addAll(Arrays.asList(paths));
            }
        }
    }
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 如果未启用限流，直接通过
        if (!rateLimitProperties.isEnabled()) {
            return true;
        }
        
        // 初始化路径集合
        initPaths();
        
        String uri = request.getRequestURI();
        String ip = IpUtil.getClientIp(request);
        
        // 跳过静态资源
        if (isStaticResource(uri)) {
            return true;
        }
        
        // 登录接口使用更严格的限流
        if (isLoginEndpoint(uri)) {
            RateLimitProperties.LoginLimit loginConfig = rateLimitProperties.getLogin();
            String loginKey = "rate_limit:global:login:ip:" + ip;
            boolean allowed = rateLimitUtil.tryAcquire(loginKey, loginConfig.getLimit(), loginConfig.getWindow());
            if (!allowed) {
                log.warn("登录接口限流触发: ip={}, uri={}, limit={}, window={}", 
                        ip, uri, loginConfig.getLimit(), loginConfig.getWindow());
                throw new BusinessException(429, loginConfig.getMessage());
            }
            return true;
        }
        
        // 注册接口使用更严格的限流
        if (isRegisterEndpoint(uri)) {
            RateLimitProperties.RegisterLimit registerConfig = rateLimitProperties.getRegister();
            String registerKey = "rate_limit:global:register:ip:" + ip;
            boolean allowed = rateLimitUtil.tryAcquire(registerKey, registerConfig.getLimit(), registerConfig.getWindow());
            if (!allowed) {
                log.warn("注册接口限流触发: ip={}, uri={}, limit={}, window={}", 
                        ip, uri, registerConfig.getLimit(), registerConfig.getWindow());
                throw new BusinessException(429, registerConfig.getMessage());
            }
            return true;
        }
        
        // 其他接口使用全局IP限流
        RateLimitProperties.GlobalIpLimit globalConfig = rateLimitProperties.getGlobalIp();
        String globalKey = "rate_limit:global:ip:" + ip;
        boolean allowed = rateLimitUtil.tryAcquire(globalKey, globalConfig.getLimit(), globalConfig.getWindow());
        if (!allowed) {
            log.warn("全局IP限流触发: ip={}, uri={}, limit={}, window={}", 
                    ip, uri, globalConfig.getLimit(), globalConfig.getWindow());
            throw new BusinessException(429, globalConfig.getMessage());
        }
        
        return true;
    }
    
    /**
     * 判断是否为静态资源
     */
    private boolean isStaticResource(String uri) {
        return uri.startsWith("/static/") ||
               uri.startsWith("/css/") ||
               uri.startsWith("/js/") ||
               uri.startsWith("/images/") ||
               uri.startsWith("/favicon.ico") ||
               uri.startsWith("/error") ||
               uri.startsWith("/swagger-ui") ||
               uri.startsWith("/v3/api-docs");
    }
    
    /**
     * 判断是否为登录接口
     */
    private boolean isLoginEndpoint(String uri) {
        if (loginPaths == null) {
            initPaths();
        }
        // 检查精确匹配
        if (loginPaths.contains(uri)) {
            return true;
        }
        // 检查路径匹配
        for (String path : loginPaths) {
            if (uri.startsWith(path) || uri.endsWith(path)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 判断是否为注册接口
     */
    private boolean isRegisterEndpoint(String uri) {
        if (registerPaths == null) {
            initPaths();
        }
        // 检查精确匹配
        if (registerPaths.contains(uri)) {
            return true;
        }
        // 检查路径匹配
        for (String path : registerPaths) {
            if (uri.startsWith(path) || uri.endsWith(path)) {
                return true;
            }
        }
        return false;
    }
}
