package org.co.service.fund.operation.strategy;

import org.co.service.fund.operation.FundOperationContext;
import org.co.service.fund.operation.enums.FundOperationType;

/**
 * 资金操作策略接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface FundOperationStrategy {
    
    /**
     * 获取操作类型
     * 
     * @return 操作类型
     */
    FundOperationType getOperationType();
    
    /**
     * 验证操作
     * 
     * @param context 操作上下文
     * @return 验证错误信息，如果通过验证返回null
     */
    String validate(FundOperationContext context);
    
    /**
     * 计算手续费
     * 
     * @param context 操作上下文
     * @return 手续费金额
     */
    java.math.BigDecimal calculateFee(FundOperationContext context);
    
    /**
     * 执行操作
     * 
     * @param context 操作上下文
     * @return 操作后的上下文（包含更新后的账户信息）
     */
    FundOperationContext execute(FundOperationContext context);
}

