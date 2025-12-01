package org.co.framework.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 限流配置属性
 * 
 * 从配置文件读取限流相关配置
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "rate-limit")
public class RateLimitProperties {
    
    /**
     * 是否启用全局IP限流
     */
    private boolean enabled = true;
    
    /**
     * 全局IP限流配置
     */
    private GlobalIpLimit globalIp = new GlobalIpLimit();
    
    /**
     * 登录接口限流配置
     */
    private LoginLimit login = new LoginLimit();
    
    /**
     * 注册接口限流配置
     */
    private RegisterLimit register = new RegisterLimit();
    
    /**
     * 全局IP限流配置
     */
    @Data
    public static class GlobalIpLimit {
        /**
         * 时间窗口内允许的最大请求数
         */
        private int limit = 100;
        
        /**
         * 时间窗口（秒）
         */
        private int window = 60;
        
        /**
         * 限流提示信息
         */
        private String message = "请求过于频繁，请稍后再试";
    }
    
    /**
     * 登录接口限流配置
     */
    @Data
    public static class LoginLimit {
        /**
         * 时间窗口内允许的最大请求数
         */
        private int limit = 5;
        
        /**
         * 时间窗口（秒）
         */
        private int window = 60;
        
        /**
         * 限流提示信息
         */
        private String message = "登录请求过于频繁，请稍后再试";
        
        /**
         * 登录接口路径（支持多个，用逗号分隔）
         */
        private String paths = "/admin/auth/login,/api/h5/auth/login,/api/auth/login";
    }
    
    /**
     * 注册接口限流配置
     */
    @Data
    public static class RegisterLimit {
        /**
         * 时间窗口内允许的最大请求数
         */
        private int limit = 3;
        
        /**
         * 时间窗口（秒）
         */
        private int window = 60;
        
        /**
         * 限流提示信息
         */
        private String message = "注册请求过于频繁，请稍后再试";
        
        /**
         * 注册接口路径（支持多个，用逗号分隔）
         */
        private String paths = "/api/h5/user/register";
    }
}
