package org.co.controller.admin;

import org.co.common.dto.BaseResponse;
import org.co.framework.annotation.RequiresPermission;
import org.co.framework.dto.FundOperationRequest;
import org.co.framework.dto.FundOperationResult;
import org.co.service.FundOperationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 资金操作控制器
 * 提供统一的资金操作API（仅对外）
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/admin/fund/operation")
public class FundOperationController {
    
    @Autowired
    private FundOperationService fundOperationService;
    
    /**
     * 执行单个资金操作
     */
    @PostMapping("/execute")
    @RequiresPermission("fund:operation:execute")
    public BaseResponse<FundOperationResult> executeOperation(@RequestBody FundOperationRequest request) {
        FundOperationResult result = fundOperationService.executeOperation(request);
        if (result.getSuccess()) {
            return BaseResponse.success(result);
        } else {
            return BaseResponse.fail(result.getMessage());
        }
    }
    
    /**
     * 批量执行资金操作（同一事务）
     */
    @PostMapping("/batch")
    @RequiresPermission("fund:operation:batch")
    public BaseResponse<List<FundOperationResult>> batchExecuteOperations(@RequestBody List<FundOperationRequest> requests) {
        List<FundOperationResult> results = fundOperationService.batchExecuteOperations(requests);
        return BaseResponse.success(results);
    }
}

