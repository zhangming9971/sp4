package org.co.framework.util;

/**
 * 租户上下文工具类
 * 
 * 用于存储当前请求的租户ID（基于 ThreadLocal）
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public class TenantContext {
    
    /**
     * 当前租户ID
     */
    private static final ThreadLocal<Long> TENANT_ID = new ThreadLocal<>();
    
    /**
     * 设置当前租户ID
     * 
     * @param tenantId 租户ID
     */
    public static void setTenantId(Long tenantId) {
        TENANT_ID.set(tenantId);
    }
    
    /**
     * 获取当前租户ID
     * 
     * @return 租户ID，如果不存在则返回null
     */
    public static Long getTenantId() {
        return TENANT_ID.get();
    }
    
    /**
     * 获取当前租户ID，如果不存在则返回默认值
     * 
     * @param defaultValue 默认值（通常是系统租户ID，如 1L）
     * @return 租户ID
     */
    public static Long getTenantId(Long defaultValue) {
        Long tenantId = TENANT_ID.get();
        return tenantId != null ? tenantId : defaultValue;
    }
    
    /**
     * 清除当前租户信息
     */
    public static void clear() {
        TENANT_ID.remove();
    }
}

