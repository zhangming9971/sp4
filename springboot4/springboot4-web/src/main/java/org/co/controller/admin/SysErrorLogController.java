package org.co.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.co.common.dto.BaseResponse;
import org.co.framework.annotation.RequiresPermission;
import org.co.framework.entity.SysErrorLog;
import org.co.framework.pojo.PageParam;
import org.co.framework.pojo.PageResult;
import org.co.service.SysErrorLogService;
import org.co.service.mapper.SysErrorLogMapper;
import org.co.service.record.RecordService;
import org.co.service.record.enums.RecordType;
import org.co.framework.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统错误日志控制（后台管理）
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/admin/system/error-logs")
public class SysErrorLogController {
    
    @Autowired
    private SysErrorLogService sysErrorLogService;
    
    @Autowired
    private SysErrorLogMapper sysErrorLogMapper;
    
    @Autowired
    private RecordService recordService;
    
    /**
     * 获取错误日志列表（分页）
     */
    @GetMapping
    @RequiresPermission("system:log:query")
    public BaseResponse<PageResult<SysErrorLog>> getErrorLogList(
            PageParam pageParam,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String errorType,
            @RequestParam(required = false) Integer handleStatus) {
        LambdaQueryWrapper<SysErrorLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(userId != null, SysErrorLog::getUserId, userId)
               .like(username != null && !username.isEmpty(), SysErrorLog::getUsername, username)
               .like(errorType != null && !errorType.isEmpty(), SysErrorLog::getErrorType, errorType)
               .eq(handleStatus != null, SysErrorLog::getHandleStatus, handleStatus)
               .orderByDesc(SysErrorLog::getCreateTime);
        
        PageResult<SysErrorLog> pageResult = sysErrorLogMapper.selectPage(pageParam, wrapper);
        return BaseResponse.success(pageResult);
    }
    
    /**
     * 根据ID获取错误日志
     */
    @GetMapping("/{id}")
    @RequiresPermission("system:log:query")
    public BaseResponse<SysErrorLog> getErrorLogById(@PathVariable Long id) {
        SysErrorLog log = sysErrorLogService.getById(id);
        return BaseResponse.success(log);
    }
    
    /**
     * 处理错误日志
     */
    @PutMapping("/{id}/handle")
    @RequiresPermission("system:log:edit")
    public BaseResponse<Void> handleErrorLog(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        String handleRemark = request.get("handleRemark");
        String handler = UserContext.getUsername();
        sysErrorLogService.handleError(id, handler, handleRemark);
        return BaseResponse.success(null);
    }
    
    /**
     * 删除错误日志
     */
    @DeleteMapping("/{id}")
    @RequiresPermission("system:log:delete")
    public BaseResponse<Void> deleteErrorLog(@PathVariable Long id) {
        sysErrorLogService.removeById(id);
        return BaseResponse.success(null);
    }
    
    /**
     * 批量删除错误日志
     */
    @DeleteMapping("/batch")
    @RequiresPermission("system:log:delete")
    public BaseResponse<Void> batchDeleteErrorLog(@RequestBody List<Long> ids) {
        sysErrorLogService.removeByIds(ids);
        return BaseResponse.success(null);
    }
    
    /**
     * 清理指定天数之前的日志
     */
    @DeleteMapping("/clean")
    @RequiresPermission("system:log:delete")
    public BaseResponse<Map<String, Object>> cleanLogs(@RequestParam Integer days) {
        java.time.LocalDateTime beforeTime = java.time.LocalDateTime.now().minusDays(days);
        int deletedCount = recordService.clean(RecordType.ERROR_LOG, beforeTime);
        Map<String, Object> result = new HashMap<>();
        result.put("deletedCount", deletedCount);
        result.put("beforeTime", beforeTime);
        return BaseResponse.success(result);
    }
    
    /**
     * 获取错误日志统计信息
     */
    @GetMapping("/statistics")
    @RequiresPermission("system:log:query")
    public BaseResponse<Map<String, Object>> getStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        // 总错误数
        long totalCount = sysErrorLogService.count();
        statistics.put("totalCount", totalCount);
        
        // 已处理数量
        long handledCount = sysErrorLogService.count(
            new LambdaQueryWrapper<SysErrorLog>().eq(SysErrorLog::getHandleStatus, 1)
        );
        statistics.put("handledCount", handledCount);
        
        // 未处理数量
        long unhandledCount = sysErrorLogService.count(
            new LambdaQueryWrapper<SysErrorLog>().eq(SysErrorLog::getHandleStatus, 0)
        );
        statistics.put("unhandledCount", unhandledCount);
        
        // 按错误类型统计
        List<SysErrorLog> typeLogs = sysErrorLogService.list(
            new LambdaQueryWrapper<SysErrorLog>()
                .select(SysErrorLog::getErrorType)
                .isNotNull(SysErrorLog::getErrorType)
        );
        Map<String, Long> typeCountMap = new HashMap<>();
        for (SysErrorLog log : typeLogs) {
            String errorType = log.getErrorType();
            if (errorType != null && !errorType.isEmpty()) {
                typeCountMap.put(errorType, typeCountMap.getOrDefault(errorType, 0L) + 1);
            }
        }
        List<Map<String, Object>> typeStatistics = new java.util.ArrayList<>();
        for (Map.Entry<String, Long> entry : typeCountMap.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("errorType", entry.getKey());
            item.put("count", entry.getValue());
            typeStatistics.add(item);
        }
        statistics.put("typeStatistics", typeStatistics);
        
        // 按时间段统计
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        java.time.LocalDateTime todayStart = now.toLocalDate().atStartOfDay();
        java.time.LocalDateTime weekStart = now.minusDays(now.getDayOfWeek().getValue() - 1).toLocalDate().atStartOfDay();
        java.time.LocalDateTime monthStart = now.withDayOfMonth(1).toLocalDate().atStartOfDay();
        
        long todayCount = sysErrorLogService.count(
            new LambdaQueryWrapper<SysErrorLog>().ge(SysErrorLog::getCreateTime, todayStart)
        );
        long weekCount = sysErrorLogService.count(
            new LambdaQueryWrapper<SysErrorLog>().ge(SysErrorLog::getCreateTime, weekStart)
        );
        long monthCount = sysErrorLogService.count(
            new LambdaQueryWrapper<SysErrorLog>().ge(SysErrorLog::getCreateTime, monthStart)
        );
        
        Map<String, Object> timeStatistics = new HashMap<>();
        timeStatistics.put("today", todayCount);
        timeStatistics.put("week", weekCount);
        timeStatistics.put("month", monthCount);
        statistics.put("timeStatistics", timeStatistics);
        
        // 按处理状态统计
        Map<String, Object> handleStatusStatistics = new HashMap<>();
        handleStatusStatistics.put("handled", handledCount);
        handleStatusStatistics.put("unhandled", unhandledCount);
        statistics.put("handleStatusStatistics", handleStatusStatistics);
        
        return BaseResponse.success(statistics);
    }
}

