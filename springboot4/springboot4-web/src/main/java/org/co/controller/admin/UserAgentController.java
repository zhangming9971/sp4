package org.co.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.co.common.dto.BaseResponse;
import org.co.framework.entity.Agent;
import org.co.framework.entity.H5User;
import org.co.framework.entity.UserAgent;
import org.co.framework.annotation.OperateLog;
import org.co.framework.annotation.RequiresPermission;
import org.co.framework.pojo.PageParam;
import org.co.framework.pojo.PageResult;
import org.co.service.AgentService;
import org.co.service.H5UserService;
import org.co.service.UserAgentService;
import org.co.service.mapper.UserAgentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户代理关系管理控制器（后台管理）
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/admin/user-agents")
public class UserAgentController {
    
    @Autowired
    private UserAgentService userAgentService;
    
    @Autowired
    private UserAgentMapper userAgentMapper;
    
    @Autowired
    private AgentService agentService;
    
    @Autowired
    private H5UserService h5UserService;
    
    /**
     * 获取用户代理关系列表（分页）
     * 
     * @param pageParam 分页参数
     * @param agentId 代理ID（可选）
     * @param userId 用户ID（可选）
     * @param agentName 代理名称（可选）
     * @param username 用户名（可选）
     * @param status 状态（可选）
     * @param startTime 绑定开始时间（可选）
     * @param endTime 绑定结束时间（可选）
     * @return 用户代理关系列表
     */
    @GetMapping("/list")
    @RequiresPermission("user-agent:query")
    public BaseResponse<PageResult<UserAgent>> getUserAgentList(
            PageParam pageParam,
            @RequestParam(required = false) Long agentId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String agentName,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        
        LambdaQueryWrapper<UserAgent> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(agentId != null, UserAgent::getAgentId, agentId)
               .eq(userId != null, UserAgent::getUserId, userId)
               .like(agentName != null && !agentName.isEmpty(), UserAgent::getAgentName, agentName)
               .like(username != null && !username.isEmpty(), UserAgent::getUsername, username)
               .eq(status != null, UserAgent::getStatus, status)
               .ge(startTime != null, UserAgent::getBindTime, startTime)
               .le(endTime != null, UserAgent::getBindTime, endTime)
               .orderByDesc(UserAgent::getBindTime);
        
        PageResult<UserAgent> pageResult = userAgentMapper.selectPage(pageParam, wrapper);
        return BaseResponse.success(pageResult);
    }
    
    /**
     * 根据ID获取用户代理关系详情
     * 
     * @param id 关系ID
     * @return 用户代理关系详情
     */
    @GetMapping("/{id}")
    @RequiresPermission("user-agent:query")
    public BaseResponse<UserAgent> getUserAgentById(@PathVariable Long id) {
        UserAgent userAgent = userAgentService.getById(id);
        if (userAgent == null) {
            return BaseResponse.error("关系不存在");
        }
        return BaseResponse.success(userAgent);
    }
    
    /**
     * 根据用户ID获取代理关系
     * 
     * @param userId 用户ID
     * @return 代理关系
     */
    @GetMapping("/user/{userId}")
    @RequiresPermission("user-agent:query")
    public BaseResponse<UserAgent> getUserAgentByUserId(@PathVariable Long userId) {
        UserAgent userAgent = userAgentService.getAgentByUserId(userId);
        return BaseResponse.success(userAgent);
    }
    
    /**
     * 根据代理ID获取所有被代理的用户列表
     * 
     * @param agentId 代理ID
     * @return 被代理用户列表
     */
    @GetMapping("/agent/{agentId}/users")
    @RequiresPermission("user-agent:query")
    public BaseResponse<List<UserAgent>> getUsersByAgentId(@PathVariable Long agentId) {
        List<UserAgent> userAgents = userAgentService.getUsersByAgentId(agentId);
        return BaseResponse.success(userAgents);
    }
    
