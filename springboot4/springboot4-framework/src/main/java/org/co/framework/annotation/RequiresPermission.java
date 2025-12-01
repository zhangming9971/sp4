package org.co.framework.annotation;

import java.lang.annotation.*;

/**
 * 权限注解
 * 
 * 用于标记需要特定权限才能访问的方法
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequiresPermission {
    
    /**
     * 权限编码（必填）
     * 支持多个权限，使用逗号分隔，满足任意一个即可
     * 例如：@RequiresPermission("system:user:add")
     * 例如：@RequiresPermission({"system:user:add", "system:user:edit"})
     */
    String[] value();
    
    /**
     * 逻辑关系：AND 或 OR
     * AND: 需要拥有所有权限
     * OR: 拥有任意一个权限即可（默认）
     */
    Logical logical() default Logical.OR;
    
    /**
     * 逻辑关系枚举
     */
    enum Logical {
        AND, OR
    }
}
