package org.co.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.co.framework.entity.SysLoginRiskLog;
import org.co.service.SysLoginRiskLogService;
import org.co.service.mapper.SysLoginRiskLogMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 登录风险记录服务实现类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class SysLoginRiskLogServiceImpl extends ServiceImpl<SysLoginRiskLogMapper, SysLoginRiskLog> implements SysLoginRiskLogService {
    
    private static final Logger log = LoggerFactory.getLogger(SysLoginRiskLogServiceImpl.class);
    
    @Override
    @Async
    public void recordRiskLog(SysLoginRiskLog riskLog) {
        try {
            if (riskLog.getCreateTime() == null) {
                riskLog.setCreateTime(LocalDateTime.now());
            }
            this.save(riskLog);
        } catch (Exception e) {
            log.error("记录风险日志失败", e);
        }
    }
}

