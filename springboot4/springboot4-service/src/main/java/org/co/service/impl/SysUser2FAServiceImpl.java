package org.co.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.co.framework.entity.SysUser2FA;
import org.co.framework.util.GoogleAuthenticatorUtil;
import org.co.framework.util.PasswordUtil;
import org.co.service.SysUser2FAService;
import org.co.service.mapper.SysUser2FAMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户2FA服务实现类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class SysUser2FAServiceImpl extends ServiceImpl<SysUser2FAMapper, SysUser2FA> implements SysUser2FAService {
    
    private static final Logger log = LoggerFactory.getLogger(SysUser2FAServiceImpl.class);
    
    @Autowired
    private org.co.framework.util.AESUtil aesUtil;
    
    /**
     * 应用名称（用于生成QR码）
     */
    @Value("${app.name:SpringBoot4管理系统}")
    private String appName;
    
    @Override
    public Map<String, Object> generateSecretKey(Long userId, String username, String issuer) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 生成密钥和QR码URL
            Map<String, String> keyInfo = GoogleAuthenticatorUtil.generateSecretKeyWithQR(
                    username, issuer != null ? issuer : appName);
            
            String secretKey = keyInfo.get("secretKey");
            String qrCodeUrl = keyInfo.get("qrCodeUrl");
            
            // 生成QR码图片（Base64）
            String qrCodeBase64 = GoogleAuthenticatorUtil.generateQRCodeBase64(qrCodeUrl, 300, 300);
            
            // 生成备用验证码
            List<String> backupCodes = GoogleAuthenticatorUtil.generateBackupCodes(10);
            
            result.put("secretKey", secretKey);
            result.put("qrCodeUrl", qrCodeUrl);
            result.put("qrCodeBase64", qrCodeBase64);
            result.put("backupCodes", backupCodes);
            
            // 保存或更新2FA信息（未启用状态）
            SysUser2FA user2FA = this.lambdaQuery()
                    .eq(SysUser2FA::getUserId, userId)
                    .one();
            
            if (user2FA == null) {
                user2FA = new SysUser2FA();
                user2FA.setUserId(userId);
                user2FA.setUsername(username);
            }
            
            // 加密存储密钥
            user2FA.setSecretKey(aesUtil.encrypt(secretKey));
            
            // 加密存储备用验证码
            try {
                com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();
                String backupCodesJson = objectMapper.writeValueAsString(backupCodes);
                user2FA.setBackupCodes(aesUtil.encrypt(backupCodesJson));
            } catch (Exception e) {
                log.warn("序列化备用验证码失败: error={}", e.getMessage());
            }
            
            user2FA.setEnabled(0); // 未启用，需要验证后才能启用
            
            if (user2FA.getId() == null) {
                this.save(user2FA);
            } else {
                this.updateById(user2FA);
            }
            
        } catch (Exception e) {
            log.error("生成2FA密钥失败: userId={}, username={}, error={}", userId, username, e.getMessage());
            throw new RuntimeException("生成2FA密钥失败", e);
        }
        
        return result;
    }
    
    @Override
    public boolean enable2FA(Long userId, String secretKey, int verificationCode) {
        try {
            SysUser2FA user2FA = this.lambdaQuery()
                    .eq(SysUser2FA::getUserId, userId)
                    .one();
            
            if (user2FA == null) {
                log.warn("启用2FA失败：用户2FA信息不存在 - userId={}", userId);
                return false;
            }
            
            // 验证密钥和验证码
            if (!GoogleAuthenticatorUtil.verifyCode(secretKey, verificationCode)) {
                log.warn("启用2FA失败：验证码错误 - userId={}", userId);
                return false;
            }
            
            // 启用2FA
            user2FA.setEnabled(1);
            user2FA.setLastVerifiedTime(LocalDateTime.now());
            this.updateById(user2FA);
            
            log.info("启用2FA成功: userId={}", userId);
            return true;
        } catch (Exception e) {
            log.error("启用2FA失败: userId={}, error={}", userId, e.getMessage());
            return false;
        }
    }
    
    @Override
    public void disable2FA(Long userId) {
        try {
            SysUser2FA user2FA = this.lambdaQuery()
                    .eq(SysUser2FA::getUserId, userId)
                    .one();
            
            if (user2FA != null) {
                user2FA.setEnabled(0);
                this.updateById(user2FA);
                log.info("禁用2FA成功: userId={}", userId);
            }
        } catch (Exception e) {
            log.error("禁用2FA失败: userId={}, error={}", userId, e.getMessage());
        }
    }
    
    @Override
    public boolean verifyCode(Long userId, int code) {
        try {
            SysUser2FA user2FA = this.lambdaQuery()
                    .eq(SysUser2FA::getUserId, userId)
                    .eq(SysUser2FA::getEnabled, 1)
                    .one();
            
            if (user2FA == null) {
                // 未启用2FA，不需要验证
                return true;
            }
            
            // 解密密钥
            String secretKey = aesUtil.decrypt(user2FA.getSecretKey());
            
            // 验证TOTP验证码
            if (GoogleAuthenticatorUtil.verifyCode(secretKey, code)) {
                user2FA.setLastVerifiedTime(LocalDateTime.now());
                this.updateById(user2FA);
                return true;
            }
            
            // 如果TOTP验证失败，尝试备用验证码
            if (user2FA.getBackupCodes() != null && !user2FA.getBackupCodes().isEmpty()) {
                try {
                    String backupCodesEncrypted = user2FA.getBackupCodes();
                    String backupCodesJson = aesUtil.decrypt(backupCodesEncrypted);
                    
                    String updatedBackupCodes = GoogleAuthenticatorUtil.verifyBackupCode(backupCodesJson, String.valueOf(code));
                    
                    if (!updatedBackupCodes.equals(backupCodesJson)) {
                        // 备用验证码验证成功，更新备用验证码列表
                        user2FA.setBackupCodes(aesUtil.encrypt(updatedBackupCodes));
                        user2FA.setLastVerifiedTime(LocalDateTime.now());
                        this.updateById(user2FA);
                        return true;
                    }
                } catch (Exception e) {
                    log.warn("验证备用验证码失败: userId={}, error={}", userId, e.getMessage());
                }
            }
            
            return false;
        } catch (Exception e) {
            log.error("验证2FA验证码失败: userId={}, error={}", userId, e.getMessage());
            return false;
        }
    }
    
    @Override
    public boolean is2FAEnabled(Long userId) {
        try {
            SysUser2FA user2FA = this.lambdaQuery()
                    .eq(SysUser2FA::getUserId, userId)
                    .eq(SysUser2FA::getEnabled, 1)
                    .one();
            
            return user2FA != null;
        } catch (Exception e) {
            log.warn("检查2FA启用状态失败: userId={}, error={}", userId, e.getMessage());
            return false;
        }
    }
    
    @Override
    public SysUser2FA get2FAInfo(Long userId) {
        try {
            SysUser2FA user2FA = this.lambdaQuery()
                    .eq(SysUser2FA::getUserId, userId)
                    .one();
            
            if (user2FA != null) {
                // 不返回密钥和备用验证码（安全考虑）
                user2FA.setSecretKey(null);
                user2FA.setBackupCodes(null);
            }
            
            return user2FA;
        } catch (Exception e) {
            log.warn("获取2FA信息失败: userId={}, error={}", userId, e.getMessage());
            return null;
        }
    }
}

