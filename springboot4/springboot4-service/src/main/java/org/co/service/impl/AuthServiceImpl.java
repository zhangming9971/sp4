package org.co.service.impl;

import org.co.common.dto.LoginRequest;
import org.co.common.dto.LoginResponse;
import org.co.common.dto.RefreshTokenRequest;
import org.co.framework.entity.SysLoginRiskLog;
import org.co.framework.entity.SysUser;
import org.co.framework.entity.SysUserLoginLog;
import org.co.framework.enums.ErrorCode;
import org.co.framework.exception.BusinessException;
import org.co.framework.util.DeviceInfoUtil;
import org.co.framework.util.IpLocationUtil;
import org.co.framework.util.JwtUtil;
import org.co.framework.util.PasswordUtil;
import org.co.framework.util.UserContext;
import org.co.service.AuthService;
import org.co.service.LoginRiskControlService;
import org.co.service.record.RecordService;
import org.co.service.record.enums.RecordType;
import org.co.service.SysUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * 认证服务实现类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class AuthServiceImpl implements AuthService {
    
    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);
    
    @Autowired
    private SysUserService sysUserService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private PasswordUtil passwordUtil;
    
    @Autowired
    private LoginRiskControlService loginRiskControlService;
    
    @Autowired
    private RecordService recordService;
    
    @Autowired
    private org.co.service.SysUserIpLimitService sysUserIpLimitService;
    
    @Autowired
    private org.co.service.SysUser2FAService sysUser2FAService;
    
    /**
     * Token 过期时间（秒）
     */
    @Value("${jwt.expiration:604800}")
    private Long expiration;
    
    @Override
    public LoginResponse login(LoginRequest request, String loginIp, String userAgent) {
        // 1. 验证用户名和密码
        String username = request.getUsername();
        String password = request.getPassword();
        
        // 2. 查询用户
        SysUser user = sysUserService.getByUsername(username);
        SysUserLoginLog loginLog = new SysUserLoginLog();
        loginLog.setAccount(username);
        loginLog.setLoginIp(loginIp);
        loginLog.setUserAgent(userAgent);
        loginLog.setLoginTime(LocalDateTime.now());
        
        try {
            // 解析设备信息
            Map<String, String> deviceInfo = DeviceInfoUtil.parseDeviceInfo(userAgent);
            loginLog.setDeviceType(deviceInfo.get("deviceType"));
            loginLog.setBrowser(deviceInfo.get("browser"));
            loginLog.setOs(deviceInfo.get("os"));
            
            // 解析IP地理位置
            String location = IpLocationUtil.getLocationString(loginIp);
            loginLog.setLoginLocation(location);
        } catch (Exception e) {
            log.warn("解析设备信息或地理位置失败: error={}", e.getMessage());
        }
        
        // 3. 在登录前进行风险检测（仅检查账户锁定）
        if (user != null) {
            boolean isLocked = loginRiskControlService.isAccountLocked(user.getId(), username);
            if (isLocked) {
                // 记录登录失败日志
                loginLog.setStatus(0);
                loginLog.setFailureReason("账户已被锁定");
                recordService.record(RecordType.USER_LOGIN_LOG, loginLog);
                
                log.warn("登录失败：账户已被锁定 - {}", username);
                throw new BusinessException(ErrorCode.USER_PASSWORD_ERROR);
            }
            
            // 检查IP登录限制
            boolean isIpAllowed = sysUserIpLimitService.isIpAllowed(user.getId(), username, loginIp);
            if (!isIpAllowed) {
                // 记录登录失败日志
                loginLog.setStatus(0);
                loginLog.setFailureReason("IP地址不在允许列表中");
                recordService.record(RecordType.USER_LOGIN_LOG, loginLog);
                
                log.warn("登录失败：IP地址不允许 - {}, ip={}", username, loginIp);
                throw new BusinessException(ErrorCode.USER_PASSWORD_ERROR);
            }
        }
        
        // 4. 查询用户（如果之前为null）
        if (user == null) {
            // 记录登录失败日志
            loginLog.setStatus(0);
            loginLog.setFailureReason("用户不存在");
            recordService.record(RecordType.USER_LOGIN_LOG, loginLog);
            
            // 增加失败登录次数
            loginRiskControlService.incrementFailedLoginCount(username, "admin");
            
            log.warn("登录失败：用户不存在 - {}", username);
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        
        // 5. 检查用户状态
        if (user.getStatus() == null || user.getStatus() != 1) {
            // 记录登录失败日志
            loginLog.setStatus(0);
            loginLog.setFailureReason("用户已禁用");
            recordService.record(RecordType.USER_LOGIN_LOG, loginLog);
            
            // 增加失败登录次数
            loginRiskControlService.incrementFailedLoginCount(username, "admin");
            
            log.warn("登录失败：用户已禁用 - {}", username);
            throw new BusinessException(ErrorCode.USER_PASSWORD_ERROR); // 不暴露用户状态信息
        }
        
        // 6. 验证密码
        if (!passwordUtil.matches(password, user.getPassword())) {
            // 记录登录失败日志
            loginLog.setStatus(0);
            loginLog.setFailureReason("密码错误");
            recordService.record(RecordType.USER_LOGIN_LOG, loginLog);
            
            // 增加失败登录次数
            loginRiskControlService.incrementFailedLoginCount(username, "admin");
            
            log.warn("登录失败：密码错误 - {}", username);
            throw new BusinessException(ErrorCode.USER_PASSWORD_ERROR);
        }
        
        // 7. 登录成功，清除失败登录次数
        loginRiskControlService.clearFailedLoginCount(username, "admin");
        
        // 8. 检查2FA（如果已启用）
        boolean is2FAEnabled = sysUser2FAService.is2FAEnabled(user.getId());
        if (is2FAEnabled) {
            // 如果请求中没有2FA验证码，返回需要2FA验证的响应
            String twoFactorCode = request.getTwoFactorCode();
            if (twoFactorCode == null || twoFactorCode.trim().isEmpty()) {
                // 记录登录失败日志
                loginLog.setStatus(0);
                loginLog.setFailureReason("需要2FA验证码");
                recordService.record(RecordType.USER_LOGIN_LOG, loginLog);
                
                log.warn("登录失败：需要2FA验证码 - {}", username);
                throw new BusinessException(ErrorCode.USER_PASSWORD_ERROR, "需要2FA验证码");
            }
            
            // 验证2FA验证码
            try {
                int code = Integer.parseInt(twoFactorCode);
                boolean verified = sysUser2FAService.verifyCode(user.getId(), code);
                if (!verified) {
                    // 记录登录失败日志
                    loginLog.setStatus(0);
                    loginLog.setFailureReason("2FA验证码错误");
                    recordService.record(RecordType.USER_LOGIN_LOG, loginLog);
                    
                    // 增加失败登录次数
                    loginRiskControlService.incrementFailedLoginCount(username, "admin");
                    
                    log.warn("登录失败：2FA验证码错误 - {}", username);
                    throw new BusinessException(ErrorCode.USER_PASSWORD_ERROR, "2FA验证码错误");
                }
            } catch (NumberFormatException e) {
                // 记录登录失败日志
                loginLog.setStatus(0);
                loginLog.setFailureReason("2FA验证码格式错误");
                recordService.record(RecordType.USER_LOGIN_LOG, loginLog);
                
                log.warn("登录失败：2FA验证码格式错误 - {}", username);
                throw new BusinessException(ErrorCode.USER_PASSWORD_ERROR, "2FA验证码格式错误");
            }
        }
        
        // 9. 进行风险检测（登录成功后）
        Map<String, Object> riskResult = loginRiskControlService.checkLoginRisk(
                user.getId(), username, loginIp, userAgent, "admin");
        
        int riskLevel = (Integer) riskResult.getOrDefault("riskLevel", 0);
        @SuppressWarnings("unchecked")
        List<String> riskReasons = (List<String>) riskResult.getOrDefault("riskReasons", Collections.emptyList());
        boolean blocked = (Boolean) riskResult.getOrDefault("blocked", false);
        
        // 9. 如果风险等级高且配置为阻止登录，则阻止
        if (blocked) {
            String blockReason = (String) riskResult.getOrDefault("blockReason", "登录风险过高");
            
            // 记录登录失败日志
            loginLog.setStatus(0);
            loginLog.setFailureReason(blockReason);
            loginLog.setRiskLevel(riskLevel);
            loginLog.setRiskReason(String.join(",", riskReasons));
            recordService.record(RecordType.USER_LOGIN_LOG, loginLog);
            
            // 记录风险日志
            recordRiskLog(user.getId(), username, loginIp, userAgent, riskReasons, riskLevel);
            
            log.warn("登录失败：风险控制阻止 - {}, reason={}", username, blockReason);
            throw new BusinessException(ErrorCode.USER_PASSWORD_ERROR);
        }
        
        // 10. 生成 Token（只包含用户ID和用户名，角色权限通过权限接口获取）
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId(), user.getUsername());
        
        // 11. 构建响应（不包含角色和权限，通过权限接口单独获取）
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setRefreshToken(refreshToken);
        response.setExpiresIn(expiration);
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());
        response.setAvatar(user.getAvatar());
        
        // 12. 记录登录成功日志
        loginLog.setUserId(user.getId());
        loginLog.setUsername(user.getUsername());
        loginLog.setStatus(1);
        loginLog.setRiskLevel(riskLevel);
        if (!riskReasons.isEmpty()) {
            loginLog.setRiskReason(String.join(",", riskReasons));
        }
        recordService.record(RecordType.USER_LOGIN_LOG, loginLog);
        
        // 13. 如果有风险，记录风险日志
        if (riskLevel > 0) {
            recordRiskLog(user.getId(), username, loginIp, userAgent, riskReasons, riskLevel);
        }
        
        log.info("用户登录成功：{}, riskLevel={}, 2FA={}", username, riskLevel, is2FAEnabled);
        return response;
    }
    
    /**
     * 记录风险日志
     */
    private void recordRiskLog(Long userId, String username, String ip, String userAgent, 
                               List<String> riskReasons, int riskLevel) {
        try {
            // 确定风险类型
            String riskType = "unknown";
            if (riskReasons.contains("IP异常")) {
                riskType = "ip_anomaly";
            } else if (riskReasons.contains("异地登录")) {
                riskType = "location_anomaly";
            } else if (riskReasons.contains("设备异常")) {
                riskType = "device_anomaly";
            } else if (riskReasons.contains("频繁登录失败")) {
                riskType = "failed_count";
            }
            
            // 构建风险详情
            Map<String, Object> riskDetail = new HashMap<>();
            riskDetail.put("ip", ip);
            riskDetail.put("userAgent", userAgent);
            riskDetail.put("reasons", riskReasons);
            
            SysLoginRiskLog riskLog = new SysLoginRiskLog();
            riskLog.setUserId(userId);
            riskLog.setUsername(username);
            riskLog.setUserType("admin");
            riskLog.setRiskType(riskType);
            riskLog.setRiskLevel(riskLevel);
            riskLog.setIp(ip);
            riskLog.setLocation(IpLocationUtil.getLocationString(ip));
            
            try {
                Map<String, String> deviceInfo = DeviceInfoUtil.parseDeviceInfo(userAgent);
                riskLog.setDeviceInfo(new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(deviceInfo));
            } catch (Exception e) {
                log.warn("序列化设备信息失败: error={}", e.getMessage());
            }
            
            try {
                riskLog.setRiskDetail(new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(riskDetail));
            } catch (Exception e) {
                log.warn("序列化风险详情失败: error={}", e.getMessage());
            }
            
            try {
                riskLog.setRiskDetail(new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(riskDetail));
            } catch (Exception e) {
                log.warn("序列化风险详情失败: error={}", e.getMessage());
            }
            
            riskLog.setHandleStatus(0);
            // 使用统一记录服务记录风险日志
            recordService.record(RecordType.LOGIN_RISK_LOG, riskLog);
        } catch (Exception e) {
            log.error("记录风险日志失败", e);
        }
    }
    
    @Override
    public LoginResponse refreshToken(RefreshTokenRequest request) {
        String refreshToken = request.getRefreshToken();
        
        // 1. 验证刷新 Token
        if (!jwtUtil.validateToken(refreshToken)) {
            log.warn("刷新 Token 失败：Token 无效或已过期");
            throw new BusinessException(ErrorCode.TOKEN_INVALID);
        }
        
        // 2. 从 Token 中获取用户信息
        Long userId = jwtUtil.getUserIdFromToken(refreshToken);
        String username = jwtUtil.getUsernameFromToken(refreshToken);
        
        if (userId == null || username == null) {
            log.warn("刷新 Token 失败：无法从 Token 中获取用户信息");
            throw new BusinessException(ErrorCode.TOKEN_INVALID);
        }
        
        // 3. 验证用户是否存在且启用
        SysUser user = sysUserService.getById(userId);
        if (user == null) {
            log.warn("刷新 Token 失败：用户不存在 - {}", userId);
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        
        if (user.getStatus() == null || user.getStatus() != 1) {
            log.warn("刷新 Token 失败：用户已禁用 - {}", userId);
            throw new BusinessException(ErrorCode.TOKEN_INVALID);
        }
        
        // 4. 生成新的 Token（只包含用户ID和用户名，角色权限通过权限接口获取）
        String newToken = jwtUtil.generateToken(userId, username);
        String newRefreshToken = jwtUtil.generateRefreshToken(userId, username);
        
        // 5. 构建响应（不包含角色和权限，通过权限接口单独获取）
        LoginResponse response = new LoginResponse();
        response.setToken(newToken);
        response.setRefreshToken(newRefreshToken);
        response.setExpiresIn(expiration);
        response.setUserId(userId);
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());
        response.setAvatar(user.getAvatar());
        
        log.info("刷新 Token 成功：{}", username);
        return response;
    }
    
    @Override
    public void logout(String token) {
        // 这里可以实现 Token 黑名单机制，将 Token 加入 Redis 黑名单
        // 目前简单实现，实际项目中应该将 Token 加入黑名单
        log.info("用户登出：Token = {}", token != null ? token.substring(0, Math.min(20, token.length())) + "..." : "null");
    }
    
    @Override
    public Long getCurrentUserId() {
        return UserContext.getUserId();
    }
    
    @Override
    public String getCurrentUsername() {
        return UserContext.getUsername();
    }
}
