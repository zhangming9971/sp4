package org.co.framework.annotation;

import java.lang.annotation.*;

/**
 * 登录注解
 * 
 * 用于标记需要登录才能访问的方法
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequiresLogin {
    
    /**
     * 是否必须登录（默认 true）
     */
    boolean required() default true;
}
