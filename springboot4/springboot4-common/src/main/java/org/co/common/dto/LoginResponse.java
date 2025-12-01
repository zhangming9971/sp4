package org.co.common.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 登录响应 DTO
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
public class LoginResponse implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 访问 Token
     */
    private String token;
    
    /**
     * 刷新 Token
     */
    private String refreshToken;
    
    /**
     * Token 过期时间（秒）
     */
    private Long expiresIn;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 昵称
     */
    private String nickname;
    
    /**
     * 头像URL
     */
    private String avatar;
}
