package org.co.admin.controller;

import org.co.common.dto.BaseResponse;
import org.co.framework.annotation.RequiresPermission;
import org.co.framework.entity.SysPermission;
import org.co.service.SysPermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 权限控制器（Admin 模块�?
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/admin/system/permissions")
public class SysPermissionController {
    
    @Autowired
    private SysPermissionService sysPermissionService;
    
    /**
     * 获取所有权�?
     */
    @GetMapping
    @RequiresPermission("system:permission:query")
    public BaseResponse<List<SysPermission>> getAllPermissions() {
        List<SysPermission> permissions = sysPermissionService.list();
        return BaseResponse.success(permissions);
    }
    
    /**
     * 获取菜单�?
     */
    @GetMapping("/tree")
    @RequiresPermission("system:permission:query")
    public BaseResponse<List<SysPermission>> getMenuTree() {
        List<SysPermission> menuTree = sysPermissionService.getMenuTree();
        return BaseResponse.success(menuTree);
    }
    
    /**
     * 根据ID获取权限
     */
    @GetMapping("/{id}")
    @RequiresPermission("system:permission:query")
    public BaseResponse<SysPermission> getPermissionById(@PathVariable Long id) {
        SysPermission permission = sysPermissionService.getById(id);
        return BaseResponse.success(permission);
    }
    
    /**
     * 创建权限
     */
    @PostMapping
    @RequiresPermission("system:permission:add")
    public BaseResponse<SysPermission> createPermission(@RequestBody SysPermission permission) {
        sysPermissionService.save(permission);
        return BaseResponse.success(permission);
    }
    
    /**
     * 更新权限
     */
    @PutMapping("/{id}")
    @RequiresPermission("system:permission:edit")
    public BaseResponse<SysPermission> updatePermission(@PathVariable Long id, @RequestBody SysPermission permission) {
        permission.setId(id);
        sysPermissionService.updateById(permission);
        return BaseResponse.success(permission);
    }
    
    /**
     * 删除权限
     */
    @DeleteMapping("/{id}")
    @RequiresPermission("system:permission:delete")
    public BaseResponse<Void> deletePermission(@PathVariable Long id) {
        sysPermissionService.removeById(id);
        return BaseResponse.success(null);
    }
}



