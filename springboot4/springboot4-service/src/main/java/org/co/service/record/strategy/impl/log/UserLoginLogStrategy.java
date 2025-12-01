package org.co.service.record.strategy.impl.log;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.co.framework.entity.SysUserLoginLog;
import org.co.service.mapper.SysUserLoginLogMapper;
import org.co.service.record.enums.RecordType;
import org.co.service.record.strategy.impl.AbstractRecordStrategy;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 用户登录日志策略实现
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Component
public class UserLoginLogStrategy extends AbstractRecordStrategy<SysUserLoginLog, SysUserLoginLogMapper> {
    
    @Override
    public RecordType getRecordType() {
        return RecordType.USER_LOGIN_LOG;
    }
    
    @Override
    protected com.baomidou.mybatisplus.core.toolkit.support.SFunction<SysUserLoginLog, ?> getCreateTimeField() {
        return SysUserLoginLog::getCreateTime;
    }
    
    @Override
    public void record(SysUserLoginLog record) {
        // 设置登录时间
        if (record.getLoginTime() == null) {
            record.setLoginTime(LocalDateTime.now());
        }
        super.record(record);
    }
    
    @Override
    protected LambdaQueryWrapper<SysUserLoginLog> buildQueryWrapper(Map<String, Object> conditions) {
        LambdaQueryWrapper<SysUserLoginLog> wrapper = super.buildQueryWrapper(conditions);
        
        if (conditions != null) {
            if (conditions.containsKey("userId")) {
                wrapper.eq(SysUserLoginLog::getUserId, conditions.get("userId"));
            }
            if (conditions.containsKey("username")) {
                wrapper.like(SysUserLoginLog::getUsername, conditions.get("username"));
            }
            if (conditions.containsKey("account")) {
                wrapper.like(SysUserLoginLog::getAccount, conditions.get("account"));
            }
            if (conditions.containsKey("loginIp")) {
                wrapper.like(SysUserLoginLog::getLoginIp, conditions.get("loginIp"));
            }
            if (conditions.containsKey("status")) {
                wrapper.eq(SysUserLoginLog::getStatus, conditions.get("status"));
            }
            if (conditions.containsKey("riskLevel")) {
                wrapper.eq(SysUserLoginLog::getRiskLevel, conditions.get("riskLevel"));
            }
        }
        
        return wrapper;
    }
}

