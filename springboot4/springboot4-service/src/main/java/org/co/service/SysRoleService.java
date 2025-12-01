package org.co.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.co.framework.entity.SysRole;

import java.util.List;

/**
 * 角色服务接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface SysRoleService extends IService<SysRole> {
    
    /**
     * 根据角色编码查询角色
     * 
     * @param code 角色编码
     * @return 角色
     */
    SysRole getByCode(String code);
    
    /**
     * 分配权限给角色
     * 
     * @param roleId 角色ID
     * @param permissionIds 权限ID列表
     */
    void assignPermissions(Long roleId, List<Long> permissionIds);
    
    /**
     * 根据用户ID查询角色列表
     * 
     * @param userId 用户ID
     * @return 角色列表
     */
    List<SysRole> getRolesByUserId(Long userId);
}
