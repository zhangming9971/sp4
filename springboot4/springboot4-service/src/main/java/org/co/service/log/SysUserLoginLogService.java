package org.co.service.log;

import com.baomidou.mybatisplus.extension.service.IService;
import org.co.framework.entity.SysUserLoginLog;

/**
 * 系统用户登录日志服务接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface SysUserLoginLogService extends IService<SysUserLoginLog> {
    
    /**
     * 记录登录日志
     * 
     * @param loginLog 登录日志对象
     */
    void recordLoginLog(SysUserLoginLog loginLog);
    
    /**
     * 记录登出日志
     * 
     * @param userId 用户ID
     * @param loginTime 登录时间
     */
    void recordLogoutLog(Long userId, java.time.LocalDateTime loginTime);
}

