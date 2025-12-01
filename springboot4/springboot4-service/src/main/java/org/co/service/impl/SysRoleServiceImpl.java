package org.co.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.co.framework.entity.SysRole;
import org.co.framework.entity.SysRolePermission;
import org.co.framework.entity.SysUserRole;
import org.co.framework.service.UserPermissionCacheService;
import org.co.service.SysRoleService;
import org.co.service.mapper.SysRoleMapper;
import org.co.service.mapper.SysRolePermissionMapper;
import org.co.service.mapper.SysUserRoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 角色服务实现类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {
    
    @Autowired
    private SysRoleMapper sysRoleMapper;
    
    @Autowired
    private SysRolePermissionMapper sysRolePermissionMapper;
    
    @Autowired
    private SysUserRoleMapper sysUserRoleMapper;
    
    @Autowired
    private UserPermissionCacheService userPermissionCacheService;
    
    @Override
    public SysRole getByCode(String code) {
        // 使用 BaseMapperX 的便捷方法
        return sysRoleMapper.selectOne(SysRole::getCode, code);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignPermissions(Long roleId, List<Long> permissionIds) {
        // 删除原有权限关联（使用 BaseMapperX 的便捷方法）
        sysRolePermissionMapper.delete(SysRolePermission::getRoleId, roleId);
        
        // 添加新权限关联（使用批量插入）
        if (permissionIds != null && !permissionIds.isEmpty()) {
            List<SysRolePermission> rolePermissions = permissionIds.stream()
                    .map(permissionId -> {
                        SysRolePermission rolePermission = new SysRolePermission();
                        rolePermission.setRoleId(roleId);
                        rolePermission.setPermissionId(permissionId);
                        return rolePermission;
                    })
                    .collect(Collectors.toList());
            sysRolePermissionMapper.insertBatch(rolePermissions);
        }
        
        // 清除所有用户的权限缓存（角色权限变更会影响所有拥有该角色的用户）
        // 注意：这里清除所有缓存，实际项目中可以使用更精确的策略
        userPermissionCacheService.clearAllPermissionsCache();
    }
    
    @Override
    public List<SysRole> getRolesByUserId(Long userId) {
        if (userId == null) {
            return new ArrayList<>();
        }
        
        // 使用 Java 代码进行多步单表查询，避免 IllegalSQLInnerInterceptor 误判
        // 1. 查询用户角色关联表，使用 user_id 索引
        List<SysUserRole> userRoles = sysUserRoleMapper.selectList(
            new LambdaQueryWrapper<SysUserRole>()
                .eq(SysUserRole::getUserId, userId)
        );
        
        if (userRoles.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 2. 获取角色ID列表
        List<Long> roleIds = userRoles.stream()
            .map(SysUserRole::getRoleId)
            .distinct()
            .collect(Collectors.toList());
        
        // 3. 查询角色表，使用 role_id 索引，并过滤已删除和禁用的角色
        return sysRoleMapper.selectList(
            new LambdaQueryWrapper<SysRole>()
                .in(SysRole::getId, roleIds)
                .eq(SysRole::getDeleted, 0)
                .eq(SysRole::getStatus, 1)
                .orderByAsc(SysRole::getSort)
        );
    }
}
