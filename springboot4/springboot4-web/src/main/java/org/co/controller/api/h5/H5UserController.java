package org.co.controller.api.h5;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.co.common.dto.BaseResponse;
import org.co.common.dto.H5LoginRequest;
import org.co.common.dto.H5RegisterRequest;
import org.co.common.dto.H5UserInfo;
import org.co.common.dto.LoginResponse;
import org.co.framework.entity.H5User;
import org.co.framework.entity.H5UserProfile;
import org.co.framework.annotation.RateLimit;
import org.co.framework.annotation.RequiresLogin;
import org.co.framework.exception.BusinessException;
import org.co.framework.util.IpUtil;
import org.co.framework.util.JwtUtil;
import org.co.framework.util.PasswordUtil;
import org.co.service.H5AuthService;
import org.co.service.H5UserService;
import org.co.service.H5UserProfileService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * H5用户控制器（公开API）
 * 提供H5用户注册、登录、个人信息管理等公开接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController("apiH5UserController")
@RequestMapping("/api/h5/user")
public class H5UserController {
    
    @Autowired
    private H5UserService h5UserService;
    
    @Autowired
    private PasswordUtil passwordUtil;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private H5UserProfileService h5UserProfileService;
    
    @Autowired
    private H5AuthService h5AuthService;
    
    /**
     * 用户注册
     * 
     * @param request 注册请求
     * @param httpRequest HTTP请求
     * @return 注册响应（包含Token）
     */
    @PostMapping("/register")
    @RateLimit(limit = 3, window = 60, type = RateLimit.LimitType.IP, message = "注册请求过于频繁，请稍后再试")
    // 注意：注册接口的限流也可以通过拦截器配置，这里使用注解作为双重保护
    public BaseResponse<LoginResponse> register(@Valid @RequestBody H5RegisterRequest request, 
                                                HttpServletRequest httpRequest) {
        // 验证密码确认
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new BusinessException("两次输入的密码不一致");
        }
        
        // 创建用户对象
        H5User user = new H5User();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setNickname(request.getNickname());
        
        // 获取注册IP和设备信息
        String registerIp = IpUtil.getClientIp(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");
        String deviceType = getUserDeviceType(userAgent);
        
        // 注册用户（支持代理绑定，会自动创建用户详情记录）
        H5User registeredUser;
        if (request.getAgentInviteCode() != null && !request.getAgentInviteCode().isEmpty()) {
            // 使用带代理邀请码的注册方法
            registeredUser = ((org.co.service.impl.H5UserServiceImpl) h5UserService)
                .register(user, registerIp, request.getAgentInviteCode());
        } else {
            registeredUser = h5UserService.register(user, registerIp);
        }
        
        // 更新用户详情的注册来源和设备信息
        H5UserProfile profile = h5UserProfileService.getByUserId(registeredUser.getId());
        if (profile != null) {
            profile.setRegisterSource("h5");
            profile.setDeviceType(deviceType);
            profile.setDeviceId(generateDeviceId(httpRequest));
            h5UserProfileService.updateById(profile);
        }
        
        // 生成Token
        String token = jwtUtil.generateToken(registeredUser.getId(), registeredUser.getUsername());
        String refreshToken = jwtUtil.generateRefreshToken(registeredUser.getId(), registeredUser.getUsername());
        
        // 更新最后登录信息
        h5UserService.updateLastLoginInfo(registeredUser.getId(), registerIp);
        
        // 构建响应
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setRefreshToken(refreshToken);
        response.setUserId(registeredUser.getId());
        response.setUsername(registeredUser.getUsername());
        
        return BaseResponse.success(response);
    }
    
    /**
     * 用户登录
     * 支持用户名、邮箱、手机号三种登录方式
     * 
     * @param request 登录请求
     * @param httpRequest HTTP请求
     * @return 登录响应
     */
    @PostMapping("/login")
    public BaseResponse<LoginResponse> login(@Valid @RequestBody H5LoginRequest request,
                                              HttpServletRequest httpRequest) {
        // 使用统一的H5认证服务处理登录
        LoginResponse response = h5AuthService.login(request, httpRequest);
        return BaseResponse.success(response);
    }
    
    /**
     * 获取当前登录用户信息
     * 
     * @param httpRequest HTTP请求
     * @return 用户信息
     */
    @GetMapping("/me")
    @RequiresLogin
    public BaseResponse<H5UserInfo> getCurrentUser(HttpServletRequest httpRequest) {
        // 从Token中获取用户ID
        Long userId = getUserIdFromRequest(httpRequest);
        if (userId == null) {
            throw new BusinessException("未登录或Token无效");
        }
        
        H5User user = h5UserService.getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 获取用户详情
        H5UserProfile profile = h5UserProfileService.getByUserId(userId);
        
        // 转换为DTO
        H5UserInfo userInfo = new H5UserInfo();
        BeanUtils.copyProperties(user, userInfo);
        userInfo.setUserId(user.getId());
        
        // 合并用户详情信息
        if (profile != null) {
            BeanUtils.copyProperties(profile, userInfo);
        }
        
        return BaseResponse.success(userInfo);
    }
    
