package org.co.framework.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 限流注解
 * 
 * 用于防止DDOS和CC攻击，限制接口访问频率
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimit {
    
    /**
     * 限流key，支持SpEL表达式
     * 默认使用：方法名 + IP地址
     * 
     * @return 限流key
     */
    String key() default "";
    
    /**
     * 时间窗口（秒）
     * 如果为 0，则从配置文件读取默认值
     * 
     * @return 时间窗口
     */
    int window() default 0;
    
    /**
     * 时间窗口内允许的最大请求数
     * 如果为 0，则从配置文件读取默认值
     * 
     * @return 最大请求数
     */
    int limit() default 0;
    
    /**
     * 限流类型
     * 
     * @return 限流类型
     */
    LimitType type() default LimitType.IP;
    
    /**
     * 限流提示信息
     * 如果为空，则从配置文件读取默认值
     * 
     * @return 提示信息
     */
    String message() default "";
    
    /**
     * 限流类型枚举
     */
    enum LimitType {
        /**
         * 根据IP限流
         */
        IP,
        
        /**
         * 根据用户ID限流
         */
        USER,
        
        /**
         * 根据IP+用户ID限流
         */
        IP_USER,
        
        /**
         * 全局限流（所有请求共享）
         */
        GLOBAL
    }
}
