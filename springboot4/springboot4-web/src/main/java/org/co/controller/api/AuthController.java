package org.co.controller.api;

import jakarta.validation.Valid;
import org.co.common.dto.BaseResponse;
import org.co.common.dto.LoginRequest;
import org.co.common.dto.LoginResponse;
import org.co.common.dto.RefreshTokenRequest;
import org.co.framework.annotation.RequiresLogin;
import org.co.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制（公开API）
 * 
 * 提供登录、登出、刷新Token等接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    /**
     * 用户登录
     * 
     * @param request 登录请求
     * @param httpRequest HTTP请求对象（用于获取IP和User-Agent）
     * @return 登录响应
     */
    @PostMapping("/login")
    public BaseResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request,
                                             jakarta.servlet.http.HttpServletRequest httpRequest) {
        // 获取登录IP和User-Agent
        String loginIp = org.co.framework.util.IpUtil.getClientIp(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");
        
        LoginResponse response = authService.login(request, loginIp, userAgent);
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
        LoginResponse response = authService.refreshToken(request);
        return BaseResponse.success(response);
    }
    
    /**
     * 用户登出
     * 
     * @param token Token（从请求头获取）
     * @return 响应
     */
    @PostMapping("/logout")
    @RequiresLogin
    public BaseResponse<Void> logout(@RequestHeader(value = "Authorization", required = false) String token) {
        // Bearer Token 中提取Token
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        authService.logout(token);
        return BaseResponse.success(null);
    }
    
    /**
     * 获取当前登录用户信息
     * 
     * @return 用户信息
     */
    @GetMapping("/me")
    @RequiresLogin
    public BaseResponse<UserInfo> getCurrentUser() {
        Long userId = authService.getCurrentUserId();
        String username = authService.getCurrentUsername();
        
        UserInfo userInfo = new UserInfo();
        userInfo.setUserId(userId);
        userInfo.setUsername(username);
        
        return BaseResponse.success(userInfo);
    }
    
    /**
     * 用户信息内部类
     */
    public static class UserInfo {
        private Long userId;
        private String username;
        
        public Long getUserId() {
            return userId;
        }
        
        public void setUserId(Long userId) {
            this.userId = userId;
        }
        
        public String getUsername() {
            return username;
        }
        
        public void setUsername(String username) {
            this.username = username;
        }
    }
}

