package org.co.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.co.common.dto.BaseResponse;
import org.co.framework.entity.H5User;
import org.co.framework.entity.H5UserProfile;
import org.co.framework.annotation.OperateLog;
import org.co.framework.annotation.RequiresPermission;
import org.co.framework.pojo.PageParam;
import org.co.framework.pojo.PageResult;
import org.co.framework.util.PasswordUtil;
import org.co.service.H5UserService;
import org.co.service.H5UserProfileService;
import org.co.service.mapper.H5UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * H5用户管理控制器（后台管理）
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/admin/h5/users")
public class H5UserController {
    
    @Autowired
    private H5UserService h5UserService;
    
    @Autowired
    private H5UserProfileService h5UserProfileService;
    
    @Autowired
    private H5UserMapper h5UserMapper;
    
    @Autowired
    private PasswordUtil passwordUtil;
    
    /**
     * 获取H5用户列表（分页）
     * 
     * @param pageParam 分页参数
     * @param username 用户名（可选）
     * @param email 邮箱（可选）
     * @param phone 手机号（可选）
     * @param status 状态（可选）
     * @param startTime 注册开始时间（可选）
     * @param endTime 注册结束时间（可选）
     * @return 用户列表
     */
    @GetMapping("/list")
    @RequiresPermission("h5:user:query")
    public BaseResponse<PageResult<H5User>> getUserList(
            PageParam pageParam,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        
        LambdaQueryWrapper<H5User> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(username != null && !username.isEmpty(), H5User::getUsername, username)
               .like(email != null && !email.isEmpty(), H5User::getEmail, email)
               .like(phone != null && !phone.isEmpty(), H5User::getPhone, phone)
               .eq(status != null, H5User::getStatus, status)
               .ge(startTime != null, H5User::getCreateTime, startTime)
               .le(endTime != null, H5User::getCreateTime, endTime)
               .orderByDesc(H5User::getCreateTime);
        
        PageResult<H5User> pageResult = h5UserMapper.selectPage(pageParam, wrapper);
        return BaseResponse.success(pageResult);
    }
    
    /**
     * 根据ID获取H5用户详情
     * 
     * @param id 用户ID
     * @return 用户详情（包含用户信息和扩展信息）
     */
    @GetMapping("/{id}")
    @RequiresPermission("h5:user:query")
    public BaseResponse<Map<String, Object>> getUserById(@PathVariable Long id) {
        H5User user = h5UserService.getById(id);
        if (user == null) {
            return BaseResponse.error("用户不存在");
        }
        
        H5UserProfile profile = h5UserProfileService.getByUserId(id);
        
        Map<String, Object> result = new HashMap<>();
        result.put("user", user);
        result.put("profile", profile);
        
        return BaseResponse.success(result);
    }
    
    /**
     * 创建H5用户（后台创建）
     * 
     * @param user 用户信息
     * @return 创建的用户
     */
    @PostMapping
    @RequiresPermission("h5:user:add")
    @OperateLog(module = "H5用户管理", operateType = "CREATE", content = "创建H5用户")
    public BaseResponse<H5User> createUser(@RequestBody H5User user) {
        // 检查用户名是否已存在
        if (user.getUsername() != null && h5UserService.existsByUsername(user.getUsername())) {
            return BaseResponse.error("用户名已存在");
        }
        
        // 检查邮箱是否已存在
        if (user.getEmail() != null && !user.getEmail().isEmpty() && h5UserService.existsByEmail(user.getEmail())) {
            return BaseResponse.error("邮箱已存在");
        }
        
        // 检查手机号是否已存在
        if (user.getPhone() != null && !user.getPhone().isEmpty() && h5UserService.existsByPhone(user.getPhone())) {
            return BaseResponse.error("手机号已存在");
        }
        
        // 如果提供了密码，需要加密
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            user.setPassword(passwordUtil.encode(user.getPassword()));
        }
        
        // 设置默认状态
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        
        h5UserService.save(user);
        
        // 创建用户扩展信息
        H5UserProfile profile = new H5UserProfile();
        profile.setUserId(user.getId());
        profile.setEmailVerified(0);
        profile.setPhoneVerified(0);
        profile.setIdCardVerified(0);
        profile.setUserLevel(1);
        profile.setPoints(0L);
        h5UserProfileService.save(profile);
        
