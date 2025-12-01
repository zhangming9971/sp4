package org.co.service.fund.operation;

import lombok.Builder;
import lombok.Data;
import org.co.framework.entity.FundTypeConfig;
import org.co.framework.entity.UserFundAccount;
import org.co.service.fund.operation.enums.FundOperationType;

import java.math.BigDecimal;

/**
 * 资金操作上下文
 * 封装操作所需的所有上下文信息
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
@Builder
public class FundOperationContext {
    
    /**
     * 操作类型
     */
    private FundOperationType operationType;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 资金类型ID
     */
    private Long fundTypeId;
    
    /**
     * 资金类型配置
     */
    private FundTypeConfig fundTypeConfig;
    
    /**
     * 操作金额
     */
    private BigDecimal amount;
    
    /**
     * 手续费
     */
    private BigDecimal fee;
    
    /**
     * 实际金额（扣除手续费后）
     */
    private BigDecimal actualAmount;
    
    /**
     * 目标资金类型ID（用于划转）
     */
    private Long toFundTypeId;
    
    /**
     * 目标资金类型配置（用于划转）
     */
    private FundTypeConfig toFundTypeConfig;
    
    /**
     * 目标用户ID（用于赠送）
     */
    private Long toUserId;
    
    /**
     * 操作前账户信息
     */
    private UserFundAccount accountBefore;
    
    /**
     * 操作后账户信息
     */
    private UserFundAccount accountAfter;
    
    /**
     * 操作前可用余额
     */
    private BigDecimal availableBalanceBefore;
    
    /**
     * 操作后可用余额
     */
    private BigDecimal availableBalanceAfter;
    
    /**
     * 操作前冻结余额
     */
    private BigDecimal frozenBalanceBefore;
    
    /**
     * 操作后冻结余额
     */
    private BigDecimal frozenBalanceAfter;
    
    /**
     * 业务类型
     */
    private String businessType;
    
    /**
     * 业务ID
     */
    private String businessId;
    
    /**
     * 关联申请ID
     */
    private Long applyId;
    
    /**
     * 操作描述
     */
    private String description;
    
    /**
     * 支付方式（用于充值）
     */
    private String paymentMethod;
    
    /**
     * 提现方式（用于提现）
     */
    private String withdrawMethod;
    
    /**
     * 汇率（用于划转）
     */
    private BigDecimal exchangeRate;
    
    /**
     * 操作人ID
     */
    private Long operatorId;
    
    /**
     * 追踪ID（用于幂等性）
     */
    private String traceId;
}

