package org.co.admin.controller;

import org.co.common.dto.BaseResponse;
import org.co.framework.annotation.RequiresPermission;
import org.co.framework.entity.SysRole;
import org.co.service.SysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色控制器（Admin 模块�?
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/admin/system/roles")
public class SysRoleController {
    
    @Autowired
    private SysRoleService sysRoleService;
    
    /**
     * 获取所有角�?
     */
    @GetMapping
    @RequiresPermission("system:role:query")
    public BaseResponse<List<SysRole>> getAllRoles() {
        List<SysRole> roles = sysRoleService.list();
        return BaseResponse.success(roles);
    }
    
    /**
     * 根据ID获取角色
     */
    @GetMapping("/{id}")
    @RequiresPermission("system:role:query")
    public BaseResponse<SysRole> getRoleById(@PathVariable Long id) {
        SysRole role = sysRoleService.getById(id);
        return BaseResponse.success(role);
    }
    
    /**
     * 创建角色
     */
    @PostMapping
    @RequiresPermission("system:role:add")
    public BaseResponse<SysRole> createRole(@RequestBody SysRole role) {
        sysRoleService.save(role);
        return BaseResponse.success(role);
    }
    
    /**
     * 更新角色
     */
    @PutMapping("/{id}")
    @RequiresPermission("system:role:edit")
    public BaseResponse<SysRole> updateRole(@PathVariable Long id, @RequestBody SysRole role) {
        role.setId(id);
        sysRoleService.updateById(role);
        return BaseResponse.success(role);
    }
    
    /**
     * 删除角色
     */
    @DeleteMapping("/{id}")
    @RequiresPermission("system:role:delete")
    public BaseResponse<Void> deleteRole(@PathVariable Long id) {
        sysRoleService.removeById(id);
        return BaseResponse.success(null);
    }
    
    /**
     * 分配权限给角�?
     */
    @PutMapping("/{id}/permissions")
    @RequiresPermission("system:role:edit")
    public BaseResponse<Void> assignPermissions(@PathVariable Long id, @RequestBody AssignPermissionsRequest request) {
        sysRoleService.assignPermissions(id, request.getPermissionIds());
        return BaseResponse.success(null);
    }
    
    /**
     * 分配权限请求 DTO
     */
    public static class AssignPermissionsRequest {
        private List<Long> permissionIds;
        
        public List<Long> getPermissionIds() {
            return permissionIds;
        }
        
        public void setPermissionIds(List<Long> permissionIds) {
            this.permissionIds = permissionIds;
        }
    }
}



