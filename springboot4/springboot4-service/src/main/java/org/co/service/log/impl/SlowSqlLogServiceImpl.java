package org.co.service.log.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.co.framework.entity.SlowSqlLog;
import org.co.service.log.SlowSqlLogService;
import org.co.service.mapper.SlowSqlLogMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 慢SQL日志服务实现类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class SlowSqlLogServiceImpl extends ServiceImpl<SlowSqlLogMapper, SlowSqlLog> implements SlowSqlLogService {
    
    private static final Logger log = LoggerFactory.getLogger(SlowSqlLogServiceImpl.class);
    
    @Override
    @Async
    public void recordSlowSqlLog(SlowSqlLog slowSqlLog) {
        try {
            if (slowSqlLog.getCreateTime() == null) {
                slowSqlLog.setCreateTime(LocalDateTime.now());
            }
            this.save(slowSqlLog);
        } catch (Exception e) {
            log.error("记录慢SQL日志失败", e);
        }
    }
}

