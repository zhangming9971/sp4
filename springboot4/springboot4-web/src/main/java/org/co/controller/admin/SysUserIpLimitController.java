package org.co.controller.admin;

import org.co.common.dto.BaseResponse;
import org.co.framework.annotation.RequiresPermission;
import org.co.framework.entity.SysUserIpLimit;
import org.co.framework.pojo.PageParam;
import org.co.framework.pojo.PageResult;
import org.co.service.SysUserIpLimitService;
import org.co.service.mapper.SysUserIpLimitMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户IP登录限制管理控制器
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/admin/system/user-ip-limits")
public class SysUserIpLimitController {
    
    @Autowired
    private SysUserIpLimitService sysUserIpLimitService;
    
    @Autowired
    private SysUserIpLimitMapper sysUserIpLimitMapper;
    
    /**
     * 获取IP限制列表（分页）
     */
    @GetMapping
    @RequiresPermission("system:ip-limit:query")
    public BaseResponse<PageResult<SysUserIpLimit>> getIpLimitList(
            PageParam pageParam,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Integer limitType,
            @RequestParam(required = false) Integer status) {
        
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysUserIpLimit> wrapper = 
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        wrapper.eq(userId != null, SysUserIpLimit::getUserId, userId)
               .like(username != null && !username.isEmpty(), SysUserIpLimit::getUsername, username)
               .eq(limitType != null, SysUserIpLimit::getLimitType, limitType)
               .eq(status != null, SysUserIpLimit::getStatus, status)
               .orderByDesc(SysUserIpLimit::getCreateTime);
        
        PageResult<SysUserIpLimit> pageResult = sysUserIpLimitMapper.selectPage(pageParam, wrapper);
        return BaseResponse.success(pageResult);
    }
    
    /**
     * 根据ID获取IP限制详情
     */
    @GetMapping("/{id}")
    @RequiresPermission("system:ip-limit:query")
    public BaseResponse<SysUserIpLimit> getIpLimitById(@PathVariable Long id) {
        SysUserIpLimit ipLimit = sysUserIpLimitService.getById(id);
        return BaseResponse.success(ipLimit);
    }
    
    /**
     * 根据用户ID获取IP限制
     */
    @GetMapping("/user/{userId}")
    @RequiresPermission("system:ip-limit:query")
    public BaseResponse<SysUserIpLimit> getIpLimitByUserId(@PathVariable Long userId) {
        SysUserIpLimit ipLimit = sysUserIpLimitMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysUserIpLimit>()
                        .eq(SysUserIpLimit::getUserId, userId)
                        .orderByDesc(SysUserIpLimit::getCreateTime)
                        .last("LIMIT 1")
        );
        return BaseResponse.success(ipLimit);
    }
    
    /**
     * 创建IP限制
     */
    @PostMapping
    @RequiresPermission("system:ip-limit:create")
    public BaseResponse<SysUserIpLimit> createIpLimit(@RequestBody SysUserIpLimit ipLimit) {
        sysUserIpLimitService.save(ipLimit);
        return BaseResponse.success(ipLimit);
        
    }
    
    /**
     * 更新IP限制
     */
    @PutMapping("/{id}")
    @RequiresPermission("system:ip-limit:update")
    public BaseResponse<SysUserIpLimit> updateIpLimit(@PathVariable Long id, @RequestBody SysUserIpLimit ipLimit) {
        ipLimit.setId(id);
        sysUserIpLimitService.updateById(ipLimit);
        return BaseResponse.success(ipLimit);
    }
    
    /**
     * 删除IP限制
     */
    @DeleteMapping("/{id}")
    @RequiresPermission("system:ip-limit:delete")
    public BaseResponse<Void> deleteIpLimit(@PathVariable Long id) {
        sysUserIpLimitService.removeById(id);
        return BaseResponse.success(null);
    }
    
    /**
     * 批量删除IP限制
     */
    @DeleteMapping("/batch")
    @RequiresPermission("system:ip-limit:delete")
    public BaseResponse<Void> batchDeleteIpLimits(@RequestBody List<Long> ids) {
        sysUserIpLimitService.removeByIds(ids);
        return BaseResponse.success(null);
    }
    
    /**
     * 测试IP是否允许
     */
    @PostMapping("/test")
    @RequiresPermission("system:ip-limit:query")
    public BaseResponse<Boolean> testIpAllowed(@RequestBody TestIpRequest request) {
        boolean allowed = sysUserIpLimitService.isIpAllowed(request.getUserId(), request.getUsername(), request.getIp());
        return BaseResponse.success(allowed);
    }
    
    /**
     * 测试IP请求DTO
     */
    public static class TestIpRequest {
        private Long userId;
        private String username;
        private String ip;
        
        public Long getUserId() {
            return userId;
        }
        
        public void setUserId(Long userId) {
            this.userId = userId;
        }
        
        public String getUsername() {
            return username;
        }
        
        public void setUsername(String username) {
            this.username = username;
        }
        
        public String getIp() {
            return ip;
        }
        
        public void setIp(String ip) {
            this.ip = ip;
        }
    }
}

