package org.co.config.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.plugin.*;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;
import org.co.config.properties.SlowSqlProperties;
import org.co.framework.entity.SlowSqlLog;
import org.co.service.log.SlowSqlLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Properties;

/**
 * 慢SQL拦截器
 * 拦截执行时间超过阈值的SQL，记录慢SQL日志
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Component
@Intercepts({
    @Signature(type = Executor.class, method = "update", args = {MappedStatement.class, Object.class}),
    @Signature(type = Executor.class, method = "query", args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class})
})
public class SlowSqlInterceptor implements Interceptor {

    private static final Logger log = LoggerFactory.getLogger(SlowSqlInterceptor.class);
    private static final Logger slowSqlLogger = LoggerFactory.getLogger("slow-sql");

    @Autowired(required = false)
    @Lazy
    private SlowSqlLogService slowSqlLogService;

    @Autowired
    private SlowSqlProperties slowSqlProperties;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        // 如果未启用，直接执行
        if (slowSqlProperties == null || !slowSqlProperties.getEnabled()) {
            return invocation.proceed();
        }

        MappedStatement mappedStatement = (MappedStatement) invocation.getArgs()[0];
        Object parameter = invocation.getArgs()[1];
        BoundSql boundSql = mappedStatement.getBoundSql(parameter);

        // 记录开始时间
        long startTime = System.currentTimeMillis();

        try {
            // 执行SQL
            Object result = invocation.proceed();

            // 计算执行时间
            long executionTime = System.currentTimeMillis() - startTime;
            Long threshold = slowSqlProperties.getThreshold();

            // 如果执行时间超过阈值，记录慢SQL
            if (executionTime >= threshold) {
                recordSlowSql(mappedStatement, boundSql, parameter, executionTime, threshold);
            }

            return result;
        } catch (Throwable e) {
            // 即使SQL执行失败，如果执行时间超过阈值，也记录慢SQL
            long executionTime = System.currentTimeMillis() - startTime;
            Long threshold = slowSqlProperties.getThreshold();
            if (executionTime >= threshold) {
                recordSlowSql(mappedStatement, boundSql, parameter, executionTime, threshold);
            }
            throw e;
        }
    }

    /**
     * 记录慢SQL
     */
    private void recordSlowSql(MappedStatement mappedStatement, BoundSql boundSql, Object parameter, 
                              long executionTime, Long threshold) {
        try {
            String sql = boundSql.getSql();
            String mapperMethod = mappedStatement.getId();
            String params = null;

            // 序列化参数
            try {
                if (parameter != null) {
                    params = objectMapper.writeValueAsString(parameter);
                }
            } catch (Exception e) {
                params = parameter != null ? parameter.toString() : null;
            }

            // 格式化执行时间
            String executionTimeFormatted = formatExecutionTime(executionTime);

            // 创建慢SQL日志对象
            SlowSqlLog slowSqlLog = new SlowSqlLog();
            slowSqlLog.setSql(sql);
            slowSqlLog.setParams(params);
            slowSqlLog.setExecutionTime(executionTime);
            slowSqlLog.setSlowSqlThreshold(threshold);
            slowSqlLog.setMapperMethod(mapperMethod);
            slowSqlLog.setExecutionTimeFormatted(executionTimeFormatted);
            slowSqlLog.setCreateTime(LocalDateTime.now());

            // 记录到日志文件
            if (slowSqlProperties.getLogToFile()) {
                slowSqlLogger.warn("慢SQL检测 - 执行时间: {}ms, 阈值: {}ms, Mapper: {}\nSQL: {}\n参数: {}", 
                    executionTime, threshold, mapperMethod, sql, params);
            }

            // 保存到数据库
            if (slowSqlProperties.getSaveToDatabase() && slowSqlLogService != null) {
                slowSqlLogService.recordSlowSqlLog(slowSqlLog);
            }
        } catch (Exception e) {
            log.error("记录慢SQL日志失败", e);
        }
    }

    /**
     * 格式化执行时间
     */
    private String formatExecutionTime(long executionTime) {
        if (executionTime < 1000) {
            return executionTime + "ms";
        } else if (executionTime < 60000) {
            return String.format("%.2fs", executionTime / 1000.0);
        } else {
            long minutes = executionTime / 60000;
            long seconds = (executionTime % 60000) / 1000;
            return String.format("%dm %ds", minutes, seconds);
        }
    }

    @Override
    public Object plugin(Object target) {
        return Plugin.wrap(target, this);
    }

    @Override
    public void setProperties(Properties properties) {
        // 可以在这里设置插件属性
    }
}
