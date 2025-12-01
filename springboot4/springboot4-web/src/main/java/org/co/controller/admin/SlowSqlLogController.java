package org.co.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.co.common.dto.BaseResponse;
import org.co.framework.annotation.RequiresPermission;
import org.co.framework.entity.SlowSqlLog;
import org.co.framework.pojo.PageParam;
import org.co.framework.pojo.PageResult;
import org.co.service.mapper.SlowSqlLogMapper;
import org.co.service.record.RecordService;
import org.co.service.record.enums.RecordType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 慢SQL日志控制器（后台管理）
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/admin/system/slow-sql-logs")
public class SlowSqlLogController {
    
    @Autowired
    private SlowSqlLogMapper slowSqlLogMapper;
    
    @Autowired
    private RecordService recordService;
    
    /**
     * 获取慢SQL日志列表（分页）
     */
    @GetMapping
    @RequiresPermission("system:log:query")
    public BaseResponse<PageResult<SlowSqlLog>> getSlowSqlLogList(
            PageParam pageParam,
            @RequestParam(required = false) Long minExecutionTime,
            @RequestParam(required = false) String mapperMethod) {
        LambdaQueryWrapper<SlowSqlLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.ge(minExecutionTime != null, SlowSqlLog::getExecutionTime, minExecutionTime)
               .like(mapperMethod != null && !mapperMethod.isEmpty(), SlowSqlLog::getMapperMethod, mapperMethod)
               .orderByDesc(SlowSqlLog::getCreateTime);
        
        PageResult<SlowSqlLog> pageResult = slowSqlLogMapper.selectPage(pageParam, wrapper);
        return BaseResponse.success(pageResult);
    }
    
    /**
     * 根据ID获取慢SQL日志详情
     */
    @GetMapping("/{id}")
    @RequiresPermission("system:log:query")
    public BaseResponse<SlowSqlLog> getSlowSqlLogById(@PathVariable Long id) {
        SlowSqlLog log = slowSqlLogMapper.selectById(id);
        return BaseResponse.success(log);
    }
    
    /**
     * 删除慢SQL日志
     */
    @DeleteMapping("/{id}")
    @RequiresPermission("system:log:delete")
    public BaseResponse<Void> deleteSlowSqlLog(@PathVariable Long id) {
        slowSqlLogMapper.deleteById(id);
        return BaseResponse.success(null);
    }
    
    /**
     * 批量删除慢SQL日志
     */
    @DeleteMapping("/batch")
    @RequiresPermission("system:log:delete")
    public BaseResponse<Void> batchDeleteSlowSqlLogs(@RequestBody java.util.List<Long> ids) {
        slowSqlLogMapper.deleteBatchIds(ids);
        return BaseResponse.success(null);
    }
    
    /**
     * 清理指定天数之前的慢SQL日志
     */
    @DeleteMapping("/clean")
    @RequiresPermission("system:log:delete")
    public BaseResponse<java.util.Map<String, Object>> cleanSlowSqlLogs(@RequestParam Integer days) {
        java.time.LocalDateTime beforeTime = java.time.LocalDateTime.now().minusDays(days);
        int deletedCount = recordService.clean(RecordType.SLOW_SQL_LOG, beforeTime);
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("deletedCount", deletedCount);
        result.put("days", days);
        return BaseResponse.success(result);
    }
}

