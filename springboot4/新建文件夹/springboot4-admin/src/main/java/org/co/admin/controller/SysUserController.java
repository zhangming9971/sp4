package org.co.admin.controller;

import org.co.common.dto.BaseResponse;
import org.co.framework.annotation.RequiresPermission;
import org.co.framework.entity.SysUser;
import org.co.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统用户控制器（Admin 模块�?
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/admin/system/users")
public class SysUserController {
    
    @Autowired
    private SysUserService sysUserService;
    
    /**
     * 获取所有用�?
     */
    @GetMapping
    @RequiresPermission("system:user:query")
    public BaseResponse<List<SysUser>> getAllUsers() {
        List<SysUser> users = sysUserService.list();
        return BaseResponse.success(users);
    }
    
    /**
     * 根据ID获取用户
     */
    @GetMapping("/{id}")
    @RequiresPermission("system:user:query")
    public BaseResponse<SysUser> getUserById(@PathVariable Long id) {
        SysUser user = sysUserService.getById(id);
        return BaseResponse.success(user);
    }
    
    /**
     * 创建用户
     */
    @PostMapping
    @RequiresPermission("system:user:add")
    public BaseResponse<SysUser> createUser(@RequestBody SysUser user) {
        sysUserService.createUser(user);
        return BaseResponse.success(user);
    }
    
    /**
     * 更新用户
     */
    @PutMapping("/{id}")
    @RequiresPermission("system:user:edit")
    public BaseResponse<SysUser> updateUser(@PathVariable Long id, @RequestBody SysUser user) {
        user.setId(id);
        sysUserService.updateById(user);
        return BaseResponse.success(user);
    }
    
    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    @RequiresPermission("system:user:delete")
    public BaseResponse<Void> deleteUser(@PathVariable Long id) {
        sysUserService.removeById(id);
        return BaseResponse.success(null);
    }
    
    /**
     * 分配角色给用�?
     */
    @PutMapping("/{id}/roles")
    @RequiresPermission("system:user:edit")
    public BaseResponse<Void> assignRoles(@PathVariable Long id, @RequestBody AssignRolesRequest request) {
        sysUserService.assignRoles(id, request.getRoleIds());
        return BaseResponse.success(null);
    }
    
    /**
     * 分配角色请求 DTO
     */
    public static class AssignRolesRequest {
        private List<Long> roleIds;
        
        public List<Long> getRoleIds() {
            return roleIds;
        }
        
        public void setRoleIds(List<Long> roleIds) {
            this.roleIds = roleIds;
        }
    }
}



