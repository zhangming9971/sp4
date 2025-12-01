package org.co.controller.admin;

import org.co.common.dto.BaseResponse;
import org.co.framework.annotation.RequiresPermission;
import org.co.framework.entity.SysLoginRiskLog;
import org.co.framework.pojo.PageParam;
import org.co.framework.pojo.PageResult;
import org.co.service.SysLoginRiskLogService;
import org.co.service.mapper.SysLoginRiskLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 登录风险记录管理控制器
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/admin/system/login-risk-logs")
public class SysLoginRiskLogController {
    
    @Autowired
    private SysLoginRiskLogService sysLoginRiskLogService;
    
    @Autowired
    private SysLoginRiskLogMapper sysLoginRiskLogMapper;
    
    /**
     * 获取风险记录列表（分页）
     */
    @GetMapping
    @RequiresPermission("system:risk-log:query")
    public BaseResponse<PageResult<SysLoginRiskLog>> getRiskLogList(
            PageParam pageParam,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String userType,
            @RequestParam(required = false) String riskType,
            @RequestParam(required = false) Integer riskLevel,
            @RequestParam(required = false) Integer handleStatus) {
        
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysLoginRiskLog> wrapper = 
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        wrapper.eq(userId != null, SysLoginRiskLog::getUserId, userId)
               .like(username != null && !username.isEmpty(), SysLoginRiskLog::getUsername, username)
               .eq(userType != null && !userType.isEmpty(), SysLoginRiskLog::getUserType, userType)
               .eq(riskType != null && !riskType.isEmpty(), SysLoginRiskLog::getRiskType, riskType)
               .eq(riskLevel != null, SysLoginRiskLog::getRiskLevel, riskLevel)
               .eq(handleStatus != null, SysLoginRiskLog::getHandleStatus, handleStatus)
               .orderByDesc(SysLoginRiskLog::getCreateTime);
        
        PageResult<SysLoginRiskLog> pageResult = sysLoginRiskLogMapper.selectPage(pageParam, wrapper);
        return BaseResponse.success(pageResult);
    }
    
    /**
     * 根据ID获取风险记录详情
     */
    @GetMapping("/{id}")
    @RequiresPermission("system:risk-log:query")
    public BaseResponse<SysLoginRiskLog> getRiskLogById(@PathVariable Long id) {
        SysLoginRiskLog log = sysLoginRiskLogService.getById(id);
        return BaseResponse.success(log);
    }
    
    /**
     * 处理风险记录
     */
    @PutMapping("/{id}/handle")
    @RequiresPermission("system:risk-log:handle")
    public BaseResponse<Void> handleRiskLog(@PathVariable Long id, @RequestBody HandleRiskLogRequest request) {
        SysLoginRiskLog log = sysLoginRiskLogService.getById(id);
        if (log == null) {
            return BaseResponse.error("风险记录不存在");
        }
        
        log.setHandleStatus(1);
        log.setHandleRemark(request.getHandleRemark());
        log.setHandler(org.co.framework.util.UserContext.getUsername());
        log.setHandleTime(java.time.LocalDateTime.now());
        
        sysLoginRiskLogService.updateById(log);
        return BaseResponse.success(null);
    }
    
    /**
     * 删除风险记录
     */
    @DeleteMapping("/{id}")
    @RequiresPermission("system:risk-log:delete")
    public BaseResponse<Void> deleteRiskLog(@PathVariable Long id) {
        sysLoginRiskLogService.removeById(id);
        return BaseResponse.success(null);
    }
    
    /**
     * 批量删除风险记录
     */
    @DeleteMapping("/batch")
    @RequiresPermission("system:risk-log:delete")
    public BaseResponse<Void> batchDeleteRiskLogs(@RequestBody List<Long> ids) {
        sysLoginRiskLogService.removeByIds(ids);
        return BaseResponse.success(null);
    }
    
    /**
     * 处理风险记录请求DTO
     */
    public static class HandleRiskLogRequest {
        private String handleRemark;
        
        public String getHandleRemark() {
            return handleRemark;
        }
        
        public void setHandleRemark(String handleRemark) {
            this.handleRemark = handleRemark;
        }
    }
}

