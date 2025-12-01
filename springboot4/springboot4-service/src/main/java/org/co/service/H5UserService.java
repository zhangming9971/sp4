package org.co.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.co.framework.entity.H5User;

/**
 * H5用户服务接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface H5UserService extends IService<H5User> {
    
    /**
     * 根据用户名查找用户
     * 
     * @param username 用户名
     * @return 用户
     */
    H5User getByUsername(String username);
    
    /**
     * 根据邮箱查找用户
     * 
     * @param email 邮箱
     * @return 用户
     */
    H5User getByEmail(String email);
    
    /**
     * 根据手机号查找用户
     * 
     * @param phone 手机号
     * @return 用户
     */
    H5User getByPhone(String phone);
    
    /**
     * 根据账号（用户名/邮箱/手机号）查找用户
     * 
     * @param account 账号
     * @return 用户
     */
    H5User getByAccount(String account);
    
    /**
     * 检查用户名是否存在
     * 
     * @param username 用户名
     * @return true表示存在
     */
    boolean existsByUsername(String username);
    
    /**
     * 检查邮箱是否存在
     * 
     * @param email 邮箱
     * @return true表示存在
     */
    boolean existsByEmail(String email);
    
    /**
     * 检查手机号是否存在
     * 
     * @param phone 手机号
     * @return true表示存在
     */
    boolean existsByPhone(String phone);
    
    /**
     * 注册用户
     * 
     * @param user 用户信息
     * @param registerIp 注册IP
     * @return 注册后的用户
     */
    H5User register(H5User user, String registerIp);
    
    /**
     * 更新最后登录信息
     * 
     * @param userId 用户ID
     * @param loginIp 登录IP
     */
    void updateLastLoginInfo(Long userId, String loginIp);
}
