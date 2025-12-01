package org.co.controller.admin;

import org.co.common.dto.BaseResponse;
import org.co.framework.annotation.RequiresPermission;
import org.co.framework.entity.FundWithdrawApply;
import org.co.framework.pojo.PageParam;
import org.co.framework.pojo.PageResult;
import org.co.framework.util.UserContext;
import org.co.service.FundWithdrawApplyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 提现申请控制器
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/admin/fund/withdraw-apply")
public class FundWithdrawApplyController {
    
    @Autowired
    private FundWithdrawApplyService fundWithdrawApplyService;
    
    /**
     * 分页查询提现申请
     */
    @GetMapping
    @RequiresPermission("fund:withdraw:query")
    public BaseResponse<PageResult<FundWithdrawApply>> page(PageParam pageParam,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long fundTypeId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        Map<String, Object> conditions = new java.util.HashMap<>();
        if (userId != null) conditions.put("userId", userId);
        if (fundTypeId != null) conditions.put("fundTypeId", fundTypeId);
        if (status != null) conditions.put("status", status);
        if (startTime != null && !startTime.isEmpty()) {
            conditions.put("startTime", java.time.LocalDateTime.parse(startTime));
        }
        if (endTime != null && !endTime.isEmpty()) {
            conditions.put("endTime", java.time.LocalDateTime.parse(endTime));
        }
        
        return BaseResponse.success(fundWithdrawApplyService.pageWithdrawApply(pageParam, conditions));
    }
    
    /**
     * 根据ID获取提现申请
     */
    @GetMapping("/{id}")
    @RequiresPermission("fund:withdraw:query")
    public BaseResponse<FundWithdrawApply> getById(@PathVariable Long id) {
        return BaseResponse.success(fundWithdrawApplyService.getById(id));
    }
    
    /**
     * 审核提现申请
     */
    @PutMapping("/{id}/audit")
    @RequiresPermission("fund:withdraw:audit")
    public BaseResponse<Void> audit(@PathVariable Long id, @RequestBody Map<String, Object> request) {
        Boolean approved = Boolean.valueOf(request.get("approved").toString());
        String auditRemark = (String) request.get("auditRemark");
        Long auditorId = UserContext.getUserId();
        
        fundWithdrawApplyService.auditWithdraw(id, auditorId, approved, auditRemark);
        return BaseResponse.success(null);
    }
    
    /**
     * 完成提现
     */
    @PutMapping("/{id}/complete")
    @RequiresPermission("fund:withdraw:complete")
    public BaseResponse<Void> complete(@PathVariable Long id) {
        fundWithdrawApplyService.completeWithdraw(id);
        return BaseResponse.success(null);
    }
    
    /**
     * 获取提现统计信息
     */
    @GetMapping("/statistics")
    @RequiresPermission("fund:withdraw:query")
    public BaseResponse<Map<String, Object>> getStatistics(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long fundTypeId,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        Map<String, Object> conditions = new java.util.HashMap<>();
        if (userId != null) conditions.put("userId", userId);
        if (fundTypeId != null) conditions.put("fundTypeId", fundTypeId);
        if (startTime != null && !startTime.isEmpty()) {
            conditions.put("startTime", java.time.LocalDateTime.parse(startTime));
        }
        if (endTime != null && !endTime.isEmpty()) {
            conditions.put("endTime", java.time.LocalDateTime.parse(endTime));
        }
        
        return BaseResponse.success(fundWithdrawApplyService.getWithdrawStatistics(conditions));
    }
}

