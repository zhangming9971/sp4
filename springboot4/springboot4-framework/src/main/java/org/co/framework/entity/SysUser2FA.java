package org.co.framework.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户2FA（双因素认证）实体类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user_2fa")
public class SysUser2FA extends BaseEntity {
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 2FA密钥（加密存储）
     */
    private String secretKey;
    
    /**
     * 是否启用：0-未启用，1-已启用
     */
    private Integer enabled;
    
    /**
     * 备用验证码（用于紧急情况，JSON数组格式，加密存储）
     */
    private String backupCodes;
    
    /**
     * 最后验证时间
     */
    private java.time.LocalDateTime lastVerifiedTime;
    
    /**
     * 备注
     */
    private String remark;
}