    /**
     * 更新用户信息
     * 
     * @param userInfo 用户信息
     * @param httpRequest HTTP请求
     * @return 响应
     */
    @PutMapping("/me")
    @RequiresLogin
    public BaseResponse<H5UserInfo> updateUserInfo(@RequestBody H5UserInfo userInfo,
                                                    HttpServletRequest httpRequest) {
        Long userId = getUserIdFromRequest(httpRequest);
        if (userId == null) {
            throw new BusinessException("未登录或Token无效");
        }
        
        H5User user = h5UserService.getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 获取或创建用户详情
        H5UserProfile profile = h5UserProfileService.getByUserId(userId);
        if (profile == null) {
            profile = new H5UserProfile();
            profile.setUserId(userId);
        }
        
        // 更新用户基本信息
        if (userInfo.getNickname() != null) {
            user.setNickname(userInfo.getNickname());
        }
        if (userInfo.getAvatar() != null) {
            user.setAvatar(userInfo.getAvatar());
        }
        if (userInfo.getGender() != null) {
            user.setGender(userInfo.getGender());
        }
        if (userInfo.getBirthday() != null) {
            user.setBirthday(userInfo.getBirthday());
        }
        
        // 更新用户详情信息
        if (userInfo.getRealName() != null) {
            profile.setRealName(userInfo.getRealName());
        }
        if (userInfo.getProvince() != null) {
            profile.setProvince(userInfo.getProvince());
        }
        if (userInfo.getCity() != null) {
            profile.setCity(userInfo.getCity());
        }
        if (userInfo.getDistrict() != null) {
            profile.setDistrict(userInfo.getDistrict());
        }
        if (userInfo.getAddress() != null) {
            profile.setAddress(userInfo.getAddress());
        }
        if (userInfo.getOccupation() != null) {
            profile.setOccupation(userInfo.getOccupation());
        }
        if (userInfo.getCompany() != null) {
            profile.setCompany(userInfo.getCompany());
        }
        if (userInfo.getEducation() != null) {
            profile.setEducation(userInfo.getEducation());
        }
        if (userInfo.getBio() != null) {
            profile.setBio(userInfo.getBio());
        }
        if (userInfo.getInterests() != null) {
            profile.setInterests(userInfo.getInterests());
        }
        
        // 更新邮箱（需要验证）
        if (userInfo.getEmail() != null && !userInfo.getEmail().equals(user.getEmail())) {
            if (h5UserService.existsByEmail(userInfo.getEmail())) {
                throw new BusinessException("邮箱已被使用");
            }
            user.setEmail(userInfo.getEmail());
            // 更换邮箱后需要重新验证
            profile.setEmailVerified(0);
        }
        
        // 更新手机号（需要验证）
        if (userInfo.getPhone() != null && !userInfo.getPhone().equals(user.getPhone())) {
            if (h5UserService.existsByPhone(userInfo.getPhone())) {
                throw new BusinessException("手机号已被使用");
            }
            user.setPhone(userInfo.getPhone());
            // 更换手机号后需要重新验证
            profile.setPhoneVerified(0);
        }
        
        // 保存用户和用户详情
        h5UserService.updateById(user);
        h5UserProfileService.saveOrUpdateProfile(profile);
        
        // 返回更新后的用户信息
        H5UserInfo updatedInfo = new H5UserInfo();
        BeanUtils.copyProperties(user, updatedInfo);
        updatedInfo.setUserId(user.getId());
        BeanUtils.copyProperties(profile, updatedInfo);
        
        return BaseResponse.success(updatedInfo);
    }
    
    /**
     * 修改密码
     * 
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @param httpRequest HTTP请求
     * @return 响应
     */
    @PutMapping("/password")
    @RequiresLogin
    public BaseResponse<Void> changePassword(@RequestParam String oldPassword,
                                             @RequestParam String newPassword,
                                             HttpServletRequest httpRequest) {
        Long userId = getUserIdFromRequest(httpRequest);
        if (userId == null) {
            throw new BusinessException("未登录或Token无效");
        }
        
        H5User user = h5UserService.getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 验证旧密码
        if (!passwordUtil.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("旧密码错误");
        }
        
        // 验证新密码长度
        if (newPassword == null || newPassword.length() < 6) {
            throw new BusinessException("新密码长度至少6位");
        }
        
        // 更新密码
        user.setPassword(passwordUtil.encode(newPassword));
        h5UserService.updateById(user);
        
        return BaseResponse.success(null);
    }
    
    /**
     * 检查用户名是否存在
     * 
     * @param username 用户名
     * @return 响应
     */
    @GetMapping("/check-username")
    public BaseResponse<Boolean> checkUsername(@RequestParam String username) {
        boolean exists = h5UserService.existsByUsername(username);
        return BaseResponse.success(exists);
    }
    
