package org.co.controller.api;

import org.co.common.dto.BaseResponse;
import org.co.framework.annotation.DistributedLock;
import org.co.framework.entity.User;
import org.co.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 用户控制（公开API）
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 获取所有用户
     */
    @GetMapping
    public BaseResponse<List<User>> getAllUsers() {
        List<User> users = userService.list();
        return BaseResponse.success(users);
    }

    /**
     * 根据ID获取用户
     */
    @GetMapping("/{id}")
    public BaseResponse<User> getUserById(@PathVariable Long id) {
        User user = userService.getById(id);
        return BaseResponse.success(user);
    }

    /**
     * 创建用户
     */
    @PostMapping
    public BaseResponse<User> createUser(@RequestBody User user) {
        userService.save(user);
        return BaseResponse.success(user);
    }

    /**
     * 更新用户（使用分布式锁）
     */
    @PutMapping("/{id}")
    @DistributedLock(key = "'user:update:' + #id", waitTime = 10, leaseTime = 30, timeUnit = TimeUnit.SECONDS)
    public BaseResponse<User> updateUser(@PathVariable Long id, @RequestBody User user) {
        user.setId(id);
        userService.updateById(user);
        return BaseResponse.success(user);
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    public BaseResponse<Void> deleteUser(@PathVariable Long id) {
        userService.removeById(id);
        return BaseResponse.success(null);
    }
}

