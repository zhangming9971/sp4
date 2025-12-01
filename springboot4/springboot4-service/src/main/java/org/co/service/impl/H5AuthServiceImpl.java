package org.co.service.impl;

import jakarta.servlet.http.HttpServletRequest;
import org.co.common.dto.H5LoginRequest;
import org.co.common.dto.LoginResponse;
import org.co.framework.entity.H5User;
import org.co.framework.exception.BusinessException;
import org.co.framework.util.IpUtil;
import org.co.framework.util.JwtUtil;
import org.co.framework.util.PasswordUtil;
import org.co.framework.entity.H5UserLoginLog;
import org.co.framework.util.DeviceInfoUtil;
import org.co.framework.util.IpLocationUtil;
import org.co.service.H5AuthService;
import org.co.service.record.RecordService;
import org.co.service.record.enums.RecordType;
import org.co.service.H5UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * H5用户认证服务实现类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class H5AuthServiceImpl implements H5AuthService {
    
    private static final Logger log = LoggerFactory.getLogger(H5AuthServiceImpl.class);
    
    @Autowired
    private H5UserService h5UserService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private PasswordUtil passwordUtil;
    
    @Autowired(required = false)
    private RecordService recordService;
    
    /**
     * Token 过期时间（秒）
     */
    @Value("${jwt.expiration:604800}")
    private Long expiration;
    
    @Override
    public LoginResponse login(H5LoginRequest request, HttpServletRequest httpRequest) {
        String loginIp = IpUtil.getClientIp(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");
        String account = request.getAccount();
        String loginType = determineLoginType(account);
        
        // 1. 根据账号查找用户（支持用户名、邮箱、手机号）
        H5User user = h5UserService.getByAccount(account);
        if (user == null) {
            log.warn("H5登录失败：账号不存在 - {}", account);
            // 记录登录失败日志
            if (recordService != null) {
                H5UserLoginLog loginLog = buildH5LoginLog(null, null, account, loginType, loginIp, userAgent, 0, "账号不存在");
                recordService.record(RecordType.H5_USER_LOGIN_LOG, loginLog);
            }
            throw new BusinessException("账号不存在");
        }
        
        // 2. 检查用户状态
        if (user.getStatus() == null || user.getStatus() == 0) {
            log.warn("H5登录失败：账号已被禁用 - {}", account);
            // 记录登录失败日志
            if (recordService != null) {
                H5UserLoginLog loginLog = buildH5LoginLog(null, null, account, loginType, loginIp, userAgent, 0, "账号已被禁用");
                recordService.record(RecordType.H5_USER_LOGIN_LOG, loginLog);
            }
            throw new BusinessException("账号已被禁用");
        }
        
        // 3. 验证密码
        if (!passwordUtil.matches(request.getPassword(), user.getPassword())) {
            log.warn("H5登录失败：密码错误 - {}", account);
            // 记录登录失败日志
            if (recordService != null) {
                H5UserLoginLog loginLog = buildH5LoginLog(null, null, account, loginType, loginIp, userAgent, 0, "密码错误");
                recordService.record(RecordType.H5_USER_LOGIN_LOG, loginLog);
            }
            throw new BusinessException("密码错误");
        }
        
        // 4. 生成 Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId(), user.getUsername());
        
        // 5. 更新最后登录信息
        h5UserService.updateLastLoginInfo(user.getId(), loginIp);
        
        // 6. 记录登录成功日志
        if (recordService != null) {
            H5UserLoginLog loginLog = buildH5LoginLog(user.getId(), user.getUsername(), account, loginType, loginIp, userAgent, 1, null);
            recordService.record(RecordType.H5_USER_LOGIN_LOG, loginLog);
        }
        
        // 7. 构建响应
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setRefreshToken(refreshToken);
        response.setExpiresIn(expiration);
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());
        response.setAvatar(user.getAvatar());
        // H5用户没有角色和权限系统，设置为空
//        response.setRoles(null);
//        response.setPermissions(null);
        
        log.info("H5用户登录成功：{}", user.getUsername());
        return response;
    }
    
    /**
     * 判断登录方式
     * 
     * @param account 账号
     * @return 登录方式：username, email, phone
     */
    private String determineLoginType(String account) {
        if (account == null || account.isEmpty()) {
            return "username";
        }
        
        // 判断是否为邮箱
        if (account.contains("@")) {
            return "email";
        }
        
        // 判断是否为手机号（11位数字）
        if (account.matches("^1[3-9]\\d{9}$")) {
            return "phone";
        }
        
        return "username";
    }
    
    @Override
    public LoginResponse refreshToken(String refreshToken) {
        // 1. 验证刷新 Token
        if (!jwtUtil.validateToken(refreshToken)) {
            log.warn("H5刷新 Token 失败：Token 无效或已过期");
            throw new BusinessException("Token 无效或已过期");
        }
        
        // 2. 从 Token 中获取用户信息
        Long userId = jwtUtil.getUserIdFromToken(refreshToken);
        String username = jwtUtil.getUsernameFromToken(refreshToken);
        
        if (userId == null || username == null) {
            log.warn("H5刷新 Token 失败：无法从 Token 中获取用户信息");
            throw new BusinessException("Token 无效");
        }
        
        // 3. 验证用户是否存在且启用
        H5User user = h5UserService.getById(userId);
        if (user == null) {
            log.warn("H5刷新 Token 失败：用户不存在 - {}", userId);
            throw new BusinessException("用户不存在");
        }
        
        if (user.getStatus() == null || user.getStatus() == 0) {
            log.warn("H5刷新 Token 失败：用户已禁用 - {}", userId);
            throw new BusinessException("账号已被禁用");
        }
        
        // 4. 生成新的 Token
        String newToken = jwtUtil.generateToken(userId, username);
        String newRefreshToken = jwtUtil.generateRefreshToken(userId, username);
        
        // 5. 构建响应
        LoginResponse response = new LoginResponse();
        response.setToken(newToken);
        response.setRefreshToken(newRefreshToken);
        response.setExpiresIn(expiration);
        response.setUserId(userId);
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());
        response.setAvatar(user.getAvatar());
//        response.setRoles(null);
//        response.setPermissions(null);
        
        log.info("H5刷新 Token 成功：{}", username);
        return response;
    }
    
    @Override
    public void logout(String token, HttpServletRequest httpRequest) {
        // 这里可以实现 Token 黑名单机制，将 Token 加入 Redis 黑名单
        // 目前简单实现，实际项目中应该将 Token 加入黑名单
        
        // 从Token中获取用户ID，记录登出日志
        if (token != null && recordService != null) {
            try {
                Long userId = jwtUtil.getUserIdFromToken(token);
                if (userId != null) {
                    // 查找最近的登录记录，更新登出时间
                    // 注意：登出日志需要查询最近的登录记录，这里简化处理
                    // 实际应该通过策略实现来处理登出逻辑
                }
            } catch (Exception e) {
                log.warn("记录H5用户登出日志失败", e);
            }
        }
        
        log.info("H5用户登出：Token = {}", token != null ? token.substring(0, Math.min(20, token.length())) + "..." : "null");
    }
    
    /**
     * 构建H5用户登录日志对象
     */
    private H5UserLoginLog buildH5LoginLog(Long userId, String username, String account, String loginType,
                                           String loginIp, String userAgent, Integer status, String failureReason) {
        H5UserLoginLog loginLog = new H5UserLoginLog();
        loginLog.setUserId(userId);
        loginLog.setUsername(username);
        loginLog.setAccount(account);
        loginLog.setLoginType(loginType);
        loginLog.setLoginIp(loginIp);
        loginLog.setUserAgent(userAgent);
        loginLog.setStatus(status);
        loginLog.setFailureReason(failureReason);
        loginLog.setLoginTime(java.time.LocalDateTime.now());
        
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
        
        return loginLog;
    }
}
