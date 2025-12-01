package org.co.framework.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 汇率历史实体类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
@TableName("fund_exchange_rate_history")
public class FundExchangeRateHistory {
    
    /**
     * 主键ID
     */
    private Long id;
    
    /**
     * 汇率配置ID（关联fund_exchange_rate表）
     */
    private Long exchangeRateId;
    
    /**
     * 旧汇率
     */
    private BigDecimal oldRate;
    
    /**
     * 新汇率
     */
    private BigDecimal newRate;
    
    /**
     * 更新来源：manual-手动，api-API自动
     */
    private String updateSource;
    
    /**
     * 操作人ID（手动更新时）
     */
    private Long operatorId;
    
    /**
     * 备注
     */
    private String remark;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}

