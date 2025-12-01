package org.co.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.co.framework.entity.H5UserLoginLog;

import java.time.LocalDateTime;

/**
 * H5用户登录日志服务接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface H5UserLoginLogService extends IService<H5UserLoginLog> {
    
    /**
     * 记录登录日志
     * 
     * @param log 登录日志
     */
    void recordLoginLog(H5UserLoginLog log);
    
    /**
     * 记录登录成功日志
     * 
     * @param userId 用户ID
     * @param username 用户名
     * @param account 登录账号
     * @param loginType 登录方式
     * @param loginIp 登录IP
     * @param userAgent 用户代理
     */
    void recordLoginSuccess(Long userId, String username, String account, String loginType, 
                           String loginIp, String userAgent);
    
    /**
     * 记录登录失败日志
     * 
     * @param account 登录账号
     * @param loginType 登录方式
     * @param loginIp 登录IP
     * @param userAgent 用户代理
     * @param failureReason 失败原因
     */
    void recordLoginFailure(String account, String loginType, String loginIp, 
                           String userAgent, String failureReason);
    
    /**
     * 记录登出日志
     * 
     * @param userId 用户ID
     * @param loginTime 登录时间
     */
    void recordLogout(Long userId, LocalDateTime loginTime);
    
    /**
     * 清理指定时间之前的日志
     * 
     * @param days 天数（删除N天前的日志）
     * @return 删除的记录数
     */
    int cleanLogsBefore(int days);
}
