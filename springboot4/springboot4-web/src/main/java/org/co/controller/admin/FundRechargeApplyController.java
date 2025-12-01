package org.co.controller.admin;

import org.co.common.dto.BaseResponse;
import org.co.framework.annotation.RequiresPermission;
import org.co.framework.entity.FundRechargeApply;
import org.co.framework.pojo.PageParam;
import org.co.framework.pojo.PageResult;
import org.co.framework.util.UserContext;
import org.co.service.FundRechargeApplyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 充值申请控制器
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/admin/fund/recharge-apply")
public class FundRechargeApplyController {
    
    @Autowired
    private FundRechargeApplyService fundRechargeApplyService;
    
    /**
     * 分页查询充值申请
     */
    @GetMapping
    @RequiresPermission("fund:recharge:query")
    public BaseResponse<PageResult<FundRechargeApply>> page(PageParam pageParam,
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
        
        return BaseResponse.success(fundRechargeApplyService.pageRechargeApply(pageParam, conditions));
    }
    
    /**
     * 根据ID获取充值申请
     */
    @GetMapping("/{id}")
    @RequiresPermission("fund:recharge:query")
    public BaseResponse<FundRechargeApply> getById(@PathVariable Long id) {
        return BaseResponse.success(fundRechargeApplyService.getById(id));
    }
    
    /**
     * 审核充值申请
     */
    @PutMapping("/{id}/audit")
    @RequiresPermission("fund:recharge:audit")
    public BaseResponse<Void> audit(@PathVariable Long id, @RequestBody Map<String, Object> request) {
        Boolean approved = Boolean.valueOf(request.get("approved").toString());
        String auditRemark = (String) request.get("auditRemark");
        Long auditorId = UserContext.getUserId();
        
        fundRechargeApplyService.auditRecharge(id, auditorId, approved, auditRemark);
        return BaseResponse.success(null);
    }
    
    /**
     * 获取充值统计信息
     */
    @GetMapping("/statistics")
    @RequiresPermission("fund:recharge:query")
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
        
        return BaseResponse.success(fundRechargeApplyService.getRechargeStatistics(conditions));
    }
}

