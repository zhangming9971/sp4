package org.co.framework.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

/**
 * 密码工具
 * 
 * 用于密码加密和验证
 * 采用增强加密策略：
 * 1. 生成随机盐值
 * 2. 使用 PBKDF2 进行多次哈希迭代（加盐值 + 多次随机）
 * 3. 使用 BCrypt 再次加密（BCrypt 本身也内置盐值）
 * 
 * 存储格式：$enhanced$<salt_base64>:<pbkdf2_hash_base64>:<bcrypt_hash>
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Component
public class PasswordUtil {
    
    private static final Logger log = LoggerFactory.getLogger(PasswordUtil.class);
    
    /**
     * BCrypt 密码编码器（强度12，默认是10，更高的强度提供更好的安全性）
     */
    private final PasswordEncoder bcryptEncoder = new BCryptPasswordEncoder(12);
    
    /**
     * 安全随机数生成器
     */
    private final SecureRandom secureRandom = new SecureRandom();
    
    /**
     * PBKDF2 算法名称
     */
    private static final String PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256";
    
    /**
     * PBKDF2 盐值长度（字节）
     */
    private static final int SALT_LENGTH = 32;
    
    /**
     * PBKDF2 迭代次数（默认值，可通过配置覆盖）
     */
    @Value("${password.pbkdf2.iterations:10000}")
    private int pbkdf2Iterations;
    
    /**
     * PBKDF2 密钥长度（位）
     */
    private static final int KEY_LENGTH = 256;
    
    /**
     * 增强加密标识前缀
     */
    private static final String ENHANCED_PREFIX = "$enhanced$";
    
    /**
     * 是否启用增强加密（默认启用）
     */
    @Value("${password.enhanced:true}")
    private boolean enhancedEncryption;
    
    /**
     * 加密密码
     * 
     * 加密流程：
     * 1. 如果启用增强加密：
     *    - 生成随机盐值
     *    - 使用 PBKDF2 进行多次哈希迭代
     *    - 使用 BCrypt 再次加密 PBKDF2 结果
     *    - 将盐值、PBKDF2 哈希和 BCrypt 哈希组合存储
     * 2. 如果未启用增强加密：
     *    - 直接使用 BCrypt 加密
     * 
     * @param rawPassword 原始密码
     * @return 加密后的密码
     */
    public String encode(String rawPassword) {
        if (rawPassword == null || rawPassword.isEmpty()) {
            throw new IllegalArgumentException("密码不能为空");
        }
        
        if (enhancedEncryption) {
            return encodeEnhanced(rawPassword);
        } else {
            return bcryptEncoder.encode(rawPassword);
        }
    }
    
    /**
     * 增强加密（加盐值 + 多次哈希）
     * 
     * 存储格式：$enhanced$<salt_base64>:<pbkdf2_hash_base64>:<bcrypt_hash>
     * 
     * @param rawPassword 原始密码
     * @return 加密后的密码
     */
    private String encodeEnhanced(String rawPassword) {
        try {
            // 1. 生成随机盐值
            byte[] salt = generateSalt();
            
            // 2. 使用 PBKDF2 进行多次哈希迭代（加盐值 + 多次随机）
            byte[] pbkdf2Hash = pbkdf2Hash(rawPassword, salt, pbkdf2Iterations);
            
            // 3. 将 PBKDF2 哈希结果转换为字符串，使用 BCrypt 再次加密
            // BCrypt 本身也会添加自己的盐值，提供双重保护
            String pbkdf2HashBase64 = Base64.getEncoder().encodeToString(pbkdf2Hash);
            String bcryptHash = bcryptEncoder.encode(pbkdf2HashBase64);
            
            // 4. 将盐值、PBKDF2 哈希和 BCrypt 哈希组合存储
            // 格式：$enhanced$<salt_base64>:<pbkdf2_hash_base64>:<bcrypt_hash>
            String saltBase64 = Base64.getEncoder().encodeToString(salt);
            return ENHANCED_PREFIX + saltBase64 + ":" + pbkdf2HashBase64 + ":" + bcryptHash;
            
        } catch (Exception e) {
            log.error("增强加密失败，回退到 BCrypt", e);
            // 如果增强加密失败，回退到普通 BCrypt
            return bcryptEncoder.encode(rawPassword);
        }
    }
    
    /**
     * 验证密码
     * 
     * @param rawPassword     原始密码
     * @param encodedPassword 加密后的密码
     * @return 是否匹配
     */
    public boolean matches(String rawPassword, String encodedPassword) {
        if (rawPassword == null || encodedPassword == null) {
            return false;
        }
        
        // 检查是否是增强加密格式
        if (encodedPassword.startsWith(ENHANCED_PREFIX)) {
            return matchesEnhanced(rawPassword, encodedPassword);
        } else {
            // 普通 BCrypt 验证
            return bcryptEncoder.matches(rawPassword, encodedPassword);
        }
    }
    
    /**
     * 增强加密验证
     * 
     * @param rawPassword     原始密码
     * @param encodedPassword 加密后的密码
     * @return 是否匹配
     */
    private boolean matchesEnhanced(String rawPassword, String encodedPassword) {
        try {
            // 移除增强标识前缀
            String content = encodedPassword.substring(ENHANCED_PREFIX.length());
            
            // 解析存储格式：<salt_base64>:<pbkdf2_hash_base64>:<bcrypt_hash>
            String[] parts = content.split(":");
            if (parts.length != 3) {
                log.warn("增强加密格式错误: {}", encodedPassword);
                return false;
            }
            
            String saltBase64 = parts[0];
            String storedPbkdf2HashBase64 = parts[1];
            String storedBcryptHash = parts[2];
            
            // 1. 解码盐值
            byte[] salt = Base64.getDecoder().decode(saltBase64);
            
            // 2. 使用相同的盐值和迭代次数，重新计算 PBKDF2 哈希
            byte[] computedPbkdf2Hash = pbkdf2Hash(rawPassword, salt, pbkdf2Iterations);
            String computedPbkdf2HashBase64 = Base64.getEncoder().encodeToString(computedPbkdf2Hash);
            
            // 3. 比较 PBKDF2 哈希
            if (!storedPbkdf2HashBase64.equals(computedPbkdf2HashBase64)) {
                return false;
            }
            
            // 4. 验证 BCrypt 哈希（使用计算出的 PBKDF2 哈希）
            return bcryptEncoder.matches(computedPbkdf2HashBase64, storedBcryptHash);
            
        } catch (Exception e) {
            log.error("增强加密验证失败", e);
            return false;
        }
    }
    
    /**
     * 生成随机盐值
     * 
     * @return 盐值字节数组
     */
    private byte[] generateSalt() {
        byte[] salt = new byte[SALT_LENGTH];
        secureRandom.nextBytes(salt);
        return salt;
    }
    
    /**
     * PBKDF2 哈希（多次迭代，提供多次随机性）
     * 
     * @param password   密码
     * @param salt       盐值
     * @param iterations 迭代次数（多次随机）
     * @return 哈希结果
     */
    private byte[] pbkdf2Hash(String password, byte[] salt, int iterations) 
            throws NoSuchAlgorithmException, InvalidKeySpecException {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, KEY_LENGTH);
        SecretKeyFactory factory = SecretKeyFactory.getInstance(PBKDF2_ALGORITHM);
        return factory.generateSecret(spec).getEncoded();
    }
    
    /**
     * 设置 PBKDF2 迭代次数
     * 
     * @param iterations 迭代次数
     */
    public void setPbkdf2Iterations(int iterations) {
        this.pbkdf2Iterations = iterations;
    }
    
    /**
     * 设置是否启用增强加密
     * 
     * @param enabled 是否启用
     */
    public void setEnhancedEncryption(boolean enabled) {
        this.enhancedEncryption = enabled;
    }
}
