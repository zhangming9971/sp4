package org.co.framework.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 充值申请实体类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fund_recharge_apply")
public class FundRechargeApply extends BaseEntity {
    
    /**
     * 申请编号（唯一）
     */
    private String applyNo;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 资金类型ID
     */
    private Long fundTypeId;
    
    /**
     * 充值金额
     */
    private BigDecimal amount;
    
    /**
     * 支付方式
     */
    private String paymentMethod;
    
    /**
     * 支付凭证（图片URL等）
     */
    private String paymentProof;
    
    /**
     * 状态：0-待审核，1-已通过，2-已拒绝
     */
    private Integer status;
    
    /**
     * 审核人ID
     */
    private Long auditorId;
    
    /**
     * 审核时间
     */
    private LocalDateTime auditTime;
    
    /**
     * 审核备注
     */
    private String auditRemark;
    
    /**
     * 申请时间
     */
    private LocalDateTime applyTime;
}

