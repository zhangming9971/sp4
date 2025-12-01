package org.co.service;

import org.co.common.dto.H5LoginRequest;
import org.co.common.dto.LoginResponse;

import jakarta.servlet.http.HttpServletRequest;

/**
 * H5用户认证服务接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface H5AuthService {
    
    /**
     * H5用户登录
     * 支持用户名、邮箱、手机号三种登录方式
     * 
     * @param request 登录请求
     * @param httpRequest HTTP请求（用于获取IP地址）
     * @return 登录响应（包含Token）
     */
    LoginResponse login(H5LoginRequest request, HttpServletRequest httpRequest);
    
    /**
     * 刷新 Token
     * 
     * @param refreshToken 刷新 Token
     * @return 登录响应（包含新的Token）
     */
    LoginResponse refreshToken(String refreshToken);
    
    /**
     * H5用户登出
     * 
     * @param token Token
     * @param httpRequest HTTP请求（用于获取IP等信息）
     */
    void logout(String token, HttpServletRequest httpRequest);
}
