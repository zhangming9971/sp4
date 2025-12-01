package org.co.framework.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 资金操作结果DTO
 * 返回给外部调用者
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
public class FundOperationResult {
    
    /**
     * 是否成功
     */
    private Boolean success;
    
    /**
     * 操作类型
     */
    private String operationType;
    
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
     * 资金流水记录ID
     */
    private Long recordId;
    
    /**
     * 消息
     */
    private String message;
}

