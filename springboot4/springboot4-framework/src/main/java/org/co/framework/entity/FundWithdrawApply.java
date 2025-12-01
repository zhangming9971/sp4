package org.co.framework.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 提现申请实体类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fund_withdraw_apply")
public class FundWithdrawApply extends BaseEntity {
    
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
     * 提现金额
     */
    private BigDecimal amount;
    
    /**
     * 提现方式
     */
    private String withdrawMethod;
    
    /**
     * 提现账户
     */
    private String withdrawAccount;
    
    /**
     * 状态：0-待审核，1-已通过，2-已拒绝，3-已完成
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
    
    /**
     * 完成时间
     */
    private LocalDateTime completeTime;
}

