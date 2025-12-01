package org.co.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.co.framework.entity.SysPermission;
import org.co.framework.entity.SysRolePermission;
import org.co.framework.entity.SysUserRole;
import org.co.framework.mybatis.core.query.LambdaQueryWrapperX;
import org.co.service.SysPermissionService;
import org.co.service.mapper.SysPermissionMapper;
import org.co.service.mapper.SysRolePermissionMapper;
import org.co.service.mapper.SysUserRoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 权限服务实现类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class SysPermissionServiceImpl extends ServiceImpl<SysPermissionMapper, SysPermission> implements SysPermissionService {
    
    @Autowired
    private SysPermissionMapper sysPermissionMapper;
    
    @Autowired
    private SysUserRoleMapper sysUserRoleMapper;
    
    @Autowired
    private SysRolePermissionMapper sysRolePermissionMapper;
    
    @Override
    public SysPermission getByCode(String code) {
        // 使用 BaseMapperX 的便捷方法
        return sysPermissionMapper.selectOne(SysPermission::getCode, code);
    }
    
    @Override
    public List<SysPermission> getMenuTree() {
        // 使用 LambdaQueryWrapperX 的便捷方法
        LambdaQueryWrapperX<SysPermission> wrapper = new LambdaQueryWrapperX<>();
        wrapper.eq(SysPermission::getType, 1)
               .eq(SysPermission::getStatus, 1)
               .and(w -> w.isNull(SysPermission::getVisible).or().eq(SysPermission::getVisible, 1))
               .orderByAsc(SysPermission::getSort);
        List<SysPermission> allMenus = sysPermissionMapper.selectList(wrapper);
        
        return buildTree(allMenus, 0L);
    }
    
    @Override
    public List<SysPermission> getMenuTreeByUserId(Long userId) {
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
        
        // 3. 查询角色权限关联表，使用 role_id 索引
        List<SysRolePermission> rolePermissions = sysRolePermissionMapper.selectList(
            new LambdaQueryWrapper<SysRolePermission>()
                .in(SysRolePermission::getRoleId, roleIds)
        );
        
        if (rolePermissions.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 4. 获取权限ID列表
        List<Long> permissionIds = rolePermissions.stream()
            .map(SysRolePermission::getPermissionId)
            .distinct()
            .collect(Collectors.toList());
        
        // 5. 查询权限表，使用 permission_id 索引，并过滤菜单权限
        LambdaQueryWrapperX<SysPermission> wrapper = new LambdaQueryWrapperX<>();
        wrapper.in(SysPermission::getId, permissionIds)
               .eq(SysPermission::getType, 1)  // 只查询菜单类型
               .eq(SysPermission::getStatus, 1)  // 只查询启用的权限
               .and(w -> w.isNull(SysPermission::getVisible).or().eq(SysPermission::getVisible, 1))  // 只查询可见的权限
               .eq(SysPermission::getDeleted, 0)  // 只查询未删除的权限
               .orderByAsc(SysPermission::getSort);
        List<SysPermission> menus = sysPermissionMapper.selectList(wrapper);
        
        // 6. 构建树形结构
        return buildTree(menus, 0L);
    }
    
    /**
     * 构建树形结构
     * 
     * @param allMenus 所有菜单
     * @param parentId 父级ID
     * @return 树形菜单列表
     */
    private List<SysPermission> buildTree(List<SysPermission> allMenus, Long parentId) {
        List<SysPermission> tree = new ArrayList<>();
        
        for (SysPermission menu : allMenus) {
            if (parentId.equals(menu.getParentId())) {
                List<SysPermission> children = buildTree(allMenus, menu.getId());
                menu.setChildren(children);
                tree.add(menu);
            }
        }
        
        return tree;
    }
}
