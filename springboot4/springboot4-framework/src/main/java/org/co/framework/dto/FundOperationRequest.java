package org.co.framework.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 资金操作请求DTO
 * 用于外部调用统一服务
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
public class FundOperationRequest {
    
    /**
     * 操作类型（RECHARGE, WITHDRAW, TRANSFER, FREEZE, UNFREEZE, CONSUME, GIFT）
     */
    private String operationType;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 资金类型ID
     */
    private Long fundTypeId;
    
    /**
     * 操作金额
     */
    private BigDecimal amount;
    
    /**
     * 目标资金类型ID（用于划转）
     */
    private Long toFundTypeId;
    
    /**
     * 目标用户ID（用于赠送）
     */
    private Long toUserId;
    
    /**
     * 业务类型
     */
    private String businessType;
    
    /**
     * 业务ID
     */
    private String businessId;
    
    /**
     * 关联申请ID（如果是从申请审核触发的）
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
     * 操作人ID
     */
    private Long operatorId;
    
    /**
     * 追踪ID（用于幂等性）
     */
    private String traceId;
}

