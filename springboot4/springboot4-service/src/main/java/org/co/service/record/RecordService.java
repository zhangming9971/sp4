package org.co.service.record;

import org.co.framework.pojo.PageParam;
import org.co.framework.pojo.PageResult;
import org.co.service.record.enums.RecordType;
import org.co.service.record.factory.RecordStrategyFactory;
import org.co.service.record.strategy.RecordStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 记录服务
 * 提供统一的记录服务入口，支持日志记录和资金记录等多种类型
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class RecordService {
    
    private static final Logger log = LoggerFactory.getLogger(RecordService.class);
    
    @Autowired
    private RecordStrategyFactory strategyFactory;
    
    /**
     * 记录数据（异步执行）
     * 
     * @param recordType 记录类型
     * @param record 记录数据
     * @param <T> 记录类型
     */
    public <T> void record(RecordType recordType, T record) {
        try {
            RecordStrategy<T> strategy = strategyFactory.getStrategy(recordType, (Class<T>) record.getClass());
            
            // 验证数据完整性
            if (!strategy.validate(record)) {
                log.warn("记录数据验证失败: recordType={}, record={}", recordType, record);
                return;
            }
            
            // 记录数据（异步执行）
            strategy.record(record);
        } catch (Exception e) {
            log.error("记录数据失败: recordType={}, record={}", recordType, record, e);
        }
    }
    
    /**
     * 查询记录
     * 
     * @param recordType 记录类型
     * @param pageParam 分页参数
     * @param conditions 查询条件
     * @param <T> 记录类型
     * @return 分页结果
     */
    @SuppressWarnings("unchecked")
    public <T> PageResult<T> query(RecordType recordType, PageParam pageParam, Map<String, Object> conditions) {
        try {
            RecordStrategy<?> strategy = strategyFactory.getStrategy(recordType);
            return (PageResult<T>) strategy.query(pageParam, conditions);
        } catch (Exception e) {
            log.error("查询记录失败: recordType={}", recordType, e);
            throw new RuntimeException("查询记录失败", e);
        }
    }
    
    /**
     * 清理指定时间之前的记录
     * 
     * @param recordType 记录类型
     * @param beforeTime 指定时间
     * @return 删除的记录数
     */
    public int clean(RecordType recordType, LocalDateTime beforeTime) {
        try {
            RecordStrategy<?> strategy = strategyFactory.getStrategy(recordType);
            return strategy.cleanBefore(beforeTime);
        } catch (Exception e) {
            log.error("清理记录失败: recordType={}, beforeTime={}", recordType, beforeTime, e);
            throw new RuntimeException("清理记录失败", e);
        }
    }
}