    /**
     * 检查邮箱是否存在
     * 
     * @param email 邮箱
     * @return 响应
     */
    @GetMapping("/check-email")
    public BaseResponse<Boolean> checkEmail(@RequestParam String email) {
        boolean exists = h5UserService.existsByEmail(email);
        return BaseResponse.success(exists);
    }
    
    /**
     * 检查手机号是否存在
     * 
     * @param phone 手机号
     * @return 响应
     */
    @GetMapping("/check-phone")
    public BaseResponse<Boolean> checkPhone(@RequestParam String phone) {
        boolean exists = h5UserService.existsByPhone(phone);
        return BaseResponse.success(exists);
    }
    
    /**
     * 更新实名认证信息
     * 
     * @param realName 真实姓名
     * @param idCard 身份证号
     * @param httpRequest HTTP请求
     * @return 响应
     */
    @PutMapping("/real-name")
    @RequiresLogin
    public BaseResponse<Void> updateRealName(@RequestParam String realName,
                                             @RequestParam String idCard,
                                             HttpServletRequest httpRequest) {
        Long userId = getUserIdFromRequest(httpRequest);
        if (userId == null) {
            throw new BusinessException("未登录或Token无效");
        }
        
        H5User user = h5UserService.getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 验证身份证号格式（简单验证，实际应该更严格）
        if (idCard == null || idCard.length() != 18) {
            throw new BusinessException("身份证号格式不正确");
        }
        
        // 获取或创建用户详情
        H5UserProfile profile = h5UserProfileService.getByUserId(userId);
        if (profile == null) {
            profile = new H5UserProfile();
            profile.setUserId(userId);
        }
        
        // 检查身份证号是否已被使用（排除当前用户）
        if (h5UserProfileService.existsByIdCard(idCard, userId)) {
            throw new BusinessException("该身份证号已被其他用户使用");
        }
        
        profile.setRealName(realName);
        profile.setIdCard(idCard);
        // 实名认证需要后台审核，这里先设置为未认证
        profile.setIdCardVerified(0);
        
        h5UserProfileService.saveOrUpdateProfile(profile);
        
        return BaseResponse.success(null);
    }
    
    /**
     * 更新紧急联系人信息
     * 
     * @param contactName 联系人姓名
     * @param contactPhone 联系人电话
     * @param contactRelation 联系人关系
     * @param httpRequest HTTP请求
     * @return 响应
     */
    @PutMapping("/emergency-contact")
    @RequiresLogin
    public BaseResponse<Void> updateEmergencyContact(@RequestParam String contactName,
                                                      @RequestParam String contactPhone,
                                                      @RequestParam String contactRelation,
                                                      HttpServletRequest httpRequest) {
        Long userId = getUserIdFromRequest(httpRequest);
        if (userId == null) {
            throw new BusinessException("未登录或Token无效");
        }
        
        H5User user = h5UserService.getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 获取或创建用户详情
        H5UserProfile profile = h5UserProfileService.getByUserId(userId);
        if (profile == null) {
            profile = new H5UserProfile();
            profile.setUserId(userId);
        }
        
        profile.setEmergencyContactName(contactName);
        profile.setEmergencyContactPhone(contactPhone);
        profile.setEmergencyContactRelation(contactRelation);
        
        h5UserProfileService.saveOrUpdateProfile(profile);
        
        return BaseResponse.success(null);
    }
    
    /**
     * 从请求中获取用户ID
     * 
     * @param request HTTP请求
     * @return 用户ID
     */
    private Long getUserIdFromRequest(HttpServletRequest request) {
        String token = getTokenFromRequest(request);
        if (token == null || token.isEmpty()) {
            return null;
        }
        try {
            return jwtUtil.getUserIdFromToken(token);
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * 从请求中获取Token
     * 
     * @param request HTTP请求
     * @return Token
     */
    private String getTokenFromRequest(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }
    
    /**
     * 获取设备类型
     * 
     * @param userAgent User-Agent字符串
     * @return 设备类型
     */
    private String getUserDeviceType(String userAgent) {
        if (userAgent == null || userAgent.isEmpty()) {
            return "unknown";
        }
        String ua = userAgent.toLowerCase();
        if (ua.contains("mobile") || ua.contains("android") || ua.contains("iphone")) {
            return "mobile";
        } else if (ua.contains("tablet") || ua.contains("ipad")) {
            return "tablet";
        } else {
            return "pc";
        }
    }
    
    /**
     * 生成设备ID
     * 
     * @param request HTTP请求
     * @return 设备ID
     */
    private String generateDeviceId(HttpServletRequest request) {
        // 简化处理，实际应该使用更复杂的算法
        String ip = IpUtil.getClientIp(request);
        String userAgent = request.getHeader("User-Agent");
        return (ip + (userAgent != null ? userAgent : "")).hashCode() + "";
    }
}
