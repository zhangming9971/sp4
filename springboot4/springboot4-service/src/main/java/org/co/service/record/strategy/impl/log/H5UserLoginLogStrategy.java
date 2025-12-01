package org.co.service.record.strategy.impl.log;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.co.framework.entity.H5UserLoginLog;
import org.co.service.mapper.H5UserLoginLogMapper;
import org.co.service.record.enums.RecordType;
import org.co.service.record.strategy.impl.AbstractRecordStrategy;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * H5用户登录日志策略实现
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Component
public class H5UserLoginLogStrategy extends AbstractRecordStrategy<H5UserLoginLog, H5UserLoginLogMapper> {
    
    @Override
    public RecordType getRecordType() {
        return RecordType.H5_USER_LOGIN_LOG;
    }
    
    @Override
    protected com.baomidou.mybatisplus.core.toolkit.support.SFunction<H5UserLoginLog, ?> getCreateTimeField() {
        return H5UserLoginLog::getCreateTime;
    }
    
    @Override
    public void record(H5UserLoginLog record) {
        // 设置登录时间
        if (record.getLoginTime() == null) {
            record.setLoginTime(LocalDateTime.now());
        }
        super.record(record);
    }
    
    @Override
    protected LambdaQueryWrapper<H5UserLoginLog> buildQueryWrapper(Map<String, Object> conditions) {
        LambdaQueryWrapper<H5UserLoginLog> wrapper = super.buildQueryWrapper(conditions);
        
        if (conditions != null) {
            if (conditions.containsKey("userId")) {
                wrapper.eq(H5UserLoginLog::getUserId, conditions.get("userId"));
            }
            if (conditions.containsKey("account")) {
                wrapper.like(H5UserLoginLog::getAccount, conditions.get("account"));
            }
            if (conditions.containsKey("loginType")) {
                wrapper.eq(H5UserLoginLog::getLoginType, conditions.get("loginType"));
            }
            if (conditions.containsKey("status")) {
                wrapper.eq(H5UserLoginLog::getStatus, conditions.get("status"));
            }
        }
        
        return wrapper;
    }
}

