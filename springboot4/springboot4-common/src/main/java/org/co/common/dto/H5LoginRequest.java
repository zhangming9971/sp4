package org.co.common.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

/**
 * H5用户登录请求DTO
 * 支持用户名、邮箱、手机号三种登录方式
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
public class H5LoginRequest implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 账号（用户名/邮箱/手机号）
     */
    @NotBlank(message = "账号不能为空")
    private String account;
    
    /**
     * 密码
     */
    @NotBlank(message = "密码不能为空")
    private String password;
    
    /**
     * 验证码（可选）
     */
    private String captcha;
    
    /**
     * 验证码key（可选）
     */
    private String captchaKey;
}


