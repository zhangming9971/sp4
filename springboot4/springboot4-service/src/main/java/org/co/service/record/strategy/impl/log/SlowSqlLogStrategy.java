package org.co.service.record.strategy.impl.log;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.co.framework.entity.SlowSqlLog;
import org.co.service.mapper.SlowSqlLogMapper;
import org.co.service.record.enums.RecordType;
import org.co.service.record.strategy.impl.AbstractRecordStrategy;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 慢SQL日志策略实现
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Component
public class SlowSqlLogStrategy extends AbstractRecordStrategy<SlowSqlLog, SlowSqlLogMapper> {
    
    @Override
    public RecordType getRecordType() {
        return RecordType.SLOW_SQL_LOG;
    }
    
    @Override
    protected com.baomidou.mybatisplus.core.toolkit.support.SFunction<SlowSqlLog, ?> getCreateTimeField() {
        return SlowSqlLog::getCreateTime;
    }
    
    @Override
    public void record(SlowSqlLog record) {
        // 设置创建时间
        if (record.getCreateTime() == null) {
            record.setCreateTime(LocalDateTime.now());
        }
        super.record(record);
    }
    
    @Override
    protected LambdaQueryWrapper<SlowSqlLog> buildQueryWrapper(Map<String, Object> conditions) {
        LambdaQueryWrapper<SlowSqlLog> wrapper = super.buildQueryWrapper(conditions);
        
        if (conditions != null) {
            if (conditions.containsKey("minExecutionTime")) {
                wrapper.ge(SlowSqlLog::getExecutionTime, conditions.get("minExecutionTime"));
            }
            if (conditions.containsKey("mapperMethod")) {
                wrapper.like(SlowSqlLog::getMapperMethod, conditions.get("mapperMethod"));
            }
        }
        
        return wrapper;
    }
}

