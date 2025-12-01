package org.co.controller.admin;

import org.co.common.dto.BaseResponse;
import org.co.framework.pojo.PageParam;
import org.co.framework.pojo.PageResult;
import org.co.service.record.RecordService;
import org.co.service.record.enums.RecordType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 统一记录查询控制器
 * 提供统一的记录查询接口，支持各种类型的记录查询
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/admin/record")
public class RecordController {
    
    @Autowired
    private RecordService recordService;
    
    /**
     * 查询记录
     * 
     * @param recordType 记录类型（如：FUND_FLOW, OPERATE_LOG等）
     * @param pageParam 分页参数（从请求参数中获取）
     * @param conditions 查询条件（从请求体中获取）
     * @return 分页结果
     */
    @PostMapping("/query")
    public BaseResponse<PageResult<?>> query(
            @RequestParam String recordType,
            PageParam pageParam,
            @RequestBody(required = false) Map<String, Object> conditions) {
        try {
            RecordType type = RecordType.valueOf(recordType.toUpperCase());
            if (pageParam == null) {
                pageParam = new PageParam();
                pageParam.setPageNo(1);
                pageParam.setPageSize(10);
            }
            PageResult<?> result = recordService.query(type, pageParam, conditions != null ? conditions : Map.of());
            return BaseResponse.success(result);
        } catch (IllegalArgumentException e) {
            return BaseResponse.error("无效的记录类型: " + recordType);
        } catch (Exception e) {
            return BaseResponse.error("查询失败: " + e.getMessage());
        }
    }
    
    /**
     * 导出记录
     * 
     * @param recordType 记录类型
     * @param conditions 查询条件
     * @return 导出文件
     */
    @PostMapping("/export")
    public BaseResponse<?> export(
            @RequestParam String recordType,
            @RequestBody(required = false) Map<String, Object> conditions) {
        try {
            RecordType type = RecordType.valueOf(recordType.toUpperCase());
            // 导出所有数据，不分页
            PageParam pageParam = new PageParam();
            pageParam.setPageNo(1);
            pageParam.setPageSize(10000);
            PageResult<?> result = recordService.query(type, pageParam, conditions != null ? conditions : Map.of());
            // TODO: 实现Excel导出逻辑
            return BaseResponse.success(result);
        } catch (IllegalArgumentException e) {
            return BaseResponse.error("无效的记录类型: " + recordType);
        } catch (Exception e) {
            return BaseResponse.error("导出失败: " + e.getMessage());
        }
    }
}

