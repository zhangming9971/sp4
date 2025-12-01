package org.co.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.co.common.dto.BaseResponse;
import org.co.framework.annotation.RequiresPermission;
import org.co.framework.entity.SysAccessLog;
import org.co.framework.pojo.PageParam;
import org.co.framework.pojo.PageResult;
import org.co.service.SysAccessLogService;
import org.co.service.mapper.SysAccessLogMapper;
import org.co.service.record.RecordService;
import org.co.service.record.enums.RecordType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统访问日志控制（后台管理）
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/admin/system/access-logs")
public class SysAccessLogController {
    
    @Autowired
    private SysAccessLogService sysAccessLogService;
    
    @Autowired
    private SysAccessLogMapper sysAccessLogMapper;
    
    @Autowired
    private RecordService recordService;
    
    /**
     * 获取访问日志列表（分页）
     */
    @GetMapping
    @RequiresPermission("system:log:query")
    public BaseResponse<PageResult<SysAccessLog>> getAccessLogList(
            PageParam pageParam,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String method,
            @RequestParam(required = false) String url,
            @RequestParam(required = false) Integer statusCode) {
        LambdaQueryWrapper<SysAccessLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(userId != null, SysAccessLog::getUserId, userId)
               .like(username != null && !username.isEmpty(), SysAccessLog::getUsername, username)
               .eq(method != null && !method.isEmpty(), SysAccessLog::getMethod, method)
               .like(url != null && !url.isEmpty(), SysAccessLog::getUrl, url)
               .eq(statusCode != null, SysAccessLog::getStatusCode, statusCode)
               .orderByDesc(SysAccessLog::getCreateTime);
        
        PageResult<SysAccessLog> pageResult = sysAccessLogMapper.selectPage(pageParam, wrapper);
        return BaseResponse.success(pageResult);
    }
    
    /**
     * 根据ID获取访问日志
     */
    @GetMapping("/{id}")
    @RequiresPermission("system:log:query")
    public BaseResponse<SysAccessLog> getAccessLogById(@PathVariable Long id) {
        SysAccessLog log = sysAccessLogService.getById(id);
        return BaseResponse.success(log);
    }
    
    /**
     * 删除访问日志
     */
    @DeleteMapping("/{id}")
    @RequiresPermission("system:log:delete")
    public BaseResponse<Void> deleteAccessLog(@PathVariable Long id) {
        sysAccessLogService.removeById(id);
        return BaseResponse.success(null);
    }
    
    /**
     * 批量删除访问日志
     */
    @DeleteMapping("/batch")
    @RequiresPermission("system:log:delete")
    public BaseResponse<Void> batchDeleteAccessLog(@RequestBody List<Long> ids) {
        sysAccessLogService.removeByIds(ids);
        return BaseResponse.success(null);
    }
    
    /**
     * 清理指定天数之前的日志
     */
    @DeleteMapping("/clean")
    @RequiresPermission("system:log:delete")
    public BaseResponse<Map<String, Object>> cleanLogs(@RequestParam Integer days) {
        java.time.LocalDateTime beforeTime = java.time.LocalDateTime.now().minusDays(days);
        int deletedCount = recordService.clean(RecordType.ACCESS_LOG, beforeTime);
        Map<String, Object> result = new HashMap<>();
        result.put("deletedCount", deletedCount);
        result.put("beforeTime", beforeTime);
        return BaseResponse.success(result);
    }
    
    /**
     * 获取访问日志统计信息
     */
    @GetMapping("/statistics")
    @RequiresPermission("system:log:query")
    public BaseResponse<Map<String, Object>> getStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        // 总访问数
        long totalCount = sysAccessLogService.count();
        statistics.put("totalCount", totalCount);
        
        // 成功数量（2xx状态码）
        long successCount = sysAccessLogService.count(
            new LambdaQueryWrapper<SysAccessLog>()
                .ge(SysAccessLog::getStatusCode, 200)
                .lt(SysAccessLog::getStatusCode, 300)
        );
        statistics.put("successCount", successCount);
        
        // 失败数量（4xx和5xx状态码）
        long failureCount = sysAccessLogService.count(
            new LambdaQueryWrapper<SysAccessLog>()
                .ge(SysAccessLog::getStatusCode, 400)
        );
        statistics.put("failureCount", failureCount);
        
