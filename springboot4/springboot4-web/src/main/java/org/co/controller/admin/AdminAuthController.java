package org.co.controller.admin;

import jakarta.validation.Valid;
import org.co.common.dto.BaseResponse;
import org.co.common.dto.LoginRequest;
import org.co.common.dto.LoginResponse;
import org.co.common.dto.RefreshTokenRequest;
import org.co.framework.annotation.RateLimit;
import org.co.framework.annotation.RequiresLogin;
import org.co.service.AuthService;
import org.co.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 后台管理系统认证控制器
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/admin/auth")
public class AdminAuthController {
    
    @Autowired
    private AuthService authService;
    
    @Autowired
    private SysUserService sysUserService;
    
    @Autowired
    private org.co.service.SysPermissionService sysPermissionService;
    
    /**
     * 管理员登录
     * 
     * @param request 登录请求
     * @return 登录响应
     */
    @PostMapping("/login")
    @RateLimit(limit = 5, window = 60, type = RateLimit.LimitType.IP, message = "登录请求过于频繁，请稍后再试")
    // 注意：登录接口的限流也可以通过拦截器配置，这里使用注解作为双重保护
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
     * 管理员登出
     * 
     * @param token Token（从请求头获取）
     * @return 响应
     */
    @PostMapping("/logout")
    @RequiresLogin
    public BaseResponse<Void> logout(@RequestHeader(value = "Authorization", required = false) String token) {
        // Bearer Token 中提�?Token
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        authService.logout(token);
        return BaseResponse.success(null);
    }
    
    /**
     * 获取当前登录管理员信�?     * 
     * @return 管理员信�?     */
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
     * 获取当前登录用户的角色、权限和菜单
     * 
     * 整合接口：一次性返回用户的角色、权限和菜单树
     * 
     * @return 用户角色、权限和菜单信息
     */
    @GetMapping("/permissions")
    @RequiresLogin
    public BaseResponse<UserPermissions> getUserPermissions() {
        Long userId = authService.getCurrentUserId();
        
        // 获取用户角色和权限
        java.util.List<String> roles = sysUserService.getRoleCodesByUserId(userId);
        java.util.List<String> permissions = sysUserService.getPermissionCodesByUserId(userId);
        
        // 获取用户菜单树（只返回菜单类型的权限，type=1）
        java.util.List<org.co.framework.entity.SysPermission> menus = sysPermissionService.getMenuTreeByUserId(userId);
        
        UserPermissions userPermissions = new UserPermissions();
        userPermissions.setRoles(roles);
        userPermissions.setPermissions(permissions);
        userPermissions.setMenus(menus);
        
        return BaseResponse.success(userPermissions);
    }
    /**
     * 用户信息内部�?     */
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
    
    /**
     * 用户权限信息内部类
     * 包含角色、权限和菜单树
     */
    public static class UserPermissions {
        private java.util.List<String> roles;
        private java.util.List<String> permissions;
        private java.util.List<org.co.framework.entity.SysPermission> menus;
        
        public java.util.List<String> getRoles() {
            return roles;
        }
        
        public void setRoles(java.util.List<String> roles) {
            this.roles = roles;
        }
        
        public java.util.List<String> getPermissions() {
            return permissions;
        }
        
        public void setPermissions(java.util.List<String> permissions) {
            this.permissions = permissions;
        }
        
        public java.util.List<org.co.framework.entity.SysPermission> getMenus() {
            return menus;
        }
        
        public void setMenus(java.util.List<org.co.framework.entity.SysPermission> menus) {
            this.menus = menus;
        }
    }
}


