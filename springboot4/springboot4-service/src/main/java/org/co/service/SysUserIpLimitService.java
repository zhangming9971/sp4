package org.co.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.co.framework.entity.SysUserIpLimit;

/**
 * 用户IP登录限制服务接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface SysUserIpLimitService extends IService<SysUserIpLimit> {
    
    /**
     * 检查IP是否允许登录
     * 
     * @param userId 用户ID
     * @param username 用户名
     * @param ip IP地址
     * @return true-允许登录，false-禁止登录
     */
    boolean isIpAllowed(Long userId, String username, String ip);
}

