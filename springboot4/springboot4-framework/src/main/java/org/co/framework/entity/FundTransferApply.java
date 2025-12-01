package org.co.framework.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 资金划转申请实体类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fund_transfer_apply")
public class FundTransferApply extends BaseEntity {
    
    /**
     * 申请编号（唯一）
     */
    private String applyNo;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 源资金类型ID
     */
    private Long fromFundTypeId;
    
    /**
     * 目标资金类型ID
     */
    private Long toFundTypeId;
    
    /**
     * 源金额
     */
    private BigDecimal fromAmount;
    
    /**
     * 目标金额（根据汇率计算）
     */
    private BigDecimal toAmount;
    
    /**
     * 使用的汇率
     */
    private BigDecimal exchangeRate;
    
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

