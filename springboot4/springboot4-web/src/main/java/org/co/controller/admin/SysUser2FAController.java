package org.co.controller.admin;

import org.co.common.dto.BaseResponse;
import org.co.framework.annotation.RequiresLogin;
import org.co.framework.annotation.RequiresPermission;
import org.co.framework.entity.SysUser2FA;
import org.co.service.AuthService;
import org.co.service.SysUser2FAService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 用户2FA管理控制器
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/admin/system/user-2fa")
public class SysUser2FAController {
    
    @Autowired
    private SysUser2FAService sysUser2FAService;
    
    @Autowired
    private AuthService authService;
    
    /**
     * 应用名称（用于生成QR码）
     */
    @Value("${app.name:SpringBoot4管理系统}")
    private String appName;
    
    /**
     * 生成2FA密钥和QR码（当前用户）
     */
    @PostMapping("/generate")
    @RequiresLogin
    public BaseResponse<Map<String, Object>> generateSecretKey() {
        Long userId = authService.getCurrentUserId();
        String username = authService.getCurrentUsername();
        
        Map<String, Object> result = sysUser2FAService.generateSecretKey(userId, username, appName);
        return BaseResponse.success(result);
    }
    
    @Autowired
    private org.co.service.SysUserService sysUserService;
    
    /**
     * 为指定用户生成2FA密钥和QR码（管理员操作）
     */
    @PostMapping("/generate/{userId}")
    @RequiresPermission("system:2fa:manage")
    public BaseResponse<Map<String, Object>> generateSecretKeyForUser(@PathVariable Long userId) {
        org.co.framework.entity.SysUser user = sysUserService.getById(userId);
        if (user == null) {
            return BaseResponse.error("用户不存在");
        }
        
        Map<String, Object> result = sysUser2FAService.generateSecretKey(userId, user.getUsername(), appName);
        return BaseResponse.success(result);
    }
    
    /**
     * 启用2FA（当前用户）
     */
    @PostMapping("/enable")
    @RequiresLogin
    public BaseResponse<Boolean> enable2FA(@RequestBody Enable2FARequest request) {
        Long userId = authService.getCurrentUserId();
        boolean success = sysUser2FAService.enable2FA(userId, request.getSecretKey(), request.getVerificationCode());
        return BaseResponse.success(success);
    }
    
    /**
     * 禁用2FA（当前用户）
     */
    @PostMapping("/disable")
    @RequiresLogin
    public BaseResponse<Void> disable2FA() {
        Long userId = authService.getCurrentUserId();
        sysUser2FAService.disable2FA(userId);
        return BaseResponse.success(null);
    }
    
    /**
     * 禁用指定用户的2FA（管理员操作）
     */
    @PostMapping("/disable/{userId}")
    @RequiresPermission("system:2fa:manage")
    public BaseResponse<Void> disable2FAForUser(@PathVariable Long userId) {
        sysUser2FAService.disable2FA(userId);
        return BaseResponse.success(null);
    }
    
    /**
     * 获取2FA信息（当前用户）
     */
    @GetMapping("/info")
    @RequiresLogin
    public BaseResponse<SysUser2FA> get2FAInfo() {
        Long userId = authService.getCurrentUserId();
        SysUser2FA info = sysUser2FAService.get2FAInfo(userId);
        return BaseResponse.success(info);
    }
    
    /**
     * 检查是否已启用2FA（当前用户）
     */
    @GetMapping("/enabled")
    @RequiresLogin
    public BaseResponse<Boolean> is2FAEnabled() {
        Long userId = authService.getCurrentUserId();
        boolean enabled = sysUser2FAService.is2FAEnabled(userId);
        return BaseResponse.success(enabled);
    }
    
    /**
     * 验证2FA验证码（用于测试）
     */
    @PostMapping("/verify")
    @RequiresLogin
    public BaseResponse<Boolean> verifyCode(@RequestBody VerifyCodeRequest request) {
        Long userId = authService.getCurrentUserId();
        boolean verified = sysUser2FAService.verifyCode(userId, request.getCode());
        return BaseResponse.success(verified);
    }
    
    /**
     * 启用2FA请求DTO
     */
    public static class Enable2FARequest {
        private String secretKey;
        private Integer verificationCode;
        
        public String getSecretKey() {
            return secretKey;
        }
        
        public void setSecretKey(String secretKey) {
            this.secretKey = secretKey;
        }
        
        public Integer getVerificationCode() {
            return verificationCode;
        }
        
        public void setVerificationCode(Integer verificationCode) {
            this.verificationCode = verificationCode;
        }
    }
    
    /**
     * 验证验证码请求DTO
     */
    public static class VerifyCodeRequest {
        private Integer code;
        
        public Integer getCode() {
            return code;
        }
        
        public void setCode(Integer code) {
            this.code = code;
        }
    }
}

