package org.co.server.config;

import org.co.config.interceptor.AccessLogInterceptor;
import org.co.config.interceptor.PermissionInterceptor;
import org.co.framework.interceptor.RateLimitInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Server Web MVC 配置
 * 统一配置 Admin 和 API 的拦截器和 CORS
 * 
 * 使用 @Order(1) 确保此配置优先于 Admin 和 API 模块的配置
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Configuration
@Order(1)
public class ServerWebMvcConfig implements WebMvcConfigurer {
    
    @Autowired(required = false)
    private RateLimitInterceptor rateLimitInterceptor;
    
    @Autowired(required = false)
    private AccessLogInterceptor accessLogInterceptor;
    
    @Autowired(required = false)
    private PermissionInterceptor permissionInterceptor;
    
    @Autowired
    private CorsProperties corsProperties;
    
    /**
     * 配置 CORS（跨域资源共享）
     * 从配置文件读取 CORS 配置
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // 如果 CORS 未启用，则不配置
        if (!corsProperties.isEnabled()) {
            return;
        }
        
        // 为每个路径模式配置 CORS
        for (String pathPattern : corsProperties.getPathPatterns()) {
            var registration = registry.addMapping(pathPattern);
            
            // 设置允许的源地址
            if (corsProperties.getAllowedOrigins() != null && !corsProperties.getAllowedOrigins().isEmpty()) {
                // 检查是否包含通配符
                String[] origins = corsProperties.getAllowedOrigins().stream()
                        .filter(StringUtils::hasText)
                        .toArray(String[]::new);
                if (origins.length > 0) {
                    registration.allowedOriginPatterns(origins);
                }
            }
            
            // 设置允许的 HTTP 方法
            if (corsProperties.getAllowedMethods() != null && !corsProperties.getAllowedMethods().isEmpty()) {
                registration.allowedMethods(corsProperties.getAllowedMethods().toArray(new String[0]));
            }
            
            // 设置允许的请求头
            if (corsProperties.getAllowedHeaders() != null && !corsProperties.getAllowedHeaders().isEmpty()) {
                registration.allowedHeaders(corsProperties.getAllowedHeaders().toArray(new String[0]));
            }
            
            // 设置是否允许凭证
            registration.allowCredentials(corsProperties.isAllowCredentials());
            
            // 设置预检请求缓存时间
            registration.maxAge(corsProperties.getMaxAge());
        }
    }
    
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 限流拦截器（优先级最高，最先执行，防止无效请求消耗资源）
        if (rateLimitInterceptor != null) {
            registry.addInterceptor(rateLimitInterceptor)
                    .addPathPatterns("/**")
                    .excludePathPatterns(
                            "/error",
                            "/favicon.ico",
                            "/swagger-ui/**",
                            "/v3/api-docs/**",
                            "/actuator/**",
                            "/static/**",
                            "/css/**",
                            "/js/**",
                            "/images/**"
                    )
                    .order(1);
        }
        
        // 访问日志拦截器（记录所有请求）
        if (accessLogInterceptor != null) {
            registry.addInterceptor(accessLogInterceptor)
                    .addPathPatterns("/**")
                    .excludePathPatterns(
                            "/error",
                            "/favicon.ico",
                            "/swagger-ui/**",
                            "/v3/api-docs/**",
                            "/actuator/**"
                    )
                    .order(2);
        }
        
        // 权限拦截器（验证Token、设置UserContext、检查权限）
        if (permissionInterceptor != null) {
            registry.addInterceptor(permissionInterceptor)
                    .addPathPatterns("/**")
                    .excludePathPatterns(
                            "/error",
                            "/favicon.ico",
                            "/swagger-ui/**",
                            "/v3/api-docs/**",
                            "/actuator/**",
                            // Admin 公开接口
                            "/admin/auth/login",
                            "/admin/auth/refresh",
                            // API 公开接口
                            "/api/auth/login",
                            "/api/auth/refresh",
                            "/api/public/**",
                            "/api/h5/user/register",
                            "/api/h5/user/login",
                            "/api/h5/user/check-username",
                            "/api/h5/user/check-email",
                            "/api/h5/user/check-phone",
                            "/api/h5/public/**",
                            "/api/h5/config/**"        // H5配置接口（公开，不需要登录）
                    )
                    .order(3);
        }
    }
}
