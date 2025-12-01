package org.co.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.co.framework.entity.SysOperateLog;
import org.co.service.SysOperateLogService;
import org.co.service.mapper.SysOperateLogMapper;
import org.co.service.record.RecordService;
import org.co.service.record.enums.RecordType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 系统操作日志服务实现类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class SysOperateLogServiceImpl extends ServiceImpl<SysOperateLogMapper, SysOperateLog> implements SysOperateLogService {
    
    @Autowired
    private RecordService recordService;
    
    @Override
    @Async
    public void recordLog(Object log) {
        if (log instanceof SysOperateLog) {
            // 使用统一记录服务记录日志（异步执行）
            recordService.record(RecordType.OPERATE_LOG, (SysOperateLog) log);
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int cleanLogsBefore(LocalDateTime beforeTime) {
        // 使用统一记录服务清理日志
        return recordService.clean(RecordType.OPERATE_LOG, beforeTime);
    }
}
