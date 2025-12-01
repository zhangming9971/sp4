package org.co.framework.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 用户资金账户实体类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user_fund_account")
public class UserFundAccount extends BaseEntity {
    
    /**
     * 用户ID（关联h5_user表）
     */
    private Long userId;
    
    /**
     * 资金类型ID（关联fund_type_config表）
     */
    private Long fundTypeId;
    
    /**
     * 可用金额
     */
    private BigDecimal availableAmount;
    
    /**
     * 冻结金额
     */
    private BigDecimal frozenAmount;
}

