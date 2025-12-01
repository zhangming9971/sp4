package org.co.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.co.common.dto.BaseResponse;
import org.co.framework.entity.Agent;
import org.co.framework.annotation.OperateLog;
import org.co.framework.annotation.RequiresPermission;
import org.co.framework.entity.SysUser;
import org.co.framework.pojo.PageParam;
import org.co.framework.pojo.PageResult;
import org.co.service.AgentService;
import org.co.service.SysUserService;
import org.co.service.mapper.AgentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 代理管理控制器（后台管理）
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/admin/agents")
public class AgentController {
    
    @Autowired
    private AgentService agentService;
    
    @Autowired
    private AgentMapper agentMapper;
    
    @Autowired
    private SysUserService sysUserService;
    
    /**
     * 获取代理列表（分页）
     * 
     * @param pageParam 分页参数
     * @param agentName 代理名称（可选）
     * @param agentCode 代理编码（可选）
     * @param sysUserId 后台用户ID（可选）
     * @param agentType 代理类型（可选）
     * @param status 状态（可选）
     * @param startTime 创建开始时间（可选）
     * @param endTime 创建结束时间（可选）
     * @return 代理列表
     */
    @GetMapping("/list")
    @RequiresPermission("agent:query")
    public BaseResponse<PageResult<Agent>> getAgentList(
            PageParam pageParam,
            @RequestParam(required = false) String agentName,
            @RequestParam(required = false) String agentCode,
            @RequestParam(required = false) Long sysUserId,
            @RequestParam(required = false) Integer agentType,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        
        LambdaQueryWrapper<Agent> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(agentName != null && !agentName.isEmpty(), Agent::getAgentName, agentName)
               .like(agentCode != null && !agentCode.isEmpty(), Agent::getAgentCode, agentCode)
               .eq(sysUserId != null, Agent::getSysUserId, sysUserId)
               .eq(agentType != null, Agent::getAgentType, agentType)
               .eq(status != null, Agent::getStatus, status)
               .ge(startTime != null, Agent::getCreateTime, startTime)
               .le(endTime != null, Agent::getCreateTime, endTime)
               .orderByDesc(Agent::getCreateTime);
        
        PageResult<Agent> pageResult = agentMapper.selectPage(pageParam, wrapper);
        return BaseResponse.success(pageResult);
    }
    
    /**
     * 根据ID获取代理详情
     * 
     * @param id 代理ID
     * @return 代理详情
     */
    @GetMapping("/{id}")
    @RequiresPermission("agent:query")
    public BaseResponse<Agent> getAgentById(@PathVariable Long id) {
        Agent agent = agentService.getById(id);
        if (agent == null) {
            return BaseResponse.error("代理不存在");
        }
        return BaseResponse.success(agent);
    }
    
    /**
     * 创建代理
     * 
     * @param agent 代理信息
     * @return 创建的代理
     */
    @PostMapping
    @RequiresPermission("agent:add")
    @OperateLog(module = "代理管理", operateType = "CREATE", content = "创建代理")
    public BaseResponse<Agent> createAgent(@RequestBody Agent agent) {
        // 如果关联了后台用户，验证用户是否存在
        if (agent.getSysUserId() != null) {
            SysUser sysUser = sysUserService.getById(agent.getSysUserId());
            if (sysUser == null) {
                return BaseResponse.error("关联的后台用户不存在");
            }
            agent.setSysUsername(sysUser.getUsername());
        }
        
        // 设置默认值
        if (agent.getAgentLevel() == null) {
            agent.setAgentLevel(1);
        }
        if (agent.getAgentType() == null) {
            agent.setAgentType(1);
        }
        if (agent.getStatus() == null) {
            agent.setStatus(1);
        }
        
        // 使用服务创建代理（会自动生成代理编码和邀请码）
        Agent createdAgent = agentService.createAgent(agent);
        
        return BaseResponse.success(createdAgent);
    }
    
