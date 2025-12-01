package org.co.framework.annotation;

import java.lang.annotation.*;

/**
 * 角色注解
 * 
 * 用于标记需要特定角色才能访问的方法
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequiresRole {
    
    /**
     * 角色编码（必填）
     * 支持多个角色，使用逗号分隔，满足任意一个即可
     * 例如：@RequiresRole("admin")
     * 例如：@RequiresRole({"admin", "manager"})
     */
    String[] value();
    
    /**
     * 逻辑关系：AND 或 OR
     * AND: 需要拥有所有角色
     * OR: 拥有任意一个角色即可（默认）
     */
    Logical logical() default Logical.OR;
    
    /**
     * 逻辑关系枚举
     */
    enum Logical {
        AND, OR
    }
}
