package org.co.service.record.strategy.impl.log;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.co.framework.entity.SysErrorLog;
import org.co.service.mapper.SysErrorLogMapper;
import org.co.service.record.enums.RecordType;
import org.co.service.record.strategy.impl.AbstractRecordStrategy;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 错误日志策略实现
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Component
public class ErrorLogStrategy extends AbstractRecordStrategy<SysErrorLog, SysErrorLogMapper> {
    
    @Override
    public RecordType getRecordType() {
        return RecordType.ERROR_LOG;
    }
    
    @Override
    protected com.baomidou.mybatisplus.core.toolkit.support.SFunction<SysErrorLog, ?> getCreateTimeField() {
        return SysErrorLog::getCreateTime;
    }
    
    @Override
    protected LambdaQueryWrapper<SysErrorLog> buildQueryWrapper(Map<String, Object> conditions) {
        LambdaQueryWrapper<SysErrorLog> wrapper = super.buildQueryWrapper(conditions);
        
        if (conditions != null) {
            if (conditions.containsKey("userId")) {
                wrapper.eq(SysErrorLog::getUserId, conditions.get("userId"));
            }
            if (conditions.containsKey("errorType")) {
                wrapper.eq(SysErrorLog::getErrorType, conditions.get("errorType"));
            }
            if (conditions.containsKey("handleStatus")) {
                wrapper.eq(SysErrorLog::getHandleStatus, conditions.get("handleStatus"));
            }
        }
        
        return wrapper;
    }
}

