package org.co.service.impl;

import org.co.framework.dto.FundOperationRequest;
import org.co.framework.dto.FundOperationResult;
import org.co.framework.dto.fund.FundRechargeConfig;
import org.co.framework.dto.fund.FundWithdrawConfig;
import org.co.framework.entity.FundTypeConfig;
import org.co.service.FundOperationService;
import org.co.service.FundTypeConfigService;
import org.co.service.fund.config.FundConfigService;
import org.co.service.fund.internal.InternalFundAccountService;
import org.co.service.fund.operation.FundOperationContext;
import org.co.service.fund.operation.enums.FundOperationType;
import org.co.service.fund.operation.factory.FundOperationStrategyFactory;
import org.co.service.fund.operation.strategy.FundOperationStrategy;
import org.co.service.fund.util.FundLimitChecker;
import org.co.service.fund.util.FundMethodValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 资金操作服务实现类（门面服务）
 * 统一对外提供资金操作服务，使用策略模式处理不同操作类型
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class FundOperationServiceImpl implements FundOperationService {
    
    private static final Logger log = LoggerFactory.getLogger(FundOperationServiceImpl.class);
    
    @Autowired
    private FundOperationStrategyFactory strategyFactory;
    
    @Autowired
    private FundTypeConfigService fundTypeConfigService;
    
    @Autowired
    private FundConfigService fundConfigService;
    
    @Autowired
    private InternalFundAccountService internalFundAccountService;
    
    @Autowired
    private FundLimitChecker fundLimitChecker;
    
    @Autowired
    private FundMethodValidator fundMethodValidator;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public FundOperationResult executeOperation(FundOperationRequest request) {
        try {
            // 解析操作类型
            FundOperationType operationType = FundOperationType.fromCode(request.getOperationType());
            
            // 获取策略
            FundOperationStrategy strategy = strategyFactory.getStrategy(operationType);
            
            // 构建操作上下文
            FundOperationContext context = buildContext(request, operationType);
            
            // 执行操作
            FundOperationContext resultContext = strategy.execute(context);
            
            // 构建结果
            return buildResult(resultContext);
            
        } catch (Exception e) {
            log.error("执行资金操作失败", e);
            FundOperationResult result = new FundOperationResult();
            result.setSuccess(false);
            result.setMessage(e.getMessage());
            return result;
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<FundOperationResult> batchExecuteOperations(List<FundOperationRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            throw new IllegalArgumentException("批量操作请求列表不能为空");
        }
        
        if (requests.size() > 100) {
            throw new IllegalArgumentException("批量操作数量不能超过100");
        }
        
        List<FundOperationResult> results = new ArrayList<>();
        
        for (int i = 0; i < requests.size(); i++) {
            FundOperationRequest request = requests.get(i);
            try {
                log.debug("执行批量操作第{}个: 类型={}, 用户={}, 金额={}", 
                    i + 1, request.getOperationType(), request.getUserId(), request.getAmount());
                
                FundOperationResult result = executeOperation(request);
                results.add(result);
                
                // 如果某个操作失败，抛出异常中断批量操作（事务回滚）
                if (!result.getSuccess()) {
                    log.warn("批量操作第{}个失败: {}", i + 1, result.getMessage());
                    throw new RuntimeException("批量操作第" + (i + 1) + "个失败: " + result.getMessage());
                }
            } catch (IllegalArgumentException e) {
                log.warn("批量操作第{}个参数验证失败: {}", i + 1, e.getMessage());
                FundOperationResult result = new FundOperationResult();
                result.setSuccess(false);
                result.setMessage("第" + (i + 1) + "个操作失败: " + e.getMessage());
                results.add(result);
                throw new RuntimeException("批量操作失败: " + e.getMessage(), e);
            } catch (Exception e) {
                log.error("批量操作第{}个执行失败", i + 1, e);
                FundOperationResult result = new FundOperationResult();
                result.setSuccess(false);
                result.setMessage("第" + (i + 1) + "个操作失败: " + (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()));
                results.add(result);
                throw new RuntimeException("批量操作失败: " + e.getMessage(), e);
            }
        }
        
        log.info("批量操作成功完成，共{}个操作", results.size());
        return results;
    }
    
    /**
     * 构建操作上下文
     */
    private FundOperationContext buildContext(FundOperationRequest request, FundOperationType operationType) {
        // 加载资金类型配置
        FundTypeConfig fundTypeConfig = fundTypeConfigService.getById(request.getFundTypeId());
        if (fundTypeConfig == null) {
            throw new IllegalArgumentException("资金类型配置不存在");
        }
        
        FundOperationContext.FundOperationContextBuilder builder = FundOperationContext.builder()
            .operationType(operationType)
            .userId(request.getUserId())
            .fundTypeId(request.getFundTypeId())
            .fundTypeConfig(fundTypeConfig)
            .amount(request.getAmount())
            .toFundTypeId(request.getToFundTypeId())
            .toUserId(request.getToUserId())
            .businessType(request.getBusinessType())
            .businessId(request.getBusinessId())
            .applyId(request.getApplyId())
            .description(request.getDescription())
            .paymentMethod(request.getPaymentMethod())
            .withdrawMethod(request.getWithdrawMethod())
            .operatorId(request.getOperatorId())
            .traceId(request.getTraceId() != null ? request.getTraceId() : UUID.randomUUID().toString());
        
        // 如果是划转，加载目标资金类型配置
        if (request.getToFundTypeId() != null) {
            FundTypeConfig toFundTypeConfig = fundTypeConfigService.getById(request.getToFundTypeId());
            builder.toFundTypeConfig(toFundTypeConfig);
        }
        
        FundOperationContext context = builder.build();
        
        // 执行限额检查和方式验证（根据操作类型）
        performBusinessValidation(context, operationType);
        
        return context;
    }
    
    /**
     * 执行业务验证（限额检查、方式验证等）
     */
    private void performBusinessValidation(FundOperationContext context, FundOperationType operationType) {
        switch (operationType) {
            case RECHARGE:
                // 检查充值限额
                String limitError = fundLimitChecker.checkRechargeLimit(
                    context.getFundTypeConfig(), 
                    context.getUserId(), 
                    context.getAmount()
                );
                if (limitError != null) {
                    throw new IllegalArgumentException(limitError);
                }
                
                // 验证支付方式
                if (context.getPaymentMethod() != null && !context.getPaymentMethod().isEmpty()) {
                    FundRechargeConfig config = fundConfigService.getRechargeConfig(
                        context.getFundTypeConfig().getCode(), 
                        context.getUserId()
                    );
                    if (config != null && !fundMethodValidator.isPaymentMethodSupported(config, context.getPaymentMethod())) {
                        List<String> supportedMethods = fundMethodValidator.getSupportedRechargeMethods(config);
                        String errorMsg = "不支持的支付方式：" + context.getPaymentMethod();
                        if (supportedMethods != null && !supportedMethods.isEmpty()) {
                            errorMsg += "，支持的支付方式：" + String.join("、", supportedMethods);
                        }
                        throw new IllegalArgumentException(errorMsg);
                    }
                }
                break;
                
            case WITHDRAW:
                // 检查提现限额
                limitError = fundLimitChecker.checkWithdrawLimit(
                    context.getFundTypeConfig(), 
                    context.getUserId(), 
                    context.getAmount()
                );
                if (limitError != null) {
                    throw new IllegalArgumentException(limitError);
                }
                
                // 验证提现方式
                if (context.getWithdrawMethod() != null && !context.getWithdrawMethod().isEmpty()) {
                    FundWithdrawConfig config = fundConfigService.getWithdrawConfig(
                        context.getFundTypeConfig().getCode(), 
                        context.getUserId()
                    );
                    if (config != null && !fundMethodValidator.isWithdrawMethodSupported(config, context.getWithdrawMethod())) {
                        List<String> supportedMethods = fundMethodValidator.getSupportedWithdrawMethods(config);
                        String errorMsg = "不支持的提现方式：" + context.getWithdrawMethod();
                        if (supportedMethods != null && !supportedMethods.isEmpty()) {
                            errorMsg += "，支持的提现方式：" + String.join("、", supportedMethods);
                        }
                        throw new IllegalArgumentException(errorMsg);
                    }
                }
                break;
                
            case TRANSFER:
                // 检查划转限额
                limitError = fundLimitChecker.checkTransferLimit(
                    context.getFundTypeConfig(), 
                    context.getUserId(), 
                    context.getAmount()
                );
                if (limitError != null) {
                    throw new IllegalArgumentException(limitError);
                }
                break;
                
            default:
                // 其他操作类型不需要额外的业务验证
                break;
        }
    }
    
    /**
     * 构建操作结果
     */
    private FundOperationResult buildResult(FundOperationContext context) {
        FundOperationResult result = new FundOperationResult();
        result.setSuccess(true);
        result.setOperationType(context.getOperationType().getCode());
        result.setAmount(context.getAmount());
        result.setFee(context.getFee());
        result.setActualAmount(context.getActualAmount());
        result.setAvailableBalanceBefore(context.getAvailableBalanceBefore());
        result.setAvailableBalanceAfter(context.getAvailableBalanceAfter());
        result.setFrozenBalanceBefore(context.getFrozenBalanceBefore());
        result.setFrozenBalanceAfter(context.getFrozenBalanceAfter());
        result.setMessage("操作成功");
        return result;
    }
}

