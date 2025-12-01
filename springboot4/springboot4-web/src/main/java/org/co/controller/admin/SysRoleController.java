package org.co.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.co.common.dto.BaseResponse;
import org.co.framework.annotation.OperateLog;
import org.co.framework.annotation.RequiresPermission;
import org.co.framework.entity.SysRole;
import org.co.framework.pojo.PageParam;
import org.co.framework.pojo.PageResult;
import org.co.service.SysRoleService;
import org.co.service.mapper.SysRoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色控制器（后台管理）
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/admin/system/roles")
public class SysRoleController {
    
    @Autowired
    private SysRoleService sysRoleService;
    
    @Autowired
    private SysRoleMapper sysRoleMapper;
    
    /**
     * 获取角色列表（分页）
     */
    @GetMapping
    @RequiresPermission("system:role:query")
    public BaseResponse<PageResult<SysRole>> getRoleList(
            PageParam pageParam,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String code) {
        
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null && !name.isEmpty(), SysRole::getName, name)
               .like(code != null && !code.isEmpty(), SysRole::getCode, code)
               .eq(SysRole::getDeleted, 0)
               .orderByAsc(SysRole::getSort);
        
        PageResult<SysRole> pageResult = sysRoleMapper.selectPage(pageParam, wrapper);
        return BaseResponse.success(pageResult);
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
    @OperateLog(module = "角色管理", operateType = "CREATE", content = "创建角色")
    public BaseResponse<SysRole> createRole(@RequestBody SysRole role) {
        sysRoleService.save(role);
        return BaseResponse.success(role);
    }
    
    /**
     * 更新角色
     */
    @PutMapping("/{id}")
    @RequiresPermission("system:role:edit")
    @OperateLog(module = "角色管理", operateType = "UPDATE", content = "更新角色")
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
    @OperateLog(module = "角色管理", operateType = "DELETE", content = "删除角色")
    public BaseResponse<Void> deleteRole(@PathVariable Long id) {
        sysRoleService.removeById(id);
        return BaseResponse.success(null);
    }
    
    /**
     * 分配权限给角�?
     */
    @PutMapping("/{id}/permissions")
    @RequiresPermission("system:role:edit")
    @OperateLog(module = "角色管理", operateType = "UPDATE", content = "分配角色权限")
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


