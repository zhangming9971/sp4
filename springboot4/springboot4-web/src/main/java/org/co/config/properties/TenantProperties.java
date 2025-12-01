package org.co.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * 多租户配置属性
 * 
 * 从配置文件中读取多租户相关配置
 * 配置前缀: mybatis-plus.tenant
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "mybatis-plus.tenant")
public class TenantProperties {

    /**
     * 租户ID字段名
     * 默认: tenant_id
     */
    private String tenantIdColumn = "tenant_id";

    /**
     * 忽略多租户的表列表
     * 这些表不会添加租户ID条件
     */
    private List<String> ignoreTables = new ArrayList<>();

    /**
     * 默认忽略的表
     */
    public TenantProperties() {
        // 设置默认忽略的表
        ignoreTables.add("sys_config");
        ignoreTables.add("sys_dict");
        ignoreTables.add("sys_log");
    }
}

