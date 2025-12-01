package org.co.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.co.framework.entity.Agent;

import java.util.List;

/**
 * 代理服务接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface AgentService extends IService<Agent> {
    
    /**
     * 根据代理编码查询代理
     * 
     * @param agentCode 代理编码
     * @return 代理
     */
    Agent getByAgentCode(String agentCode);
    
    /**
     * 根据邀请码查询代理
     * 
     * @param inviteCode 邀请码
     * @return 代理
     */
    Agent getByInviteCode(String inviteCode);
    
    /**
     * 根据后台用户ID查询代理
     * 
     * @param sysUserId 后台用户ID
     * @return 代理
     */
    Agent getBySysUserId(Long sysUserId);
    
    /**
     * 获取下级代理列表
     * 
     * @param agentId 代理ID
     * @return 下级代理列表
     */
    List<Agent> getSubAgents(Long agentId);
    
    /**
     * 获取所有下级代理（包括多级）
     * 
     * @param agentId 代理ID
     * @return 所有下级代理列表
     */
    List<Agent> getAllSubAgents(Long agentId);
    
    /**
     * 创建代理（自动生成邀请码）
     * 
     * @param agent 代理信息
     * @return 代理
     */
    Agent createAgent(Agent agent);
    
    /**
     * 生成唯一的代理邀请码
     * 
     * @return 邀请码
     */
    String generateInviteCode();
}
