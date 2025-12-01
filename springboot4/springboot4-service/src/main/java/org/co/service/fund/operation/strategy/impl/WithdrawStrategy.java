package org.co.service.fund.operation.strategy.impl;

import org.co.framework.dto.fund.FundWithdrawConfig;
import org.co.service.fund.operation.FundOperationContext;
import org.co.service.fund.operation.enums.FundOperationType;
import org.co.service.fund.operation.strategy.AbstractFundOperationStrategy;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 提现策略
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Component
public class WithdrawStrategy extends AbstractFundOperationStrategy {
    
    @Override
    public FundOperationType getOperationType() {
        return FundOperationType.WITHDRAW;
    }
    
    @Override
    public String validate(FundOperationContext context) {
        // 先调用父类验证
        String error = super.validate(context);
        if (error != null) {
            return error;
        }
        
        // 从配置服务获取提现配置并检查是否允许提现（如果不存在，会返回默认配置）
        String fundTypeCode = context.getFundTypeConfig().getCode();
        Long userId = context.getUserId();
        FundWithdrawConfig config = fundConfigService.getWithdrawConfig(fundTypeCode, userId);
        if (config.getEnabled() != null && !config.getEnabled()) {
            return "该资金类型不允许提现";
        }
        
        // 先计算手续费（如果还没有计算）
        if (context.getFee() == null) {
            BigDecimal fee = calculateFee(context);
            context.setFee(fee);
        }
        
        // 检查可用资金是否充足（需要包含手续费）
        BigDecimal totalAmount = context.getAmount().add(context.getFee());
        if (context.getAccountBefore() == null) {
            context.setAccountBefore(userFundAccountService.getOrCreateAccount(
                context.getUserId(), 
                context.getFundTypeId()
            ));
        }
        
        if (context.getAccountBefore().getAvailableAmount().compareTo(totalAmount) < 0) {
            return "可用资金不足，需要" + totalAmount + "（含手续费" + context.getFee() + "），当前可用：" + 
                   context.getAccountBefore().getAvailableAmount();
        }
        
        return null;
    }
    
    @Override
    protected FundOperationContext doExecute(FundOperationContext context) {
        // 计算总扣除金额（提现金额+手续费）
        BigDecimal totalAmount = context.getAmount().add(context.getFee());
        context.setActualAmount(context.getAmount()); // 实际到账金额是提现金额
        
        // 执行提现（扣除总额，包含手续费）
        userFundAccountService.withdraw(
            context.getUserId(),
            context.getFundTypeId(),
            totalAmount,
            context.getBusinessId(),
            context.getDescription() != null ? context.getDescription() : 
                "提现，提现金额：" + context.getAmount() + "，手续费：" + context.getFee() + "，扣除总额：" + totalAmount
        );
        
        return context;
    }
}

