package org.co.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 慢SQL配置属性
 * 
 * 从配置文件中读取慢SQL相关配置
 * 配置前缀: slow-sql
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "slow-sql")
public class SlowSqlProperties {

    /**
     * 慢SQL阈值（毫秒）
     * 默认: 1000ms
     */
    private Long threshold = 1000L;

    /**
     * 是否启用慢SQL拦截
     * 默认: true
     */
    private Boolean enabled = true;

    /**
     * 是否保存到数据库
     * 默认: false
     */
    private Boolean saveToDatabase = false;

    /**
     * 是否记录到日志文件
     * 默认: true
     */
    private Boolean logToFile = true;

    /**
     * 日志文件路径
     * 默认: slow-sql.log
     */
    private String logFilePath = "slow-sql.log";
}
