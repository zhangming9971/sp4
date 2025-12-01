package org.co.framework.dto.fund;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 资金提现配置DTO
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
public class FundWithdrawConfig {
    
    /**
     * 是否启用
     */
    private Boolean enabled;
    
    /**
     * 是否需要审核
     */
    private Boolean requireAudit;
    
    /**
     * 手续费类型：0-无手续费，1-固定金额，2-百分比
     */
    private Integer feeType;
    
    /**
     * 手续费金额（固定金额时使用）
     */
    private BigDecimal feeAmount;
    
    /**
     * 手续费费率（百分比时使用，如0.01表示1%）
     */
    private BigDecimal feeRate;
    
    /**
     * 最小提现金额
     */
    private BigDecimal minAmount;
    
    /**
     * 最大提现金额
     */
    private BigDecimal maxAmount;
    
    /**
     * 每日提现限额
     */
    private BigDecimal dailyLimit;
    
    /**
     * 每日提现次数限制
     */
    private Integer dailyCountLimit;
    
    /**
     * 支持的提现方式（如["bank","alipay","wechat"]）
     */
    private List<String> supportedMethods;
}