    /**
     * 更新代理信息
     * 
     * @param id 代理ID
     * @param agent 代理信息
     * @return 更新后的代理
     */
    @PutMapping("/{id}")
    @RequiresPermission("agent:edit")
    @OperateLog(module = "代理管理", operateType = "UPDATE", content = "更新代理")
    public BaseResponse<Agent> updateAgent(@PathVariable Long id, @RequestBody Agent agent) {
        Agent existingAgent = agentService.getById(id);
        if (existingAgent == null) {
            return BaseResponse.error("代理不存在");
        }
        
        // 如果关联了后台用户，验证用户是否存在
        if (agent.getSysUserId() != null && !agent.getSysUserId().equals(existingAgent.getSysUserId())) {
            SysUser sysUser = sysUserService.getById(agent.getSysUserId());
            if (sysUser == null) {
                return BaseResponse.error("关联的后台用户不存在");
            }
            agent.setSysUsername(sysUser.getUsername());
        }
        
        // 不允许修改代理编码和邀请码
        agent.setAgentCode(null);
        agent.setInviteCode(null);
        
        agent.setId(id);
        agentService.updateById(agent);
        
        return BaseResponse.success(agent);
    }
    
    /**
     * 删除代理
     * 
     * @param id 代理ID
     * @return 响应
     */
    @DeleteMapping("/{id}")
    @RequiresPermission("agent:delete")
    @OperateLog(module = "代理管理", operateType = "DELETE", content = "删除代理")
    public BaseResponse<Void> deleteAgent(@PathVariable Long id) {
        agentService.removeById(id);
        return BaseResponse.success(null);
    }
    
    /**
     * 批量删除代理
     * 
     * @param ids 代理ID列表
     * @return 响应
     */
    @DeleteMapping("/batch")
    @RequiresPermission("agent:delete")
    @OperateLog(module = "代理管理", operateType = "DELETE", content = "批量删除代理")
    public BaseResponse<Void> batchDeleteAgents(@RequestBody List<Long> ids) {
        agentService.removeByIds(ids);
        return BaseResponse.success(null);
    }
    
    /**
     * 启用/禁用代理
     * 
     * @param id 代理ID
     * @param status 状态：0-禁用，1-启用
     * @return 响应
     */
    @PutMapping("/{id}/status")
    @RequiresPermission("agent:edit")
    @OperateLog(module = "代理管理", operateType = "UPDATE", content = "修改代理状态")
    public BaseResponse<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        Agent agent = agentService.getById(id);
        if (agent == null) {
            return BaseResponse.error("代理不存在");
        }
        
        agent.setStatus(status);
        agentService.updateById(agent);
        
        return BaseResponse.success(null);
    }
    
    /**
     * 获取下级代理列表
     * 
     * @param id 代理ID
     * @return 下级代理列表
     */
    @GetMapping("/{id}/sub-agents")
    @RequiresPermission("agent:query")
    public BaseResponse<List<Agent>> getSubAgents(@PathVariable Long id) {
        List<Agent> subAgents = agentService.getSubAgents(id);
        return BaseResponse.success(subAgents);
    }
    
    /**
     * 获取所有下级代理（包括多级）
     * 
     * @param id 代理ID
     * @return 所有下级代理列表
     */
    @GetMapping("/{id}/all-sub-agents")
    @RequiresPermission("agent:query")
    public BaseResponse<List<Agent>> getAllSubAgents(@PathVariable Long id) {
        List<Agent> allSubAgents = agentService.getAllSubAgents(id);
        return BaseResponse.success(allSubAgents);
    }
    
    /**
     * 重新生成邀请码
     * 
     * @param id 代理ID
     * @return 新的邀请码
     */
    @PutMapping("/{id}/regenerate-invite-code")
    @RequiresPermission("agent:edit")
    @OperateLog(module = "代理管理", operateType = "UPDATE", content = "重新生成代理邀请码")
    public BaseResponse<Map<String, String>> regenerateInviteCode(@PathVariable Long id) {
        Agent agent = agentService.getById(id);
        if (agent == null) {
            return BaseResponse.error("代理不存在");
        }
        
        String newInviteCode = agentService.generateInviteCode();
        agent.setInviteCode(newInviteCode);
        agentService.updateById(agent);
        
        Map<String, String> result = new HashMap<>();
        result.put("inviteCode", newInviteCode);
        
        return BaseResponse.success(result);
    }
}

