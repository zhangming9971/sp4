package org.co.controller.api.h5;

import jakarta.validation.Valid;
import org.co.common.dto.BaseResponse;
import org.co.common.dto.H5LoginRequest;
import org.co.common.dto.LoginResponse;
import org.co.common.dto.RefreshTokenRequest;
import org.co.framework.annotation.RateLimit;
import org.co.framework.annotation.RequiresLogin;
import org.co.service.H5AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * H5 API 认证控制 *
 * 提供H5用户登录、登出、刷Token 等接 *
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/h5/auth")
public class H5AuthController {
    
    @Autowired
    private H5AuthService h5AuthService;
    
    /**
     * H5用户登录
     * 支持用户名、邮箱、手机号三种登录方式
     * 
     * @param request 登录请求
     * @param httpRequest HTTP请求（用于获取IP地址     * @return 登录响应
     */
    @PostMapping("/login")
    @RateLimit(limit = 5, window = 60, type = RateLimit.LimitType.IP, message = "登录请求过于频繁，请稍后再试")
    // 注意：登录接口的限流也可以通过拦截器配置，这里使用注解作为双重保护
    public BaseResponse<LoginResponse> login(@Valid @RequestBody H5LoginRequest request,
                                             jakarta.servlet.http.HttpServletRequest httpRequest) {
        LoginResponse response = h5AuthService.login(request, httpRequest);
        return BaseResponse.success(response);
    }
    
    /**
     * 刷新 Token
     * 
     * @param request 刷新 Token 请求
     * @return 登录响应
     */
    @PostMapping("/refresh")
    public BaseResponse<LoginResponse> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        LoginResponse response = h5AuthService.refreshToken(request.getRefreshToken());
        return BaseResponse.success(response);
    }
    
    /**
     * H5用户登出
     * 
     * @param token Token（从请求头获取）
     * @param httpRequest HTTP请求
     * @return 响应
     */
    @PostMapping("/logout")
    @RequiresLogin
    public BaseResponse<Void> logout(@RequestHeader(value = "Authorization", required = false) String token,
                                     jakarta.servlet.http.HttpServletRequest httpRequest) {
        // �?Bearer Token 中提�?Token
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        h5AuthService.logout(token, httpRequest);
        return BaseResponse.success(null);
    }
}


