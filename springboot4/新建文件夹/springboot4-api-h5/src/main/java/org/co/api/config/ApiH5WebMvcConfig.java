package org.co.api.config;

import org.co.config.interceptor.PermissionInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * H5 API Web MVC 配置
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Configuration
public class ApiH5WebMvcConfig implements WebMvcConfigurer {
    
    @Autowired
    private PermissionInterceptor permissionInterceptor;
    
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(permissionInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/error",
                        "/favicon.ico",
                        "/swagger-ui/**",
                        "/v3/api-docs/**",
                        "/api/h5/auth/login",      // 登录接口
                        "/api/h5/auth/refresh",    // 刷新 Token 接口
                        "/api/h5/public/**"        // 公开接口（不需要登录）
                );
    }
}


