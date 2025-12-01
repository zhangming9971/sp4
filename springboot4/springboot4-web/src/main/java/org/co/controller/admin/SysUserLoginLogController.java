package org.co.controller.admin;

import org.co.common.dto.BaseResponse;
import org.co.framework.annotation.RequiresPermission;
import org.co.framework.entity.SysUserLoginLog;
import org.co.framework.pojo.PageParam;
import org.co.framework.pojo.PageResult;
import org.co.service.log.SysUserLoginLogService;
import org.co.service.mapper.SysUserLoginLogMapper;
import org.co.service.record.RecordService;
import org.co.service.record.enums.RecordType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统用户登录日志管理控制器
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/admin/system/user-login-logs")
public class SysUserLoginLogController {
    
    @Autowired
    private SysUserLoginLogService sysUserLoginLogService;
    
    @Autowired
    private SysUserLoginLogMapper sysUserLoginLogMapper;
    
    @Autowired
    private RecordService recordService;
    
    /**
     * 获取登录日志列表（分页）
     */
    @GetMapping
    @RequiresPermission("system:login-log:query")
    public BaseResponse<PageResult<SysUserLoginLog>> getLoginLogList(
            PageParam pageParam,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String account,
            @RequestParam(required = false) String loginIp,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer riskLevel) {
        
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysUserLoginLog> wrapper = 
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        wrapper.eq(userId != null, SysUserLoginLog::getUserId, userId)
               .like(username != null && !username.isEmpty(), SysUserLoginLog::getUsername, username)
               .like(account != null && !account.isEmpty(), SysUserLoginLog::getAccount, account)
               .like(loginIp != null && !loginIp.isEmpty(), SysUserLoginLog::getLoginIp, loginIp)
               .eq(status != null, SysUserLoginLog::getStatus, status)
               .eq(riskLevel != null, SysUserLoginLog::getRiskLevel, riskLevel)
               .orderByDesc(SysUserLoginLog::getCreateTime);
        
        PageResult<SysUserLoginLog> pageResult = sysUserLoginLogMapper.selectPage(pageParam, wrapper);
        return BaseResponse.success(pageResult);
    }
    
    /**
     * 根据ID获取登录日志详情
     */
    @GetMapping("/{id}")
    @RequiresPermission("system:login-log:query")
    public BaseResponse<SysUserLoginLog> getLoginLogById(@PathVariable Long id) {
        SysUserLoginLog log = sysUserLoginLogService.getById(id);
        return BaseResponse.success(log);
    }
    
    /**
     * 删除登录日志
     */
    @DeleteMapping("/{id}")
    @RequiresPermission("system:login-log:delete")
    public BaseResponse<Void> deleteLoginLog(@PathVariable Long id) {
        sysUserLoginLogService.removeById(id);
        return BaseResponse.success(null);
    }
    
    /**
     * 批量删除登录日志
     */
    @DeleteMapping("/batch")
    @RequiresPermission("system:login-log:delete")
    public BaseResponse<Void> batchDeleteLoginLogs(@RequestBody List<Long> ids) {
        sysUserLoginLogService.removeByIds(ids);
        return BaseResponse.success(null);
    }
    
    /**
     * 清理指定天数之前的日志
     */
    @DeleteMapping("/clean")
    @RequiresPermission("system:login-log:delete")
    public BaseResponse<java.util.Map<String, Object>> cleanLoginLogs(@RequestParam(defaultValue = "30") int days) {
        java.time.LocalDateTime beforeDate = java.time.LocalDateTime.now().minusDays(days);
        int deletedCount = recordService.clean(RecordType.USER_LOGIN_LOG, beforeDate);
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("deletedCount", deletedCount);
        result.put("days", days);
        return BaseResponse.success(result);
    }
}

