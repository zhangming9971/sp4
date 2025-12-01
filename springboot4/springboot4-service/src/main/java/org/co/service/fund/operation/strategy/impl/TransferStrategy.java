package org.co.service.fund.operation.strategy.impl;

import org.co.framework.dto.fund.FundTransferConfig;
import org.co.service.FundExchangeRateService;
import org.co.service.fund.operation.FundOperationContext;
import org.co.service.fund.operation.enums.FundOperationType;
import org.co.service.fund.operation.strategy.AbstractFundOperationStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 划转策略
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Component
public class TransferStrategy extends AbstractFundOperationStrategy {
    
    @Autowired
    private FundExchangeRateService fundExchangeRateService;
    
    @Override
    public FundOperationType getOperationType() {
        return FundOperationType.TRANSFER;
    }
    
    @Override
    public String validate(FundOperationContext context) {
        // 先调用父类验证
        String error = super.validate(context);
        if (error != null) {
            return error;
        }
        
        // 检查目标资金类型
        if (context.getToFundTypeId() == null) {
            return "目标资金类型ID不能为空";
        }
        
        // 加载目标资金类型配置
        if (context.getToFundTypeConfig() == null) {
            context.setToFundTypeConfig(fundTypeConfigService.getById(context.getToFundTypeId()));
        }
        
        if (context.getToFundTypeConfig() == null) {
            return "目标资金类型配置不存在";
        }
        
        // 从配置服务获取划转配置并检查是否允许划转（如果不存在，会返回默认配置）
        String fromFundTypeCode = context.getFundTypeConfig().getCode();
        String toFundTypeCode = context.getToFundTypeConfig().getCode();
        Long userId = context.getUserId();
        
        FundTransferConfig fromConfig = fundConfigService.getTransferConfig(fromFundTypeCode, userId);
        if (fromConfig.getEnabled() != null && !fromConfig.getEnabled()) {
            return "源资金类型不允许划转";
        }
        
        FundTransferConfig toConfig = fundConfigService.getTransferConfig(toFundTypeCode, userId);
        if (toConfig.getEnabled() != null && !toConfig.getEnabled()) {
            return "目标资金类型不允许划转";
        }
        
        // 检查可用资金是否充足
        if (context.getAccountBefore() == null) {
            context.setAccountBefore(userFundAccountService.getOrCreateAccount(
                context.getUserId(), 
                context.getFundTypeId()
            ));
        }
        
        // 先计算手续费（如果还没有计算）
        if (context.getFee() == null) {
            BigDecimal fee = calculateFee(context);
            context.setFee(fee);
        }
        
        java.math.BigDecimal availableAmount = context.getAccountBefore().getAvailableAmount();
        if (availableAmount == null || availableAmount.compareTo(context.getAmount()) < 0) {
            return "可用资金不足，需要" + context.getAmount() + "，当前可用：" + 
                   (availableAmount != null ? availableAmount : java.math.BigDecimal.ZERO);
        }
        
        return null;
    }
    
    @Override
    protected FundOperationContext doExecute(FundOperationContext context) {
        // 计算实际划转金额（扣除手续费）
        BigDecimal actualFromAmount = context.getAmount().subtract(context.getFee());
        context.setActualAmount(actualFromAmount);
        
        // 获取汇率并计算目标金额
        BigDecimal rate = fundExchangeRateService.getRate(
            context.getFundTypeId(), 
            context.getToFundTypeId()
        );
        if (rate == null) {
            throw new RuntimeException("汇率不存在，无法进行划转");
        }
        context.setExchangeRate(rate);
        
        BigDecimal toAmount = fundExchangeRateService.calculateAmount(
            actualFromAmount, 
            context.getFundTypeId(), 
            context.getToFundTypeId()
        );
        if (toAmount == null) {
            throw new RuntimeException("无法计算目标金额");
        }
        
        // 执行划转
        // 扣减源账户（扣除总额，包含手续费）
        userFundAccountService.withdraw(
            context.getUserId(),
            context.getFundTypeId(),
            context.getAmount(),
            context.getBusinessId(),
            context.getDescription() != null ? context.getDescription() : 
                "资金划转，划转金额：" + context.getAmount() + "，手续费：" + context.getFee() + "，实际划转：" + actualFromAmount
        );
        
        // 增加目标账户（实际到账金额）
        userFundAccountService.recharge(
            context.getUserId(),
            context.getToFundTypeId(),
            toAmount,
            context.getBusinessId(),
            context.getDescription() != null ? context.getDescription() : 
                "资金划转，到账金额：" + toAmount
        );
        
        return context;
    }
}

