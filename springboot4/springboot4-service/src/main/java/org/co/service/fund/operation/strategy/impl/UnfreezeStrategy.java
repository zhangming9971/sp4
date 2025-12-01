package org.co.service.fund.operation.strategy.impl;

import org.co.service.fund.operation.FundOperationContext;
import org.co.service.fund.operation.enums.FundOperationType;
import org.co.service.fund.operation.strategy.AbstractFundOperationStrategy;
import org.springframework.stereotype.Component;

/**
 * 解冻策略
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Component
public class UnfreezeStrategy extends AbstractFundOperationStrategy {
    
    @Override
    public FundOperationType getOperationType() {
        return FundOperationType.UNFREEZE;
    }
    
    @Override
    public String validate(FundOperationContext context) {
        // 先调用父类验证
        String error = super.validate(context);
        if (error != null) {
            return error;
        }
        
        // 检查冻结资金是否充足
        if (context.getAccountBefore() == null) {
            context.setAccountBefore(userFundAccountService.getOrCreateAccount(
                context.getUserId(), 
                context.getFundTypeId()
            ));
        }
        
        java.math.BigDecimal frozenAmount = context.getAccountBefore().getFrozenAmount();
        if (frozenAmount == null || frozenAmount.compareTo(context.getAmount()) < 0) {
            return "冻结资金不足，需要" + context.getAmount() + "，当前冻结：" + 
                   (frozenAmount != null ? frozenAmount : java.math.BigDecimal.ZERO);
        }
        
        return null;
    }
    
    @Override
    public java.math.BigDecimal calculateFee(FundOperationContext context) {
        // 解冻操作无手续费
        return java.math.BigDecimal.ZERO;
    }
    
    @Override
    protected FundOperationContext doExecute(FundOperationContext context) {
        context.setActualAmount(context.getAmount());
        
        // 执行解冻
        userFundAccountService.unfreeze(
            context.getUserId(),
            context.getFundTypeId(),
            context.getAmount(),
            context.getBusinessId(),
            context.getDescription() != null ? context.getDescription() : "解冻资金"
        );
        
        return context;
    }
}

