package org.co.framework.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 慢 SQL 日志实体
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
@TableName("sys_slow_sql_log")
public class SlowSqlLog {

    /**
     * 主键ID
     */
    @com.baomidou.mybatisplus.annotation.TableId(type = IdType.AUTO)
    private Long id;

    /**
     * SQL 语句
     */
    private String sql;

    /**
     * SQL 参数（JSON 格式）
     */
    private String params;

    /**
     * 执行时间（毫秒）
     */
    private Long executionTime;

    /**
     * 慢 SQL 阈值（毫秒）
     */
    private Long slowSqlThreshold;

    /**
     * Mapper 方法全限定名
     */
    private String mapperMethod;

    /**
     * 执行时间（格式化）
     */
    private String executionTimeFormatted;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 备注
     */
    private String remark;
}
