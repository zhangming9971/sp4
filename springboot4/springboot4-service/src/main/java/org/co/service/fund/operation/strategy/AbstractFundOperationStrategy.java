package org.co.service.fund.operation.strategy;

import org.co.framework.dto.fund.FundRechargeConfig;
import org.co.framework.dto.fund.FundTransferConfig;
import org.co.framework.dto.fund.FundWithdrawConfig;
import org.co.framework.entity.FundTypeConfig;
import org.co.framework.entity.UserFundAccount;
import org.co.service.FundTypeConfigService;
import org.co.service.fund.config.FundConfigService;
import org.co.service.fund.internal.InternalFundAccountService;
import org.co.service.fund.operation.FundOperationContext;
import org.co.service.fund.operation.enums.FundOperationType;
import org.co.service.fund.operation.record.FundRecordBuilder;
import org.co.service.fund.util.FundFeeCalculator;
import org.co.service.record.RecordService;
import org.co.service.record.enums.RecordType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;

/**
 * 抽象资金操作策略基类
 * 提供通用实现，减少重复代码
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public abstract class AbstractFundOperationStrategy implements FundOperationStrategy {
    
    protected static final Logger log = LoggerFactory.getLogger(AbstractFundOperationStrategy.class);
    
    @Autowired
    protected FundTypeConfigService fundTypeConfigService;
    
    @Autowired
    protected FundConfigService fundConfigService;
    
    @Autowired
    protected InternalFundAccountService userFundAccountService;
    
    @Autowired(required = false)
    protected RecordService recordService;
    
    @Override
    public String validate(FundOperationContext context) {
        if (context == null) {
            return "操作上下文不能为空";
        }
        
        if (context.getUserId() == null) {
            return "用户ID不能为空";
        }
        
        if (context.getFundTypeId() == null) {
            return "资金类型ID不能为空";
        }
        
        if (context.getAmount() == null || context.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            return "操作金额必须大于0";
        }
        
        // 加载资金类型配置
        if (context.getFundTypeConfig() == null) {
            FundTypeConfig config = fundTypeConfigService.getById(context.getFundTypeId());
            if (config == null) {
                return "资金类型配置不存在";
            }
            context.setFundTypeConfig(config);
        }
        
        return null;
    }
    
    @Override
    public BigDecimal calculateFee(FundOperationContext context) {
        if (context.getFundTypeConfig() == null) {
            return BigDecimal.ZERO;
        }
        
        // 从配置服务获取配置
        String fundTypeCode = context.getFundTypeConfig().getCode();
        Long userId = context.getUserId();
        
        FundOperationType type = getOperationType();
        switch (type) {
            case RECHARGE:
                FundRechargeConfig rechargeConfig = fundConfigService.getRechargeConfig(fundTypeCode, userId);
                return rechargeConfig != null ? FundFeeCalculator.calculateRechargeFee(rechargeConfig, context.getAmount()) : BigDecimal.ZERO;
            case WITHDRAW:
                FundWithdrawConfig withdrawConfig = fundConfigService.getWithdrawConfig(fundTypeCode, userId);
                return withdrawConfig != null ? FundFeeCalculator.calculateWithdrawFee(withdrawConfig, context.getAmount()) : BigDecimal.ZERO;
            case TRANSFER:
                FundTransferConfig transferConfig = fundConfigService.getTransferConfig(fundTypeCode, userId);
                return transferConfig != null ? FundFeeCalculator.calculateTransferFee(transferConfig, context.getAmount()) : BigDecimal.ZERO;
            default:
                return BigDecimal.ZERO;
        }
    }
    
    @Override
    public FundOperationContext execute(FundOperationContext context) {
        // 验证
        String validationError = validate(context);
        if (validationError != null) {
            throw new IllegalArgumentException(validationError);
        }
        
        // 计算手续费
        BigDecimal fee = calculateFee(context);
        context.setFee(fee);
        
        // 获取操作前账户信息
        UserFundAccount accountBefore = userFundAccountService.getOrCreateAccount(
            context.getUserId(), 
            context.getFundTypeId()
        );
        context.setAccountBefore(accountBefore);
        context.setAvailableBalanceBefore(accountBefore.getAvailableAmount());
        context.setFrozenBalanceBefore(accountBefore.getFrozenAmount() != null ? accountBefore.getFrozenAmount() : BigDecimal.ZERO);
        
        // 执行具体操作（由子类实现）
        FundOperationContext resultContext = doExecute(context);
        
        // 获取操作后账户信息
        UserFundAccount accountAfter = userFundAccountService.getOrCreateAccount(
            context.getUserId(), 
            context.getFundTypeId()
        );
        resultContext.setAccountAfter(accountAfter);
        resultContext.setAvailableBalanceAfter(accountAfter.getAvailableAmount());
        resultContext.setFrozenBalanceAfter(accountAfter.getFrozenAmount() != null ? accountAfter.getFrozenAmount() : BigDecimal.ZERO);
        
        // 记录资金流水
        recordFundFlow(resultContext);
        
        return resultContext;
    }
    
    /**
     * 执行具体操作（由子类实现）
     * 
     * @param context 操作上下文
     * @return 操作后的上下文
     */
    protected abstract FundOperationContext doExecute(FundOperationContext context);
    
    /**
     * 记录资金流水
     * 
     * @param context 操作上下文
     */
    protected void recordFundFlow(FundOperationContext context) {
        if (recordService == null) {
            return;
        }
        
        try {
            FundRecordBuilder builder = new FundRecordBuilder();
            builder.setOperationType(context.getOperationType().getCode())
                   .setUserId(context.getUserId())
                   .setFundTypeId(context.getFundTypeId())
                   .setAmount(context.getAmount())
                   .setFee(context.getFee())
                   .setActualAmount(context.getActualAmount())
                   .setAvailableBalanceBefore(context.getAvailableBalanceBefore())
                   .setAvailableBalanceAfter(context.getAvailableBalanceAfter())
                   .setFrozenBalanceBefore(context.getFrozenBalanceBefore())
                   .setFrozenBalanceAfter(context.getFrozenBalanceAfter())
                   .setBusinessType(context.getBusinessType())
                   .setBusinessId(context.getBusinessId())
                   .setApplyId(context.getApplyId())
                   .setDescription(context.getDescription())
                   .setPaymentMethod(context.getPaymentMethod())
                   .setWithdrawMethod(context.getWithdrawMethod())
                   .setExchangeRate(context.getExchangeRate())
                   .setOperatorId(context.getOperatorId())
                   .setTraceId(context.getTraceId());
            
            recordService.record(RecordType.FUND_FLOW, builder.build());
        } catch (Exception e) {
            log.error("记录资金流水失败", e);
            // 记录失败不影响主流程
        }
    }
}

