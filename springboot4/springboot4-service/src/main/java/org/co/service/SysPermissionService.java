package org.co.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.co.framework.entity.SysPermission;

import java.util.List;

/**
 * 权限服务接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface SysPermissionService extends IService<SysPermission> {
    
    /**
     * 根据权限编码查询权限
     * 
     * @param code 权限编码
     * @return 权限
     */
    SysPermission getByCode(String code);
    
    /**
     * 查询菜单树（树形结构）
     * 
     * @return 菜单树
     */
    List<SysPermission> getMenuTree();
    
    /**
     * 根据用户ID查询菜单树
     * 
     * @param userId 用户ID
     * @return 菜单树
     */
    List<SysPermission> getMenuTreeByUserId(Long userId);
}