        // 按请求方法统计
        List<SysAccessLog> methodLogs = sysAccessLogService.list(
            new LambdaQueryWrapper<SysAccessLog>()
                .select(SysAccessLog::getMethod)
                .isNotNull(SysAccessLog::getMethod)
        );
        Map<String, Long> methodCountMap = new HashMap<>();
        for (SysAccessLog log : methodLogs) {
            String method = log.getMethod();
            if (method != null && !method.isEmpty()) {
                methodCountMap.put(method, methodCountMap.getOrDefault(method, 0L) + 1);
            }
        }
        List<Map<String, Object>> methodStatistics = new java.util.ArrayList<>();
        for (Map.Entry<String, Long> entry : methodCountMap.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("method", entry.getKey());
            item.put("count", entry.getValue());
            methodStatistics.add(item);
        }
        statistics.put("methodStatistics", methodStatistics);
        
        // 按状态码统计
        List<SysAccessLog> statusLogs = sysAccessLogService.list(
            new LambdaQueryWrapper<SysAccessLog>()
                .select(SysAccessLog::getStatusCode)
                .isNotNull(SysAccessLog::getStatusCode)
        );
        Map<String, Long> statusCountMap = new HashMap<>();
        for (SysAccessLog log : statusLogs) {
            Integer statusCode = log.getStatusCode();
            if (statusCode != null) {
                String statusCategory;
                if (statusCode >= 200 && statusCode < 300) {
                    statusCategory = "2xx";
                } else if (statusCode >= 300 && statusCode < 400) {
                    statusCategory = "3xx";
                } else if (statusCode >= 400 && statusCode < 500) {
                    statusCategory = "4xx";
                } else if (statusCode >= 500) {
                    statusCategory = "5xx";
                } else {
                    statusCategory = "其他";
                }
                statusCountMap.put(statusCategory, statusCountMap.getOrDefault(statusCategory, 0L) + 1);
            }
        }
        List<Map<String, Object>> statusStatistics = new java.util.ArrayList<>();
        for (Map.Entry<String, Long> entry : statusCountMap.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("statusCategory", entry.getKey());
            item.put("count", entry.getValue());
            statusStatistics.add(item);
        }
        statistics.put("statusStatistics", statusStatistics);
        
        // 按时间段统计
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        java.time.LocalDateTime todayStart = now.toLocalDate().atStartOfDay();
        java.time.LocalDateTime weekStart = now.minusDays(now.getDayOfWeek().getValue() - 1).toLocalDate().atStartOfDay();
        java.time.LocalDateTime monthStart = now.withDayOfMonth(1).toLocalDate().atStartOfDay();
        
        long todayCount = sysAccessLogService.count(
            new LambdaQueryWrapper<SysAccessLog>().ge(SysAccessLog::getCreateTime, todayStart)
        );
        long weekCount = sysAccessLogService.count(
            new LambdaQueryWrapper<SysAccessLog>().ge(SysAccessLog::getCreateTime, weekStart)
        );
        long monthCount = sysAccessLogService.count(
            new LambdaQueryWrapper<SysAccessLog>().ge(SysAccessLog::getCreateTime, monthStart)
        );
        
        Map<String, Object> timeStatistics = new HashMap<>();
        timeStatistics.put("today", todayCount);
        timeStatistics.put("week", weekCount);
        timeStatistics.put("month", monthCount);
        statistics.put("timeStatistics", timeStatistics);
        
        // 热门接口（按URL统计，取前10）
        List<SysAccessLog> urlLogs = sysAccessLogService.list(
            new LambdaQueryWrapper<SysAccessLog>()
                .select(SysAccessLog::getUrl)
                .isNotNull(SysAccessLog::getUrl)
        );
        Map<String, Long> urlCountMap = new HashMap<>();
        for (SysAccessLog log : urlLogs) {
            String url = log.getUrl();
            if (url != null && !url.isEmpty()) {
                urlCountMap.put(url, urlCountMap.getOrDefault(url, 0L) + 1);
            }
        }
        List<Map<String, Object>> urlStatistics = urlCountMap.entrySet().stream()
            .sorted((e1, e2) -> Long.compare(e2.getValue(), e1.getValue()))
            .limit(10)
            .map(entry -> {
                Map<String, Object> item = new HashMap<>();
                item.put("url", entry.getKey());
                item.put("count", entry.getValue());
                return item;
            })
            .collect(java.util.stream.Collectors.toList());
        statistics.put("urlStatistics", urlStatistics);
        
        return BaseResponse.success(statistics);
    }
}

