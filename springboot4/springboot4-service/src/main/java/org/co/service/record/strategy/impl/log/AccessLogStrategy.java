package org.co.service.record.strategy.impl.log;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.co.framework.entity.SysAccessLog;
import org.co.service.mapper.SysAccessLogMapper;
import org.co.service.record.enums.RecordType;
import org.co.service.record.strategy.impl.AbstractRecordStrategy;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 访问日志策略实现
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Component
public class AccessLogStrategy extends AbstractRecordStrategy<SysAccessLog, SysAccessLogMapper> {
    
    @Override
    public RecordType getRecordType() {
        return RecordType.ACCESS_LOG;
    }
    
    @Override
    protected com.baomidou.mybatisplus.core.toolkit.support.SFunction<SysAccessLog, ?> getCreateTimeField() {
        return SysAccessLog::getCreateTime;
    }
    
    @Override
    protected LambdaQueryWrapper<SysAccessLog> buildQueryWrapper(Map<String, Object> conditions) {
        LambdaQueryWrapper<SysAccessLog> wrapper = super.buildQueryWrapper(conditions);
        
        if (conditions != null) {
            if (conditions.containsKey("userId")) {
                wrapper.eq(SysAccessLog::getUserId, conditions.get("userId"));
            }
            if (conditions.containsKey("method")) {
                wrapper.eq(SysAccessLog::getMethod, conditions.get("method"));
            }
            if (conditions.containsKey("url")) {
                wrapper.like(SysAccessLog::getUrl, conditions.get("url"));
            }
            if (conditions.containsKey("statusCode")) {
                wrapper.eq(SysAccessLog::getStatusCode, conditions.get("statusCode"));
            }
        }
        
        return wrapper;
    }
}

