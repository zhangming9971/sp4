package org.co.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.co.framework.entity.Agent;
import org.co.framework.entity.UserAgent;
import org.co.framework.exception.BusinessException;
import org.co.service.AgentService;
import org.co.service.UserAgentService;
import org.co.service.mapper.UserAgentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户代理关系服务实现类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class UserAgentServiceImpl extends ServiceImpl<UserAgentMapper, UserAgent> implements UserAgentService {
    
    @Autowired
    private AgentService agentService;
    
    @Autowired(required = false)
    @Lazy
    private org.co.service.H5UserService h5UserService;
    
    @Override
    public List<UserAgent> getUsersByAgentId(Long agentId) {
        if (agentId == null) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<UserAgent> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserAgent::getAgentId, agentId)
               .eq(UserAgent::getStatus, 1)
               .orderByDesc(UserAgent::getBindTime);
        return this.list(wrapper);
    }
    
    @Override
    public UserAgent getAgentByUserId(Long userId) {
        if (userId == null) {
            return null;
        }
        LambdaQueryWrapper<UserAgent> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserAgent::getUserId, userId)
               .eq(UserAgent::getStatus, 1)
               .orderByDesc(UserAgent::getBindTime)
               .last("LIMIT 1");
        return this.getOne(wrapper);
    }
    
    @Override
    public UserAgent getAgentByInviteCode(String inviteCode) {
        if (inviteCode == null || inviteCode.isEmpty()) {
            return null;
        }
        LambdaQueryWrapper<UserAgent> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserAgent::getInviteCode, inviteCode)
               .eq(UserAgent::getStatus, 1)
               .orderByDesc(UserAgent::getBindTime)
               .last("LIMIT 1");
        return this.getOne(wrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserAgent bindAgent(Long agentId, Long userId, String inviteCode) {
        // 如果提供了邀请码，通过邀请码查找代理
        if (inviteCode != null && !inviteCode.isEmpty()) {
            // 通过邀请码查找代理
            Agent agentByCode = agentService.getByInviteCode(inviteCode);
            if (agentByCode == null) {
                throw new BusinessException("代理邀请码无效");
            }
            if (agentByCode.getStatus() == null || agentByCode.getStatus() == 0) {
                throw new BusinessException("代理已被禁用");
            }
            agentId = agentByCode.getId();
        }
        
        // 验证代理是否存在
        if (agentId == null) {
            throw new BusinessException("代理ID不能为空");
        }
        Agent agent = agentService.getById(agentId);
        if (agent == null) {
            throw new BusinessException("代理不存在");
        }
        if (agent.getStatus() == null || agent.getStatus() == 0) {
            throw new BusinessException("代理已被禁用");
        }
        
        // 检查用户是否已被代理绑定
        UserAgent existing = getAgentByUserId(userId);
        if (existing != null) {
            throw new BusinessException("用户已被其他代理绑定");
        }
        
        // 获取用户信息（用于设置username）
        org.co.framework.entity.H5User h5User = null;
        if (h5UserService != null) {
            try {
                h5User = h5UserService.getById(userId);
            } catch (Exception e) {
                // 忽略异常，username可以为空
            }
        }
        
        // 创建代理关系
        UserAgent userAgent = new UserAgent();
        userAgent.setAgentId(agentId);
        userAgent.setAgentName(agent.getAgentName());
        userAgent.setAgentCode(agent.getAgentCode());
        userAgent.setUserId(userId);
        userAgent.setUsername(h5User != null ? h5User.getUsername() : null);
        userAgent.setAgentLevel(agent.getAgentLevel());
        userAgent.setParentAgentId(agent.getParentAgentId());
        userAgent.setInviteCode(inviteCode);
        userAgent.setStatus(1);
        userAgent.setBindTime(LocalDateTime.now());
        userAgent.setCreateTime(LocalDateTime.now());
        userAgent.setUpdateTime(LocalDateTime.now());
        
        this.save(userAgent);
        
        return userAgent;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unbindAgent(Long userId) {
        UserAgent userAgent = getAgentByUserId(userId);
        if (userAgent != null) {
            userAgent.setStatus(0);
            userAgent.setUnbindTime(LocalDateTime.now());
            userAgent.setUpdateTime(LocalDateTime.now());
            this.updateById(userAgent);
        }
    }
    
    @Override
    public boolean isUserBound(Long userId) {
        return getAgentByUserId(userId) != null;
    }
    
    @Override
    public List<UserAgent> getSubAgents(Long agentId) {
        if (agentId == null) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<UserAgent> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserAgent::getParentAgentId, agentId)
               .eq(UserAgent::getStatus, 1)
               .orderByAsc(UserAgent::getAgentLevel);
        return this.list(wrapper);
    }
    
    @Override
    public List<UserAgent> getAllSubUsers(Long agentId) {
        List<UserAgent> allUsers = new ArrayList<>();
        
        // 获取直接代理的用户
        List<UserAgent> directUsers = getUsersByAgentId(agentId);
        allUsers.addAll(directUsers);
        
        // 递归获取下级代理的用户
        List<UserAgent> subAgents = getSubAgents(agentId);
        for (UserAgent subAgent : subAgents) {
            // 获取下级代理的用户
            List<UserAgent> subUsers = getAllSubUsers(subAgent.getAgentId());
            allUsers.addAll(subUsers);
        }
        
        return allUsers;
    }
    
    @Override
    public boolean hasPermission(Long agentId, Long userId) {
        if (agentId == null || userId == null) {
            return false;
        }
        
        // 检查是否是直接代理
        UserAgent userAgent = getAgentByUserId(userId);
        if (userAgent == null) {
            return false;
        }
        
        // 检查是否是直接代理或上级代理
        Long currentAgentId = userAgent.getAgentId();
        Agent currentAgent = agentService.getById(currentAgentId);
        while (currentAgent != null) {
            if (currentAgent.getId().equals(agentId)) {
                return true;
            }
            // 查找上级代理
            if (currentAgent.getParentAgentId() == null) {
                break;
            }
            currentAgent = agentService.getById(currentAgent.getParentAgentId());
        }
        
        return false;
    }
}
