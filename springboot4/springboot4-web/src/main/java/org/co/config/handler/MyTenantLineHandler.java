package org.co.config.handler;

import com.baomidou.mybatisplus.extension.plugins.handler.TenantLineHandler;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.LongValue;
import org.co.config.properties.TenantProperties;
import org.co.framework.util.TenantContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 多租户处理器
 * 
 * 实现 TenantLineHandler 接口，自定义租户ID的获取方式
 * 可以通过 ThreadLocal、Request Header、JWT Token 等方式获取租户ID
 */
@Component
public class MyTenantLineHandler implements TenantLineHandler {

    @Autowired
    private TenantProperties tenantProperties;

    /**
     * 获取租户ID的表达式
     * 数据库表中需要包含此字段
     */
    @Override
    public Expression getTenantId() {
        // TenantContext 获取租户ID（由 PermissionInterceptor 设置）
        // 如果获取不到，返回默认值（系统租户）
        Long tenantId = TenantContext.getTenantId(1L);
        return new LongValue(tenantId);
    }

    /**
     * 获取租户ID字段名
     * 从配置文件中读取
     */
    @Override
    public String getTenantIdColumn() {
        return tenantProperties.getTenantIdColumn();
    }

    /**
     * 根据表名判断是否忽略多租户
     * 返回 true 表示忽略，false 表示不忽略
     * 从配置文件中读取忽略表列表
     */
    @Override
    public boolean ignoreTable(String tableName) {
        return tenantProperties.getIgnoreTables()
                .stream()
                .anyMatch(table -> table.equalsIgnoreCase(tableName));
    }

}

