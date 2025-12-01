package org.co.service;

import org.co.framework.dto.FundOperationRequest;
import org.co.framework.dto.FundOperationResult;

import java.util.List;

/**
 * 资金操作服务接口（门面服务）
 * 统一对外提供资金操作服务
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface FundOperationService {
    
    /**
     * 执行单个资金操作
     * 
     * @param request 操作请求
     * @return 操作结果
     */
    FundOperationResult executeOperation(FundOperationRequest request);
    
    /**
     * 批量执行资金操作（在同一事务中）
     * 
     * @param requests 操作请求列表
     * @return 操作结果列表
     */
    List<FundOperationResult> batchExecuteOperations(List<FundOperationRequest> requests);
}

