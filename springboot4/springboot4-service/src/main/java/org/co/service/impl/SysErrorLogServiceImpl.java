package org.co.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.co.framework.entity.SysErrorLog;
import org.co.service.SysErrorLogService;
import org.co.service.mapper.SysErrorLogMapper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 系统错误日志服务实现类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class SysErrorLogServiceImpl extends ServiceImpl<SysErrorLogMapper, SysErrorLog> implements SysErrorLogService {
    
    @Override
    @Async
    public void recordLog(SysErrorLog log) {
        this.save(log);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleError(Long id, String handler, String handleRemark) {
        SysErrorLog log = this.getById(id);
        if (log != null) {
            log.setHandleStatus(1);
            log.setHandler(handler);
            log.setHandleTime(LocalDateTime.now());
            log.setHandleRemark(handleRemark);
            this.updateById(log);
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int cleanLogsBefore(LocalDateTime beforeTime) {
        LambdaQueryWrapper<SysErrorLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.lt(SysErrorLog::getCreateTime, beforeTime);
        return this.remove(wrapper) ? 1 : 0;
    }
}
