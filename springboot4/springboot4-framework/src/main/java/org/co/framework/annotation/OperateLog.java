package org.co.framework.annotation;

import java.lang.annotation.*;

/**
 * 操作日志注解
 * 
 * 用于标记需要记录操作日志的方法
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OperateLog {
    
    /**
     * 操作模块
     */
    String module() default "";
    
    /**
     * 操作类型（CREATE, UPDATE, DELETE, QUERY, EXPORT, IMPORT等）
     */
    String operateType() default "";
    
    /**
     * 操作内容
     */
    String content() default "";
    
    /**
     * 是否记录请求参数
     */
    boolean recordParams() default true;
    
    /**
     * 是否记录返回结果
     */
    boolean recordResult() default false;
}


