package org.co.framework.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 汇率配置实体类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fund_exchange_rate")
public class FundExchangeRate extends BaseEntity {
    
    /**
     * 源资金类型ID
     */
    private Long fromFundTypeId;
    
    /**
     * 目标资金类型ID
     */
    private Long toFundTypeId;
    
    /**
     * 汇率
     */
    private BigDecimal rate;
    
    /**
     * 更新来源：manual-手动，api-API自动
     */
    private String updateSource;
    
    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;
}

