package org.co.common.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * H5用户注册请求DTO
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
public class H5RegisterRequest implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 用户名（3-20位字母、数字、下划线）
     */
    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 20, message = "用户名长度为3-20")
    private String username;
    
    /**
     * 密码（至少6位）
     */
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, message = "密码长度至少6位")
    private String password;
    
    /**
     * 确认密码
     */
    @NotBlank(message = "确认密码不能为空")
    private String confirmPassword;
    
    /**
     * 邮箱（可选）
     */
    private String email;
    
    /**
     * 手机号（可选）
     */
    private String phone;
    
    /**
     * 昵称（可选，默认为用户名）
     */
    private String nickname;
    
    /**
     * 代理邀请码（可选，用于绑定代理关系）
     */
    private String agentInviteCode;
    
    /**
     * 验证码（可选）
     */
    private String captcha;
    
    /**
     * 验证码key（可选）
     */
    private String captchaKey;
}
