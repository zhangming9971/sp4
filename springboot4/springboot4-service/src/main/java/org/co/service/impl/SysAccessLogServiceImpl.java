package org.co.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.co.framework.entity.SysAccessLog;
import org.co.service.SysAccessLogService;
import org.co.service.mapper.SysAccessLogMapper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 系统访问日志服务实现类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class SysAccessLogServiceImpl extends ServiceImpl<SysAccessLogMapper, SysAccessLog> implements SysAccessLogService {
    
    @Override
    @Async
    public void recordLog(SysAccessLog log) {
        this.save(log);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int cleanLogsBefore(LocalDateTime beforeTime) {
        LambdaQueryWrapper<SysAccessLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.lt(SysAccessLog::getCreateTime, beforeTime);
        return this.remove(wrapper) ? 1 : 0;
    }
}
