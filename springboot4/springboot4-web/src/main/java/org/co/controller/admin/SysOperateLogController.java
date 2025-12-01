package org.co.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.co.common.dto.BaseResponse;
import org.co.framework.annotation.RequiresPermission;
import org.co.framework.entity.SysOperateLog;
import org.co.framework.pojo.PageParam;
import org.co.framework.pojo.PageResult;
import org.co.service.SysOperateLogService;
import org.co.service.mapper.SysOperateLogMapper;
import org.co.service.record.RecordService;
import org.co.service.record.enums.RecordType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统操作日志控制（后台管理）
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/admin/system/operate-logs")
public class SysOperateLogController {
    
    @Autowired
    private SysOperateLogService sysOperateLogService;
    
    @Autowired
    private SysOperateLogMapper sysOperateLogMapper;
    
    @Autowired
    private RecordService recordService;
    
    /**
     * 获取操作日志列表（分页）
     */
    @GetMapping
    @RequiresPermission("system:log:query")
    public BaseResponse<PageResult<SysOperateLog>> getOperateLogList(
            PageParam pageParam,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) String operateType,
            @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<SysOperateLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(userId != null, SysOperateLog::getUserId, userId)
               .like(username != null && !username.isEmpty(), SysOperateLog::getUsername, username)
               .like(module != null && !module.isEmpty(), SysOperateLog::getModule, module)
               .eq(operateType != null && !operateType.isEmpty(), SysOperateLog::getOperateType, operateType)
               .eq(status != null, SysOperateLog::getStatus, status)
               .orderByDesc(SysOperateLog::getCreateTime);
        
        PageResult<SysOperateLog> pageResult = sysOperateLogMapper.selectPage(pageParam, wrapper);
        return BaseResponse.success(pageResult);
    }
    
    /**
     * 根据ID获取操作日志
     */
    @GetMapping("/{id}")
    @RequiresPermission("system:log:query")
    public BaseResponse<SysOperateLog> getOperateLogById(@PathVariable Long id) {
        SysOperateLog log = sysOperateLogService.getById(id);
        return BaseResponse.success(log);
    }
    
    /**
     * 删除操作日志
     */
    @DeleteMapping("/{id}")
    @RequiresPermission("system:log:delete")
    public BaseResponse<Void> deleteOperateLog(@PathVariable Long id) {
        sysOperateLogService.removeById(id);
        return BaseResponse.success(null);
    }
    
    /**
     * 批量删除操作日志
     */
    @DeleteMapping("/batch")
    @RequiresPermission("system:log:delete")
    public BaseResponse<Void> batchDeleteOperateLog(@RequestBody List<Long> ids) {
        sysOperateLogService.removeByIds(ids);
        return BaseResponse.success(null);
    }
    
    /**
     * 清理指定天数之前的日志
     */
    @DeleteMapping("/clean")
    @RequiresPermission("system:log:delete")
    public BaseResponse<Map<String, Object>> cleanLogs(@RequestParam Integer days) {
        java.time.LocalDateTime beforeTime = java.time.LocalDateTime.now().minusDays(days);
        int deletedCount = recordService.clean(RecordType.OPERATE_LOG, beforeTime);
        Map<String, Object> result = new HashMap<>();
        result.put("deletedCount", deletedCount);
        result.put("beforeTime", beforeTime);
        return BaseResponse.success(result);
    }
    
    /**
     * 获取操作日志统计信息
     */
    @GetMapping("/statistics")
    @RequiresPermission("system:log:query")
    public BaseResponse<Map<String, Object>> getStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        // 总日志数
        long totalCount = sysOperateLogService.count();
        statistics.put("totalCount", totalCount);
        
        // 成功数量
        long successCount = sysOperateLogService.count(
            new LambdaQueryWrapper<SysOperateLog>().eq(SysOperateLog::getStatus, 1)
        );
        statistics.put("successCount", successCount);
        
        // 失败数量
        long failureCount = sysOperateLogService.count(
            new LambdaQueryWrapper<SysOperateLog>().eq(SysOperateLog::getStatus, 0)
        );
        statistics.put("failureCount", failureCount);
        
        // 按模块统计 - 查询所有日志，在内存中统计
        List<SysOperateLog> allLogs = sysOperateLogService.list(
            new LambdaQueryWrapper<SysOperateLog>()
                .select(SysOperateLog::getModule)
                .isNotNull(SysOperateLog::getModule)
        );
        Map<String, Long> moduleCountMap = new HashMap<>();
        for (SysOperateLog log : allLogs) {
            String module = log.getModule();
            if (module != null && !module.isEmpty()) {
                moduleCountMap.put(module, moduleCountMap.getOrDefault(module, 0L) + 1);
            }
        }
        List<Map<String, Object>> moduleStatistics = new java.util.ArrayList<>();
        for (Map.Entry<String, Long> entry : moduleCountMap.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("module", entry.getKey());
            item.put("count", entry.getValue());
            moduleStatistics.add(item);
        }
        statistics.put("moduleStatistics", moduleStatistics);
        
        // 按操作类型统计
        List<SysOperateLog> typeLogs = sysOperateLogService.list(
            new LambdaQueryWrapper<SysOperateLog>()
                .select(SysOperateLog::getOperateType)
                .isNotNull(SysOperateLog::getOperateType)
        );
        Map<String, Long> typeCountMap = new HashMap<>();
        for (SysOperateLog log : typeLogs) {
            String operateType = log.getOperateType();
            if (operateType != null && !operateType.isEmpty()) {
                typeCountMap.put(operateType, typeCountMap.getOrDefault(operateType, 0L) + 1);
            }
        }
        List<Map<String, Object>> typeStatistics = new java.util.ArrayList<>();
        for (Map.Entry<String, Long> entry : typeCountMap.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("operateType", entry.getKey());
            item.put("count", entry.getValue());
            typeStatistics.add(item);
        }
        statistics.put("typeStatistics", typeStatistics);
        
        // 按时间段统计
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        java.time.LocalDateTime todayStart = now.toLocalDate().atStartOfDay();
        java.time.LocalDateTime weekStart = now.minusDays(now.getDayOfWeek().getValue() - 1).toLocalDate().atStartOfDay();
        java.time.LocalDateTime monthStart = now.withDayOfMonth(1).toLocalDate().atStartOfDay();
        
        long todayCount = sysOperateLogService.count(
            new LambdaQueryWrapper<SysOperateLog>().ge(SysOperateLog::getCreateTime, todayStart)
        );
        long weekCount = sysOperateLogService.count(
            new LambdaQueryWrapper<SysOperateLog>().ge(SysOperateLog::getCreateTime, weekStart)
        );
        long monthCount = sysOperateLogService.count(
            new LambdaQueryWrapper<SysOperateLog>().ge(SysOperateLog::getCreateTime, monthStart)
        );
        
        Map<String, Object> timeStatistics = new HashMap<>();
        timeStatistics.put("today", todayCount);
        timeStatistics.put("week", weekCount);
        timeStatistics.put("month", monthCount);
        statistics.put("timeStatistics", timeStatistics);
        
        return BaseResponse.success(statistics);
    }
}

