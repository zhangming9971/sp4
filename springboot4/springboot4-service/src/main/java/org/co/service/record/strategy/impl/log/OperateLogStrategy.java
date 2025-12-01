package org.co.service.record.strategy.impl.log;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.co.framework.entity.SysOperateLog;
import org.co.service.mapper.SysOperateLogMapper;
import org.co.service.record.enums.RecordType;
import org.co.service.record.strategy.impl.AbstractRecordStrategy;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 操作日志策略实现
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Component
public class OperateLogStrategy extends AbstractRecordStrategy<SysOperateLog, SysOperateLogMapper> {
    
    @Override
    public RecordType getRecordType() {
        return RecordType.OPERATE_LOG;
    }
    
    @Override
    protected com.baomidou.mybatisplus.core.toolkit.support.SFunction<SysOperateLog, ?> getCreateTimeField() {
        return SysOperateLog::getCreateTime;
    }
    
    @Override
    protected LambdaQueryWrapper<SysOperateLog> buildQueryWrapper(Map<String, Object> conditions) {
        LambdaQueryWrapper<SysOperateLog> wrapper = super.buildQueryWrapper(conditions);
        
        // 添加查询条件
        if (conditions != null) {
            if (conditions.containsKey("userId")) {
                wrapper.eq(SysOperateLog::getUserId, conditions.get("userId"));
            }
            if (conditions.containsKey("username")) {
                wrapper.like(SysOperateLog::getUsername, conditions.get("username"));
            }
            if (conditions.containsKey("module")) {
                wrapper.eq(SysOperateLog::getModule, conditions.get("module"));
            }
            if (conditions.containsKey("operateType")) {
                wrapper.eq(SysOperateLog::getOperateType, conditions.get("operateType"));
            }
            if (conditions.containsKey("status")) {
                wrapper.eq(SysOperateLog::getStatus, conditions.get("status"));
            }
        }
        
        return wrapper;
    }
}

