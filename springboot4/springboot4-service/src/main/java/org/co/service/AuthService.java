package org.co.service;

import org.co.common.dto.LoginRequest;
import org.co.common.dto.LoginResponse;
import org.co.common.dto.RefreshTokenRequest;

/**
 * 认证服务接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface AuthService {
    
    /**
     * 用户登录
     * 
     * @param request 登录请求
     * @param loginIp 登录IP
     * @param userAgent User-Agent
     * @return 登录响应（包含Token）
     */
    LoginResponse login(LoginRequest request, String loginIp, String userAgent);
    
    /**
     * 刷新 Token
     * 
     * @param request 刷新 Token 请求
     * @return 登录响应（包含新Token）
     */
    LoginResponse refreshToken(RefreshTokenRequest request);
    
    /**
     * 用户登出
     * 
     * @param token Token
     */
    void logout(String token);
    
    /**
     * 获取当前登录用户ID
     * 
     * @return 用户ID
     */
    Long getCurrentUserId();
    
    /**
     * 获取当前登录用户名
     * 
     * @return 用户名
     */
    String getCurrentUsername();
}
