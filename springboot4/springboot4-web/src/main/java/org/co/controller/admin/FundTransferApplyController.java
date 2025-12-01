package org.co.controller.admin;

import org.co.common.dto.BaseResponse;
import org.co.framework.annotation.RequiresPermission;
import org.co.framework.entity.FundTransferApply;
import org.co.framework.pojo.PageParam;
import org.co.framework.pojo.PageResult;
import org.co.framework.util.UserContext;
import org.co.service.FundTransferApplyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 资金划转申请控制器
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/admin/fund/transfer-apply")
public class FundTransferApplyController {
    
    @Autowired
    private FundTransferApplyService fundTransferApplyService;
    
    /**
     * 分页查询划转申请
     */
    @GetMapping
    @RequiresPermission("fund:transfer:query")
    public BaseResponse<PageResult<FundTransferApply>> page(PageParam pageParam,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer status) {
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<FundTransferApply> wrapper = 
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        wrapper.eq(userId != null, FundTransferApply::getUserId, userId)
               .eq(status != null, FundTransferApply::getStatus, status)
               .orderByDesc(FundTransferApply::getApplyTime);
        
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<FundTransferApply> page = 
            new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(
                pageParam.getPageNo() != null ? pageParam.getPageNo() : PageParam.DEFAULT_PAGE_NO,
                pageParam.getPageSize() != null ? pageParam.getPageSize() : PageParam.DEFAULT_PAGE_SIZE
            );
        fundTransferApplyService.getBaseMapper().selectPage(page, wrapper);
        return BaseResponse.success(new PageResult<>(page.getRecords(), page.getTotal()));
    }
    
    /**
     * 根据ID获取划转申请
     */
    @GetMapping("/{id}")
    @RequiresPermission("fund:transfer:query")
    public BaseResponse<FundTransferApply> getById(@PathVariable Long id) {
        return BaseResponse.success(fundTransferApplyService.getById(id));
    }
    
    /**
     * 审核划转申请
     */
    @PutMapping("/{id}/audit")
    @RequiresPermission("fund:transfer:audit")
    public BaseResponse<Void> audit(@PathVariable Long id, @RequestBody Map<String, Object> request) {
        Boolean approved = Boolean.valueOf(request.get("approved").toString());
        String auditRemark = (String) request.get("auditRemark");
        Long auditorId = UserContext.getUserId();
        
        fundTransferApplyService.auditTransfer(id, auditorId, approved, auditRemark);
        return BaseResponse.success(null);
    }
}

