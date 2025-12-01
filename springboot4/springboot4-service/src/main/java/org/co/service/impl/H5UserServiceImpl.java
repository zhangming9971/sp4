package org.co.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.co.framework.entity.H5User;
import org.co.framework.entity.H5UserProfile;
import org.co.framework.exception.BusinessException;
import org.co.framework.util.PasswordUtil;
import org.co.service.H5UserService;
import org.co.service.H5UserProfileService;
import org.co.service.mapper.H5UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * H5用户服务实现类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class H5UserServiceImpl extends ServiceImpl<H5UserMapper, H5User> implements H5UserService {
    
    private static final Logger log = LoggerFactory.getLogger(H5UserServiceImpl.class);
    
    @Autowired
    private PasswordUtil passwordUtil;
    
    @Autowired
    private H5UserProfileService h5UserProfileService;
    
    @Autowired(required = false)
    @Lazy
    private org.co.service.UserAgentService userAgentService;
    
    /**
     * 邮箱正则表达式
     */
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );
    
    /**
     * 手机号正则表达式（11位数字）
     */
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");
    
    @Override
    public H5User getByUsername(String username) {
        LambdaQueryWrapper<H5User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(H5User::getUsername, username);
        return this.getOne(wrapper);
    }
    
    @Override
    public H5User getByEmail(String email) {
        if (email == null || email.isEmpty()) {
            return null;
        }
        LambdaQueryWrapper<H5User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(H5User::getEmail, email);
        return this.getOne(wrapper);
    }
    
    @Override
    public H5User getByPhone(String phone) {
        if (phone == null || phone.isEmpty()) {
            return null;
        }
        LambdaQueryWrapper<H5User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(H5User::getPhone, phone);
        return this.getOne(wrapper);
    }
    
    @Override
    public H5User getByAccount(String account) {
        if (account == null || account.isEmpty()) {
            return null;
        }
        
        // 判断是邮箱、手机号还是用户名
        if (isEmail(account)) {
            return getByEmail(account);
        } else if (isPhone(account)) {
            return getByPhone(account);
        } else {
            return getByUsername(account);
        }
    }
    
    @Override
    public boolean existsByUsername(String username) {
        return getByUsername(username) != null;
    }
    
    @Override
    public boolean existsByEmail(String email) {
        if (email == null || email.isEmpty()) {
            return false;
        }
        return getByEmail(email) != null;
    }
    
    @Override
    public boolean existsByPhone(String phone) {
        if (phone == null || phone.isEmpty()) {
            return false;
        }
        return getByPhone(phone) != null;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public H5User register(H5User user, String registerIp) {
        return register(user, registerIp, null);
    }
    
    /**
     * 注册用户（支持代理绑定）
     * 
     * @param user 用户信息
     * @param registerIp 注册IP
     * @param agentInviteCode 代理邀请码（可选）
     * @return 注册后的用户
     */
    @Transactional(rollbackFor = Exception.class)
    public H5User register(H5User user, String registerIp, String agentInviteCode) {
        // 验证必填字段
        if (user.getUsername() == null || user.getUsername().isEmpty()) {
            throw new BusinessException("用户名不能为空");
        }
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            throw new BusinessException("密码不能为空");
        }
        
        // 验证用户名格式（3-20位字母、数字、下划线）
        if (!isValidUsername(user.getUsername())) {
            throw new BusinessException("用户名格式不正确（3-20位字母、数字、下划线）");
        }
        
        // 检查用户名是否已存在
        if (existsByUsername(user.getUsername())) {
            throw new BusinessException("用户名已存在");
        }
        
        // 检查邮箱是否已存在
        if (user.getEmail() != null && !user.getEmail().isEmpty()) {
            if (!isEmail(user.getEmail())) {
                throw new BusinessException("邮箱格式不正确");
            }
            if (existsByEmail(user.getEmail())) {
                throw new BusinessException("邮箱已被注册");
            }
        }
        
        // 检查手机号是否已存在
        if (user.getPhone() != null && !user.getPhone().isEmpty()) {
            if (!isPhone(user.getPhone())) {
                throw new BusinessException("手机号格式不正确");
            }
            if (existsByPhone(user.getPhone())) {
                throw new BusinessException("手机号已被注册");
            }
        }
        
        // 验证密码强度（至少6位）
        if (user.getPassword().length() < 6) {
            throw new BusinessException("密码长度至少6位");
        }
        
        // 加密密码
        user.setPassword(passwordUtil.encode(user.getPassword()));
        
        // 设置默认值
        if (user.getStatus() == null) {
            user.setStatus(1); // 默认启用
        }
        if (user.getGender() == null) {
            user.setGender(0); // 默认未知
        }
        if (user.getNickname() == null || user.getNickname().isEmpty()) {
            user.setNickname(user.getUsername()); // 默认昵称为用户名
        }
        
        // 设置注册IP
        user.setRegisterIp(registerIp);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        
        // 保存用户
        this.save(user);
        
        // 创建用户详情记录
        H5UserProfile profile = new H5UserProfile();
        profile.setUserId(user.getId());
        profile.setEmailVerified(0);
        profile.setPhoneVerified(0);
        profile.setIdCardVerified(0);
        profile.setUserLevel(0);
        profile.setPoints(0L);
        profile.setSource(0); // 直接注册
        // 生成我的邀请码
        profile.setMyInviteCode(generateInviteCode(user.getId()));
        profile.setCreateTime(LocalDateTime.now());
        profile.setUpdateTime(LocalDateTime.now());
        h5UserProfileService.save(profile);
        
        // 如果提供了代理邀请码，建立代理关系
        if (agentInviteCode != null && !agentInviteCode.isEmpty() && userAgentService != null) {
            try {
                org.co.framework.entity.UserAgent userAgent = userAgentService.bindAgent(null, user.getId(), agentInviteCode);
                // 更新用户详情中的代理信息
                if (userAgent != null) {
                    profile.setAgentId(userAgent.getAgentId());
                    profile.setAgentName(userAgent.getAgentName());
                    profile.setAgentCode(userAgent.getAgentCode());
                    h5UserProfileService.updateById(profile);
                }
            } catch (Exception e) {
                // 代理绑定失败不影响用户注册，记录日志即可
                log.warn("用户注册成功，但代理绑定失败：{}", e.getMessage());
            }
        }
        
        return user;
    }
    
    /**
     * 生成邀请码（基于用户ID生成唯一码）
     */
    private String generateInviteCode(Long userId) {
        // 使用用户ID + 随机字符串生成唯一邀请码
        String base = String.valueOf(userId);
        String random = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        return (base + random).toUpperCase();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateLastLoginInfo(Long userId, String loginIp) {
        H5User user = this.getById(userId);
        if (user != null) {
            user.setLastLoginTime(LocalDateTime.now());
            user.setLastLoginIp(loginIp);
            this.updateById(user);
        }
    }
    
    /**
     * 验证用户名格式（3-20位字母、数字、下划线）
     */
    private boolean isValidUsername(String username) {
        if (username == null || username.isEmpty()) {
            return false;
        }
        return username.matches("^[a-zA-Z0-9_]{3,20}$");
    }
    
    /**
     * 判断是否为邮箱
     */
    private boolean isEmail(String str) {
        return EMAIL_PATTERN.matcher(str).matches();
    }
    
    /**
     * 判断是否为手机号
     */
    private boolean isPhone(String str) {
        return PHONE_PATTERN.matcher(str).matches();
    }
}
