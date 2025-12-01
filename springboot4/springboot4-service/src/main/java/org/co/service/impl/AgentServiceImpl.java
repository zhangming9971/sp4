package org.co.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.co.framework.entity.Agent;
import org.co.framework.entity.SysUser;
import org.co.framework.exception.BusinessException;
import org.co.service.AgentService;
import org.co.service.SysUserService;
import org.co.service.mapper.AgentMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 代理服务实现类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class AgentServiceImpl extends ServiceImpl<AgentMapper, Agent> implements AgentService {
    
    private static final Logger log = LoggerFactory.getLogger(AgentServiceImpl.class);
    
    @Autowired
    private SysUserService sysUserService;
    
    @Override
    public Agent getByAgentCode(String agentCode) {
        if (agentCode == null || agentCode.isEmpty()) {
            return null;
        }
        LambdaQueryWrapper<Agent> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Agent::getAgentCode, agentCode);
        return this.getOne(wrapper);
    }
    
    @Override
    public Agent getByInviteCode(String inviteCode) {
        if (inviteCode == null || inviteCode.isEmpty()) {
            return null;
        }
        LambdaQueryWrapper<Agent> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Agent::getInviteCode, inviteCode);
        return this.getOne(wrapper);
    }
    
    @Override
    public Agent getBySysUserId(Long sysUserId) {
        if (sysUserId == null) {
            return null;
        }
        LambdaQueryWrapper<Agent> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Agent::getSysUserId, sysUserId);
        return this.getOne(wrapper);
    }
    
    @Override
    public List<Agent> getSubAgents(Long agentId) {
        if (agentId == null) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<Agent> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Agent::getParentAgentId, agentId)
               .eq(Agent::getStatus, 1)
               .orderByAsc(Agent::getAgentLevel);
        return this.list(wrapper);
    }
    
    @Override
    public List<Agent> getAllSubAgents(Long agentId) {
        List<Agent> allAgents = new ArrayList<>();
        
        // 获取直接下级代理
        List<Agent> directSubAgents = getSubAgents(agentId);
        allAgents.addAll(directSubAgents);
        
        // 递归获取下级代理的下级代理
        for (Agent subAgent : directSubAgents) {
            List<Agent> subSubAgents = getAllSubAgents(subAgent.getId());
            allAgents.addAll(subSubAgents);
        }
        
        return allAgents;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Agent createAgent(Agent agent) {
        // 验证后台用户是否存在
        if (agent.getSysUserId() != null) {
            SysUser sysUser = sysUserService.getById(agent.getSysUserId());
            if (sysUser == null) {
                throw new BusinessException("关联的后台用户不存在");
            }
            agent.setSysUsername(sysUser.getUsername());
            
            // 检查该用户是否已经是代理
            Agent existing = getBySysUserId(agent.getSysUserId());
            if (existing != null) {
                throw new BusinessException("该用户已经是代理");
            }
        }
        
        // 验证代理编码唯一性
        if (agent.getAgentCode() != null && !agent.getAgentCode().isEmpty()) {
            Agent existing = getByAgentCode(agent.getAgentCode());
            if (existing != null) {
                throw new BusinessException("代理编码已存在");
            }
        } else {
            // 自动生成代理编码
            agent.setAgentCode(generateAgentCode());
        }
        
        // 生成邀请码
        if (agent.getInviteCode() == null || agent.getInviteCode().isEmpty()) {
            agent.setInviteCode(generateInviteCode());
        } else {
            // 验证邀请码唯一性
            Agent existing = getByInviteCode(agent.getInviteCode());
            if (existing != null) {
                throw new BusinessException("邀请码已存在");
            }
        }
        
        // 确定代理层级
        if (agent.getParentAgentId() != null) {
            Agent parentAgent = this.getById(agent.getParentAgentId());
            if (parentAgent == null) {
                throw new BusinessException("上级代理不存在");
            }
            agent.setAgentLevel(parentAgent.getAgentLevel() + 1);
        } else {
            agent.setAgentLevel(1);
        }
        
        // 设置默认值
        if (agent.getStatus() == null) {
            agent.setStatus(1); // 默认启用
        }
        if (agent.getAgentType() == null) {
            agent.setAgentType(1); // 默认个人代理
        }
        
        agent.setCreateTime(LocalDateTime.now());
        agent.setUpdateTime(LocalDateTime.now());
        
        this.save(agent);
        
        return agent;
    }
    
    @Override
    public String generateInviteCode() {
        String inviteCode;
        int attempts = 0;
        do {
            // 生成8位随机邀请码
            inviteCode = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
            attempts++;
            if (attempts > 10) {
                throw new BusinessException("生成邀请码失败，请重试");
            }
        } while (getByInviteCode(inviteCode) != null);
        
        return inviteCode;
    }
    
    /**
     * 生成代理编码
     * 
     * @return 代理编码
     */
    private String generateAgentCode() {
        String agentCode;
        int attempts = 0;
        do {
            // 生成格式：AGT + 时间戳后6位 + 随机2位
            long timestamp = System.currentTimeMillis();
            String timestampStr = String.valueOf(timestamp).substring(7);
            String random = String.valueOf((int)(Math.random() * 100));
            agentCode = "AGT" + timestampStr + String.format("%02d", Integer.parseInt(random));
            attempts++;
            if (attempts > 10) {
                throw new BusinessException("生成代理编码失败，请重试");
            }
        } while (getByAgentCode(agentCode) != null);
        
        return agentCode;
    }
}
