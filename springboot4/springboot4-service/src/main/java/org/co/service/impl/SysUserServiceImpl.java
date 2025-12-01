package org.co.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.co.framework.entity.SysPermission;
import org.co.framework.entity.SysRole;
import org.co.framework.entity.SysRolePermission;
import org.co.framework.entity.SysUser;
import org.co.framework.entity.SysUserRole;
import org.co.framework.service.UserPermissionCacheService;
import org.co.framework.util.PasswordUtil;
import org.co.service.SysUserService;
import org.co.service.mapper.SysPermissionMapper;
import org.co.service.mapper.SysRoleMapper;
import org.co.service.mapper.SysRolePermissionMapper;
import org.co.service.mapper.SysUserMapper;
import org.co.service.mapper.SysUserRoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 系统用户服务实现类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {
    
    @Autowired
    private SysUserMapper sysUserMapper;
    
    @Autowired
    private SysUserRoleMapper sysUserRoleMapper;
    
    @Autowired
    private SysRoleMapper sysRoleMapper;
    
    @Autowired
    private SysRolePermissionMapper sysRolePermissionMapper;
    
    @Autowired
    private SysPermissionMapper sysPermissionMapper;
    
    @Autowired
    private PasswordUtil passwordUtil;
    
    @Autowired
    private UserPermissionCacheService userPermissionCacheService;
    
    @Override
    public SysUser getByUsername(String username) {
        // 使用 BaseMapperX 的便捷方法
        return sysUserMapper.selectOne(SysUser::getUsername, username);
    }
    
    @Override
    public List<String> getRoleCodesByUserId(Long userId) {
        // 先从缓存获取
        List<String> roles = userPermissionCacheService.getRolesFromCache(userId);
        if (roles != null) {
            return roles;
        }
        
        // 缓存不存在，从数据库查询（使用 Java 代码实现，避免 XML SQL 的索引检查问题）
        // 1. 先查询用户角色关联表，使用 user_id 索引
        List<SysUserRole> userRoles = sysUserRoleMapper.selectList(
            new LambdaQueryWrapper<SysUserRole>()
                .eq(SysUserRole::getUserId, userId)
        );
        
        if (userRoles.isEmpty()) {
            return Collections.emptyList();
        }
        
        // 2. 获取角色ID列表
        List<Long> roleIds = userRoles.stream()
            .map(SysUserRole::getRoleId)
            .collect(Collectors.toList());
        
        // 3. 查询角色表，使用 role_id 索引，并过滤已删除和禁用的角色
        List<SysRole> rolesList = sysRoleMapper.selectList(
            new LambdaQueryWrapper<SysRole>()
                .in(SysRole::getId, roleIds)
                .eq(SysRole::getDeleted, 0)
                .eq(SysRole::getStatus, 1)
        );
        
        // 4. 提取角色编码
        roles = rolesList.stream()
            .map(SysRole::getCode)
            .collect(Collectors.toList());
        
        // 存入缓存
        if (roles != null) {
            userPermissionCacheService.cacheRoles(userId, roles);
        }
        
        return roles;
    }
    
    @Override
    public List<String> getPermissionCodesByUserId(Long userId) {
        // 先从缓存获取
        List<String> permissions = userPermissionCacheService.getPermissionsFromCache(userId);
        if (permissions != null) {
            return permissions;
        }
        
        // 缓存不存在，从数据库查询（使用 Java 代码实现，避免 XML SQL 的索引检查问题）
        // 1. 先查询用户角色关联表，使用 user_id 索引
        List<SysUserRole> userRoles = sysUserRoleMapper.selectList(
            new LambdaQueryWrapper<SysUserRole>()
                .eq(SysUserRole::getUserId, userId)
        );
        
        if (userRoles.isEmpty()) {
            return Collections.emptyList();
        }
        
        // 2. 获取角色ID列表
        List<Long> roleIds = userRoles.stream()
            .map(SysUserRole::getRoleId)
            .collect(Collectors.toList());
        
        // 3. 查询角色表，过滤已删除和禁用的角色
        List<SysRole> rolesList = sysRoleMapper.selectList(
            new LambdaQueryWrapper<SysRole>()
                .in(SysRole::getId, roleIds)
                .eq(SysRole::getDeleted, 0)
                .eq(SysRole::getStatus, 1)
        );
        
        if (rolesList.isEmpty()) {
            return Collections.emptyList();
        }
        
        // 4. 获取有效的角色ID列表
        List<Long> validRoleIds = rolesList.stream()
            .map(SysRole::getId)
            .collect(Collectors.toList());
        
        // 5. 查询角色权限关联表，使用 role_id 索引
        List<SysRolePermission> rolePermissions = sysRolePermissionMapper.selectList(
            new LambdaQueryWrapper<SysRolePermission>()
                .in(SysRolePermission::getRoleId, validRoleIds)
        );
        
        if (rolePermissions.isEmpty()) {
            return Collections.emptyList();
        }
        
        // 6. 获取权限ID列表
        Set<Long> permissionIds = rolePermissions.stream()
            .map(SysRolePermission::getPermissionId)
            .collect(Collectors.toSet());
        
        // 7. 查询权限表，使用 permission_id 索引，并过滤已删除和禁用的权限
        List<SysPermission> permissionsList = sysPermissionMapper.selectList(
            new LambdaQueryWrapper<SysPermission>()
                .in(SysPermission::getId, permissionIds)
                .eq(SysPermission::getDeleted, 0)
                .eq(SysPermission::getStatus, 1)
        );
        
        // 8. 提取权限编码并去重
        permissions = permissionsList.stream()
            .map(SysPermission::getCode)
            .distinct()
            .collect(Collectors.toList());
        
        // 存入缓存
        if (permissions != null) {
            userPermissionCacheService.cachePermissions(userId, permissions);
        }
        
        return permissions;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignRoles(Long userId, List<Long> roleIds) {
        // 删除原有角色关联（使用 BaseMapperX 的便捷方法）
        sysUserRoleMapper.delete(SysUserRole::getUserId, userId);
        
        // 添加新角色关联（使用批量插入）
        if (roleIds != null && !roleIds.isEmpty()) {
            List<SysUserRole> userRoles = roleIds.stream()
                    .map(roleId -> {
                        SysUserRole userRole = new SysUserRole();
                        userRole.setUserId(userId);
                        userRole.setRoleId(roleId);
                        return userRole;
                    })
                    .collect(Collectors.toList());
            sysUserRoleMapper.insertBatch(userRoles);
        }
        
        // 清除用户权限缓存（角色变更会影响权限）
        userPermissionCacheService.clearUserCache(userId);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createUser(SysUser user) {
        // 如果密码不为空，自动加密
        if (StringUtils.hasText(user.getPassword())) {
            user.setPassword(passwordUtil.encode(user.getPassword()));
        }
        // 设置默认状态
        if (user.getStatus() == null) {
            user.setStatus(1); // 默认启用
        }
        return this.save(user);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updatePassword(Long userId, String password) {
        SysUser user = this.getById(userId);
        if (user == null) {
            return false;
        }
        user.setPassword(passwordUtil.encode(password));
        return this.updateById(user);
    }
}
