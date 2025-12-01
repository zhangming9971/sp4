package org.co.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.co.framework.entity.SysUser2FA;

import java.util.Map;

/**
 * 用户2FA服务接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface SysUser2FAService extends IService<SysUser2FA> {
    
    /**
     * 生成2FA密钥和QR码
     * 
     * @param userId 用户ID
     * @param username 用户名
     * @param issuer 发行者（应用名称）
     * @return 包含密钥和QR码的信息
     */
    Map<String, Object> generateSecretKey(Long userId, String username, String issuer);
    
    /**
     * 启用2FA
     * 
     * @param userId 用户ID
     * @param secretKey 密钥
     * @param verificationCode 验证码（用于确认）
     * @return true-启用成功，false-启用失败
     */
    boolean enable2FA(Long userId, String secretKey, int verificationCode);
    
    /**
     * 禁用2FA
     * 
     * @param userId 用户ID
     */
    void disable2FA(Long userId);
    
    /**
     * 验证2FA验证码
     * 
     * @param userId 用户ID
     * @param code 验证码
     * @return true-验证通过，false-验证失败
     */
    boolean verifyCode(Long userId, int code);
    
    /**
     * 检查用户是否已启用2FA
     * 
     * @param userId 用户ID
     * @return true-已启用，false-未启用
     */
    boolean is2FAEnabled(Long userId);
    
    /**
     * 获取用户的2FA信息
     * 
     * @param userId 用户ID
     * @return 2FA信息（不包含密钥）
     */
    SysUser2FA get2FAInfo(Long userId);
}

