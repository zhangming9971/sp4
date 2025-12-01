package org.co.service.fund.operation.strategy.impl;

import org.co.service.fund.operation.FundOperationContext;
import org.co.service.fund.operation.enums.FundOperationType;
import org.co.service.fund.operation.strategy.AbstractFundOperationStrategy;
import org.springframework.stereotype.Component;

/**
 * 赠送策略
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Component
public class GiftStrategy extends AbstractFundOperationStrategy {
    
    @Override
    public FundOperationType getOperationType() {
        return FundOperationType.GIFT;
    }
    
    @Override
    public String validate(FundOperationContext context) {
        // 先调用父类验证
        String error = super.validate(context);
        if (error != null) {
            return error;
        }
        
        // 检查目标用户
        if (context.getToUserId() == null) {
            return "目标用户ID不能为空";
        }
        
        if (context.getToUserId().equals(context.getUserId())) {
            return "不能给自己赠送资金";
        }
        
        return null;
    }
    
    @Override
    public java.math.BigDecimal calculateFee(FundOperationContext context) {
        // 赠送操作无手续费
        return java.math.BigDecimal.ZERO;
    }
    
    @Override
    protected FundOperationContext doExecute(FundOperationContext context) {
        context.setActualAmount(context.getAmount());
        
        // 执行赠送
        userFundAccountService.gift(
            context.getUserId(), // 赠送人（管理员ID，可为null）
            context.getToUserId(), // 接收人
            context.getFundTypeId(),
            context.getAmount(),
            context.getDescription() != null ? context.getDescription() : "赠送资金"
        );
        
        return context;
    }
}