        return BaseResponse.success(user);
    }
    
    /**
     * 更新H5用户信息
     * 
     * @param id 用户ID
     * @param user 用户信息
     * @return 更新后的用户
     */
    @PutMapping("/{id}")
    @RequiresPermission("h5:user:edit")
    @OperateLog(module = "H5用户管理", operateType = "UPDATE", content = "更新H5用户")
    public BaseResponse<H5User> updateUser(@PathVariable Long id, @RequestBody H5User user) {
        H5User existingUser = h5UserService.getById(id);
        if (existingUser == null) {
            return BaseResponse.error("用户不存在");
        }
        
        // 检查用户名是否已被其他用户使用
        if (user.getUsername() != null && !user.getUsername().equals(existingUser.getUsername())) {
            if (h5UserService.existsByUsername(user.getUsername())) {
                return BaseResponse.error("用户名已被使用");
            }
        }
        
        // 检查邮箱是否已被其他用户使用
        if (user.getEmail() != null && !user.getEmail().equals(existingUser.getEmail())) {
            if (h5UserService.existsByEmail(user.getEmail())) {
                return BaseResponse.error("邮箱已被使用");
            }
        }
        
        // 检查手机号是否已被其他用户使用
        if (user.getPhone() != null && !user.getPhone().equals(existingUser.getPhone())) {
            if (h5UserService.existsByPhone(user.getPhone())) {
                return BaseResponse.error("手机号已被使用");
            }
        }
        
        // 如果提供了新密码，需要加密
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            user.setPassword(passwordUtil.encode(user.getPassword()));
        } else {
            // 不更新密码
            user.setPassword(null);
        }
        
        user.setId(id);
        h5UserService.updateById(user);
        
        return BaseResponse.success(user);
    }
    
    /**
     * 删除H5用户
     * 
     * @param id 用户ID
     * @return 响应
     */
    @DeleteMapping("/{id}")
    @RequiresPermission("h5:user:delete")
    @OperateLog(module = "H5用户管理", operateType = "DELETE", content = "删除H5用户")
    public BaseResponse<Void> deleteUser(@PathVariable Long id) {
        h5UserService.removeById(id);
        return BaseResponse.success(null);
    }
    
    /**
     * 批量删除H5用户
     * 
     * @param ids 用户ID列表
     * @return 响应
     */
    @DeleteMapping("/batch")
    @RequiresPermission("h5:user:delete")
    @OperateLog(module = "H5用户管理", operateType = "DELETE", content = "批量删除H5用户")
    public BaseResponse<Void> batchDeleteUsers(@RequestBody List<Long> ids) {
        h5UserService.removeByIds(ids);
        return BaseResponse.success(null);
    }
    
    /**
     * 启用/禁用H5用户
     * 
     * @param id 用户ID
     * @param status 状态：0-禁用，1-启用
     * @return 响应
     */
    @PutMapping("/{id}/status")
    @RequiresPermission("h5:user:edit")
    @OperateLog(module = "H5用户管理", operateType = "UPDATE", content = "修改H5用户状态")
    public BaseResponse<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        H5User user = h5UserService.getById(id);
        if (user == null) {
            return BaseResponse.error("用户不存在");
        }
        
        user.setStatus(status);
        h5UserService.updateById(user);
        
        return BaseResponse.success(null);
    }
    
    /**
     * 重置用户密码
     * 
     * @param id 用户ID
     * @param newPassword 新密码
     * @return 响应
     */
    @PutMapping("/{id}/password")
    @RequiresPermission("h5:user:edit")
    @OperateLog(module = "H5用户管理", operateType = "UPDATE", content = "重置H5用户密码")
    public BaseResponse<Void> resetPassword(@PathVariable Long id, @RequestParam String newPassword) {
        H5User user = h5UserService.getById(id);
        if (user == null) {
            return BaseResponse.error("用户不存在");
        }
        
        user.setPassword(passwordUtil.encode(newPassword));
        h5UserService.updateById(user);
        
        return BaseResponse.success(null);
    }
    
    /**
     * 更新用户扩展信息
     * 
     * @param id 用户ID
     * @param profile 扩展信息
     * @return 响应
     */
    @PutMapping("/{id}/profile")
    @RequiresPermission("h5:user:edit")
    @OperateLog(module = "H5用户管理", operateType = "UPDATE", content = "更新H5用户扩展信息")
    public BaseResponse<Void> updateProfile(@PathVariable Long id, @RequestBody H5UserProfile profile) {
        H5User user = h5UserService.getById(id);
        if (user == null) {
            return BaseResponse.error("用户不存在");
        }
        
        profile.setUserId(id);
        h5UserProfileService.saveOrUpdateProfile(profile);
        
        return BaseResponse.success(null);
    }
}

