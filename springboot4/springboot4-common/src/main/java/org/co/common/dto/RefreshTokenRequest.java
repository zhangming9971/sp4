package org.co.common.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

/**
 * 刷新 Token 请求 DTO
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
public class RefreshTokenRequest implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 刷新 Token
     */
    @NotBlank(message = "刷新 Token 不能为空")
    private String refreshToken;
}


