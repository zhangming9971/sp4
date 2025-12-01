package org.co.config.handler;

import com.baomidou.mybatisplus.extension.plugins.handler.TableNameHandler;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 动态表名处理器
 * 
 * 用于实现分表、分库等场景
 * 可以根据业务规则动态修改表名
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Component
public class MyDynamicTableNameHandler implements TableNameHandler {

    /**
     * 动态表名映射
     * key: 原始表名, value: 动态表名
     */
    private static final ThreadLocal<Map<String, String>> TABLE_NAME_MAP = new ThreadLocal<>();

    /**
     * 根据原始表名获取动态表名
     * 
     * @param sql SQL 语句
     * @param tableName 原始表名
     * @return 动态表名
     */
    @Override
    public String dynamicTableName(String sql, String tableName) {
        Map<String, String> tableNameMap = TABLE_NAME_MAP.get();
        if (tableNameMap != null && tableNameMap.containsKey(tableName)) {
            return tableNameMap.get(tableName);
        }
        
        // 示例：根据年份分表
        // if ("user".equals(tableName)) {
        //     int year = LocalDate.now().getYear();
        //     return tableName + "_" + year;
        // }
        
        // 默认返回原表名
        return tableName;
    }

    /**
     * 设置动态表名映射
     * 在业务代码中调用此方法设置表名映射
     * 
     * @param originalTableName 原始表名
     * @param dynamicTableName 动态表名
     */
    public static void setTableName(String originalTableName, String dynamicTableName) {
        Map<String, String> tableNameMap = TABLE_NAME_MAP.get();
        if (tableNameMap == null) {
            tableNameMap = new HashMap<>();
            TABLE_NAME_MAP.set(tableNameMap);
        }
        tableNameMap.put(originalTableName, dynamicTableName);
    }

    /**
     * 清除动态表名映射
     * 建议在请求结束后调用，避免内存泄漏
     */
    public static void clearTableName() {
        TABLE_NAME_MAP.remove();
    }
}