    /**
     * 建立用户代理关系
     * 
     * @param request 绑定请求
     * @return 代理关系
     */
    @PostMapping
    @RequiresPermission("user-agent:add")
    @OperateLog(module = "用户代理关系管理", operateType = "CREATE", content = "建立用户代理关系")
    public BaseResponse<UserAgent> bindAgent(@RequestBody Map<String, Object> request) {
        Long agentId = Long.valueOf(request.get("agentId").toString());
        Long userId = Long.valueOf(request.get("userId").toString());
        String inviteCode = request.containsKey("inviteCode") ? request.get("inviteCode").toString() : null;
        
        // 验证代理是否存在
        Agent agent = agentService.getById(agentId);
        if (agent == null) {
            return BaseResponse.error("代理不存在");
        }
        
        // 验证用户是否存在
        H5User user = h5UserService.getById(userId);
        if (user == null) {
            return BaseResponse.error("用户不存在");
        }
        
        // 检查用户是否已被代理
        if (userAgentService.isUserBound(userId)) {
            return BaseResponse.error("用户已被其他代理绑定");
        }
        
        // 建立代理关系
        UserAgent userAgent = userAgentService.bindAgent(agentId, userId, inviteCode);
        
        return BaseResponse.success(userAgent);
    }
    
    /**
     * 解除用户代理关系
     * 
     * @param userId 用户ID
     * @return 响应
     */
    @DeleteMapping("/user/{userId}")
    @RequiresPermission("user-agent:delete")
    @OperateLog(module = "用户代理关系管理", operateType = "DELETE", content = "解除用户代理关系")
    public BaseResponse<Void> unbindAgent(@PathVariable Long userId) {
        userAgentService.unbindAgent(userId);
        return BaseResponse.success(null);
    }
    
    /**
     * 删除用户代理关系
     * 
     * @param id 关系ID
     * @return 响应
     */
    @DeleteMapping("/{id}")
    @RequiresPermission("user-agent:delete")
    @OperateLog(module = "用户代理关系管理", operateType = "DELETE", content = "删除用户代理关系")
    public BaseResponse<Void> deleteUserAgent(@PathVariable Long id) {
        userAgentService.removeById(id);
        return BaseResponse.success(null);
    }
    
    /**
     * 批量删除用户代理关系
     * 
     * @param ids 关系ID列表
     * @return 响应
     */
    @DeleteMapping("/batch")
    @RequiresPermission("user-agent:delete")
    @OperateLog(module = "用户代理关系管理", operateType = "DELETE", content = "批量删除用户代理关系")
    public BaseResponse<Void> batchDeleteUserAgents(@RequestBody List<Long> ids) {
        userAgentService.removeByIds(ids);
        return BaseResponse.success(null);
    }
    
    /**
     * 获取代理的下级代理列表
     * 
     * @param agentId 代理ID
     * @return 下级代理列表
     */
    @GetMapping("/agent/{agentId}/sub-agents")
    @RequiresPermission("user-agent:query")
    public BaseResponse<List<UserAgent>> getSubAgents(@PathVariable Long agentId) {
        List<UserAgent> subAgents = userAgentService.getSubAgents(agentId);
        return BaseResponse.success(subAgents);
    }
    
    /**
     * 获取代理的所有下级用户（包括多级代理的用户）
     * 
     * @param agentId 代理ID
     * @return 所有下级用户列表
     */
    @GetMapping("/agent/{agentId}/all-sub-users")
    @RequiresPermission("user-agent:query")
    public BaseResponse<List<UserAgent>> getAllSubUsers(@PathVariable Long agentId) {
        List<UserAgent> allSubUsers = userAgentService.getAllSubUsers(agentId);
        return BaseResponse.success(allSubUsers);
    }
    
    /**
     * 检查代理是否有权限管理指定用户
     * 
     * @param agentId 代理ID
     * @param userId 用户ID
     * @return 是否有权限
     */
    @GetMapping("/check-permission")
    @RequiresPermission("user-agent:query")
    public BaseResponse<Map<String, Boolean>> checkPermission(
            @RequestParam Long agentId,
            @RequestParam Long userId) {
        boolean hasPermission = userAgentService.hasPermission(agentId, userId);
        
        Map<String, Boolean> result = new HashMap<>();
        result.put("hasPermission", hasPermission);
        
        return BaseResponse.success(result);
    }
}

