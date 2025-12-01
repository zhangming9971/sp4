package org.co.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.co.framework.entity.UserAgent;

import java.util.List;

/**
 * 用户代理关系服务接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface UserAgentService extends IService<UserAgent> {
    
    /**
     * 根据代理ID获取所有被代理的用户列表
     * 
     * @param agentId 代理用户ID
     * @return 被代理用户列表
     */
    List<UserAgent> getUsersByAgentId(Long agentId);
    
    /**
     * 根据用户ID获取代理信息
     * 
     * @param userId 用户ID
     * @return 代理关系
     */
    UserAgent getAgentByUserId(Long userId);
    
    /**
     * 根据邀请码获取代理信息
     * 
     * @param inviteCode 邀请码
     * @return 代理关系
     */
    UserAgent getAgentByInviteCode(String inviteCode);
    
    /**
     * 建立代理关系
     * 
     * @param agentId 代理用户ID
     * @param userId 被代理用户ID
     * @param inviteCode 邀请码
     * @return 代理关系
     */
    UserAgent bindAgent(Long agentId, Long userId, String inviteCode);
    
    /**
     * 解除代理关系
     * 
     * @param userId 用户ID
     */
    void unbindAgent(Long userId);
    
    /**
     * 检查用户是否已被代理绑定
     * 
     * @param userId 用户ID
     * @return true表示已被代理绑定
     */
    boolean isUserBound(Long userId);
    
    /**
     * 获取代理的下级代理列表（多级代理）
     * 
     * @param agentId 代理用户ID
     * @return 下级代理列表
     */
    List<UserAgent> getSubAgents(Long agentId);
    
    /**
     * 获取代理的所有下级用户（包括多级代理的用户）
     * 
     * @param agentId 代理用户ID
     * @return 所有下级用户列表
     */
    List<UserAgent> getAllSubUsers(Long agentId);
    
    /**
     * 检查代理是否有权限管理指定用户
     * 
     * @param agentId 代理用户ID
     * @param userId 用户ID
     * @return true表示有权限
     */
    boolean hasPermission(Long agentId, Long userId);
}
