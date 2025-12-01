package org.co.service.log.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.co.framework.entity.SysUserLoginLog;
import org.co.service.log.SysUserLoginLogService;
import org.co.service.mapper.SysUserLoginLogMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * 系统用户登录日志服务实现类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class SysUserLoginLogServiceImpl extends ServiceImpl<SysUserLoginLogMapper, SysUserLoginLog> implements SysUserLoginLogService {
    
    private static final Logger log = LoggerFactory.getLogger(SysUserLoginLogServiceImpl.class);
    
    @Override
    @Async
    public void recordLoginLog(SysUserLoginLog loginLog) {
        try {
            if (loginLog.getLoginTime() == null) {
                loginLog.setLoginTime(LocalDateTime.now());
            }
            this.save(loginLog);
        } catch (Exception e) {
            log.error("记录登录日志失败", e);
        }
    }
    
    @Override
    @Async
    public void recordLogoutLog(Long userId, LocalDateTime loginTime) {
        try {
            if (userId == null || loginTime == null) {
                return;
            }
            
            // 查找最近的登录记录
            SysUserLoginLog loginLog = this.lambdaQuery()
                    .eq(SysUserLoginLog::getUserId, userId)
                    .eq(SysUserLoginLog::getStatus, 1)
                    .eq(SysUserLoginLog::getLoginTime, loginTime)
                    .orderByDesc(SysUserLoginLog::getCreateTime)
                    .last("LIMIT 1")
                    .one();
            
            if (loginLog != null) {
                LocalDateTime logoutTime = LocalDateTime.now();
                loginLog.setLogoutTime(logoutTime);
                
                // 计算会话时长
                if (loginLog.getLoginTime() != null) {
                    Duration duration = Duration.between(loginLog.getLoginTime(), logoutTime);
                    loginLog.setSessionDuration(duration.getSeconds());
                }
                
                this.updateById(loginLog);
            }
        } catch (Exception e) {
            log.error("记录登出日志失败", e);
        }
    }
}

