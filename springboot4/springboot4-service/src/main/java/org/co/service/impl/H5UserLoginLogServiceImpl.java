package org.co.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.co.framework.entity.H5UserLoginLog;
import org.co.framework.util.DeviceUtil;
import org.co.service.H5UserLoginLogService;
import org.co.service.mapper.H5UserLoginLogMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * H5用户登录日志服务实现类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class H5UserLoginLogServiceImpl extends ServiceImpl<H5UserLoginLogMapper, H5UserLoginLog> implements H5UserLoginLogService {
    
    private static final Logger log = LoggerFactory.getLogger(H5UserLoginLogServiceImpl.class);
    
    @Override
    @Async
    public void recordLoginLog(H5UserLoginLog loginLog) {
        try {
            if (loginLog.getLoginTime() == null) {
                loginLog.setLoginTime(LocalDateTime.now());
            }
            if (loginLog.getCreateTime() == null) {
                loginLog.setCreateTime(LocalDateTime.now());
            }
            if (loginLog.getUpdateTime() == null) {
                loginLog.setUpdateTime(LocalDateTime.now());
            }
            this.save(loginLog);
        } catch (Exception e) {
            log.error("记录H5用户登录日志失败", e);
        }
    }
    
    @Override
    @Async
    public void recordLoginSuccess(Long userId, String username, String account, String loginType, 
                                   String loginIp, String userAgent) {
        try {
            H5UserLoginLog loginLog = new H5UserLoginLog();
            loginLog.setUserId(userId);
            loginLog.setUsername(username);
            loginLog.setAccount(account);
            loginLog.setLoginType(loginType);
            loginLog.setLoginIp(loginIp);
            loginLog.setUserAgent(userAgent);
            loginLog.setStatus(1); // 成功
            
            // 解析设备和浏览器信息
            if (userAgent != null && !userAgent.isEmpty()) {
                loginLog.setDeviceType(DeviceUtil.getDeviceType(userAgent));
                loginLog.setBrowser(DeviceUtil.getBrowser(userAgent));
                loginLog.setOs(DeviceUtil.getOS(userAgent));
            }
            
            loginLog.setLoginTime(LocalDateTime.now());
            loginLog.setCreateTime(LocalDateTime.now());
            loginLog.setUpdateTime(LocalDateTime.now());
            
            this.save(loginLog);
        } catch (Exception e) {
            log.error("记录H5用户登录成功日志失败", e);
        }
    }
    
    @Override
    @Async
    public void recordLoginFailure(String account, String loginType, String loginIp, 
                                   String userAgent, String failureReason) {
        try {
            H5UserLoginLog loginLog = new H5UserLoginLog();
            loginLog.setAccount(account);
            loginLog.setLoginType(loginType);
            loginLog.setLoginIp(loginIp);
            loginLog.setUserAgent(userAgent);
            loginLog.setStatus(0); // 失败
            loginLog.setFailureReason(failureReason);
            
            // 解析设备和浏览器信息
            if (userAgent != null && !userAgent.isEmpty()) {
                loginLog.setDeviceType(DeviceUtil.getDeviceType(userAgent));
                loginLog.setBrowser(DeviceUtil.getBrowser(userAgent));
                loginLog.setOs(DeviceUtil.getOS(userAgent));
            }
            
            loginLog.setLoginTime(LocalDateTime.now());
            loginLog.setCreateTime(LocalDateTime.now());
            loginLog.setUpdateTime(LocalDateTime.now());
            
            this.save(loginLog);
        } catch (Exception e) {
            log.error("记录H5用户登录失败日志失败", e);
        }
    }
    
    @Override
    @Async
    public void recordLogout(Long userId, LocalDateTime loginTime) {
        try {
            // 查找最近的登录记录
            LambdaQueryWrapper<H5UserLoginLog> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(H5UserLoginLog::getUserId, userId)
                   .eq(H5UserLoginLog::getStatus, 1)
                   .isNull(H5UserLoginLog::getLogoutTime)
                   .orderByDesc(H5UserLoginLog::getLoginTime)
                   .last("LIMIT 1");
            
            H5UserLoginLog loginLog = this.getOne(wrapper);
            if (loginLog != null) {
                LocalDateTime logoutTime = LocalDateTime.now();
                loginLog.setLogoutTime(logoutTime);
                if (loginLog.getLoginTime() != null) {
                    long duration = java.time.Duration.between(loginLog.getLoginTime(), logoutTime).getSeconds();
                    loginLog.setSessionDuration(duration);
                }
                loginLog.setUpdateTime(logoutTime);
                this.updateById(loginLog);
            } else if (loginTime != null) {
                // 如果提供了登录时间，创建新的登出记录
                H5UserLoginLog logoutLog = new H5UserLoginLog();
                logoutLog.setUserId(userId);
                logoutLog.setStatus(1);
                logoutLog.setLoginTime(loginTime);
                LocalDateTime logoutTime = LocalDateTime.now();
                logoutLog.setLogoutTime(logoutTime);
                long duration = java.time.Duration.between(loginTime, logoutTime).getSeconds();
                logoutLog.setSessionDuration(duration);
                logoutLog.setCreateTime(LocalDateTime.now());
                logoutLog.setUpdateTime(LocalDateTime.now());
                this.save(logoutLog);
            }
        } catch (Exception e) {
            log.error("记录H5用户登出日志失败", e);
        }
    }
    
    @Override
    public int cleanLogsBefore(int days) {
        try {
            LocalDateTime beforeTime = LocalDateTime.now().minusDays(days);
            LambdaQueryWrapper<H5UserLoginLog> wrapper = new LambdaQueryWrapper<>();
            wrapper.lt(H5UserLoginLog::getCreateTime, beforeTime);
            long count = this.count(wrapper);
            if (count > 0) {
                this.remove(wrapper);
            }
            return (int) count;
        } catch (Exception e) {
            log.error("清理H5用户登录日志失败", e);
            return 0;
        }
    }
}
