package org.co.framework.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 资金记录实体类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fund_record")
public class FundRecord extends BaseEntity {
    
    /**
     * 记录编号（唯一）
     */
    private String recordNo;
    
    /**
     * 记录类型
     */
    private String recordType;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 资金类型ID（关联fund_type_config表）
     */
    private Long fundTypeId;
    
    /**
     * 操作类型：recharge-充值，withdraw-提现，transfer-划转，gift-赠送，consume-消费，freeze-冻结，unfreeze-解冻
     */
    private String operationType;
    
    /**
     * 账户类型（余额、积分等）
     */
    private String accountType;
    
    /**
     * 金额
     */
    private BigDecimal amount;
    
    /**
     * 操作前余额
     */
    private BigDecimal balanceBefore;
    
    /**
     * 操作后余额
     */
    private BigDecimal balanceAfter;
    
    /**
     * 业务类型（订单支付、退款等）
     */
    private String businessType;
    
    /**
     * 业务ID（订单号等）
     */
    private String businessId;
    
    /**
     * 描述
     */
    private String description;
    
    /**
     * 状态：0-待处理，1-成功，2-失败
     */
    private Integer status;
    
    /**
     * 备注
     */
    private String remark;
    
    /**
     * 追踪ID（用于幂等性）
     */
    private String traceId;
    
    /**
     * 记录时间
     */
    private java.time.LocalDateTime recordTime;
}

