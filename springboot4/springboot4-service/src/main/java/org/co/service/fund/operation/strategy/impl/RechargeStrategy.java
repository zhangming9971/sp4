package org.co.service.fund.operation.strategy.impl;

import org.co.framework.dto.fund.FundRechargeConfig;
import org.co.service.fund.operation.FundOperationContext;
import org.co.service.fund.operation.enums.FundOperationType;
import org.co.service.fund.operation.strategy.AbstractFundOperationStrategy;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 充值策略
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Component
public class RechargeStrategy extends AbstractFundOperationStrategy {
    
    @Override
    public FundOperationType getOperationType() {
        return FundOperationType.RECHARGE;
    }
    
    @Override
    public String validate(FundOperationContext context) {
        // 先调用父类验证
        String error = super.validate(context);
        if (error != null) {
            return error;
        }
        
        // 从配置服务获取充值配置并检查是否允许充值（如果不存在，会返回默认配置）
        String fundTypeCode = context.getFundTypeConfig().getCode();
        Long userId = context.getUserId();
        FundRechargeConfig config = fundConfigService.getRechargeConfig(fundTypeCode, userId);
        if (config.getEnabled() != null && !config.getEnabled()) {
            return "该资金类型不允许充值";
        }
        
        return null;
    }
    
    @Override
    protected FundOperationContext doExecute(FundOperationContext context) {
        // 计算实际到账金额（扣除手续费）
        BigDecimal actualAmount = context.getAmount().subtract(context.getFee());
        context.setActualAmount(actualAmount);
        
        // 确保实际到账金额不为负数
        if (actualAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("手续费超过充值金额，无法完成充值");
        }
        
        // 执行充值
        userFundAccountService.recharge(
            context.getUserId(),
            context.getFundTypeId(),
            actualAmount,
            context.getBusinessId(),
            context.getDescription() != null ? context.getDescription() : 
                "充值，充值金额：" + context.getAmount() + "，手续费：" + context.getFee() + "，实际到账：" + actualAmount
        );
        
        return context;
    }
}

