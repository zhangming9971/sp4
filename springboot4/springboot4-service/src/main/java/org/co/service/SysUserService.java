package org.co.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.co.framework.entity.SysUser;

import java.util.List;

/**
 * 系统用户服务接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface SysUserService extends IService<SysUser> {
    
    /**
     * 根据用户名查询用户
     * 
     * @param username 用户名
     * @return 用户
     */
    SysUser getByUsername(String username);
    
    /**
     * 根据用户ID查询角色编码列表
     * 
     * @param userId 用户ID
     * @return 角色编码列表
     */
    List<String> getRoleCodesByUserId(Long userId);
    
    /**
     * 根据用户ID查询权限编码列表
     * 
     * @param userId 用户ID
     * @return 权限编码列表
     */
    List<String> getPermissionCodesByUserId(Long userId);
    
    /**
     * 分配角色给用户
     * 
     * @param userId 用户ID
     * @param roleIds 角色ID列表
     */
    void assignRoles(Long userId, List<Long> roleIds);
    
    /**
     * 创建用户（自动加密密码）
     * 
     * @param user 用户实体
     * @return 是否成功
     */
    boolean createUser(SysUser user);
    
    /**
     * 更新用户密码
     * 
     * @param userId   用户ID
     * @param password 新密码（明文）
     * @return 是否成功
     */
    boolean updatePassword(Long userId, String password);
}
