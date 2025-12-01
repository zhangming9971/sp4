package org.co.service.record.strategy.impl.log;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.co.framework.entity.SysLoginRiskLog;
import org.co.service.mapper.SysLoginRiskLogMapper;
import org.co.service.record.enums.RecordType;
import org.co.service.record.strategy.impl.AbstractRecordStrategy;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 登录风险日志策略实现
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Component
public class LoginRiskLogStrategy extends AbstractRecordStrategy<SysLoginRiskLog, SysLoginRiskLogMapper> {
    
    @Override
    public RecordType getRecordType() {
        return RecordType.LOGIN_RISK_LOG;
    }
    
    @Override
    protected com.baomidou.mybatisplus.core.toolkit.support.SFunction<SysLoginRiskLog, ?> getCreateTimeField() {
        return SysLoginRiskLog::getCreateTime;
    }
    
    @Override
    protected LambdaQueryWrapper<SysLoginRiskLog> buildQueryWrapper(Map<String, Object> conditions) {
        LambdaQueryWrapper<SysLoginRiskLog> wrapper = super.buildQueryWrapper(conditions);
        
        if (conditions != null) {
            if (conditions.containsKey("userId")) {
                wrapper.eq(SysLoginRiskLog::getUserId, conditions.get("userId"));
            }
            if (conditions.containsKey("userType")) {
                wrapper.eq(SysLoginRiskLog::getUserType, conditions.get("userType"));
            }
            if (conditions.containsKey("riskType")) {
                wrapper.eq(SysLoginRiskLog::getRiskType, conditions.get("riskType"));
            }
            if (conditions.containsKey("riskLevel")) {
                wrapper.eq(SysLoginRiskLog::getRiskLevel, conditions.get("riskLevel"));
            }
            if (conditions.containsKey("handleStatus")) {
                wrapper.eq(SysLoginRiskLog::getHandleStatus, conditions.get("handleStatus"));
            }
        }
        
        return wrapper;
    }
}

