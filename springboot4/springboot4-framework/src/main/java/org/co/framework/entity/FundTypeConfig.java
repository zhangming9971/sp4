package org.co.framework.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 资金类型配置实体类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fund_type_config")
public class FundTypeConfig extends BaseEntity {
    
    /**
     * 类型编码（唯一，如BTC/USD/TOKEN）
     */
    private String code;
    
    /**
     * 类型名称
     */
    private String name;
    
    /**
     * 分类：crypto-加密货币，fiat-法币，token-代币
     */
    private String category;
    
    /**
     * 图标URL
     */
    private String icon;
    
    /**
     * 排序
     */
    private Integer sort;
    
    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;
    
    /**
     * 精度（小数位数，如8位）
     */
    private Integer precision;
    
    /**
     * 单位/符号（如$、¥、BTC）
     */
    private String unit;
    
    /**
     * 单位符号位置：0-数字前，1-数字后
     */
    private Integer unitPosition;
    
    /**
     * 显示小数位数（用于前端显示）
     */
    private Integer displayDecimals;
    
    /**
     * 显示格式：0-标准格式，1-千分位格式，2-科学计数法
     */
    private Integer displayFormat;
    
    /**
     * 是否使用千分位分隔符：0-不使用，1-使用
     */
    private Integer useThousandSeparator;
    
    /**
     * 千分位分隔符样式：0-逗号(,)，1-空格( )，2-点(.)，3-下划线(_)
     */
    private Integer thousandSeparatorStyle;
    
    /**
     * 小数位分隔符样式：0-点(.)，1-逗号(,)
     */
    private Integer decimalSeparatorStyle;
    
    /**
     * 精度显示方式（显示时的舍入模式）：0-四舍五入，1-向上取整，2-向下取整，3-截断，4-向零取整
     * 对应 RoundingMode: ROUND_HALF_UP, CEILING, FLOOR, DOWN, DOWN
     */
    private Integer displayRoundingMode;
    
    /**
     * 精度计算保留方式（计算时的舍入模式）：0-四舍五入，1-向上取整，2-向下取整，3-截断，4-向零取整
     * 对应 RoundingMode: ROUND_HALF_UP, CEILING, FLOOR, DOWN, DOWN
     */
    private Integer calculationRoundingMode;
    
    /**
     * 最小单位名称（如聪、wei、satoshi等，用于显示）
     */
    private String minUnitName;
    
    /**
     * 最小单位换算比例（1个主单位 = 多少最小单位，如1 BTC = 100000000 satoshi）
     */
    private BigDecimal minUnitRatio;
    
    /**
     * 是否显示最小单位：0-不显示，1-显示
     */
    private Integer showMinUnit;
    
    /**
     * 显示名称（用于前端显示，支持多语言）
     */
    private String displayName;
    
    /**
     * 是否在前端显示：0-不显示，1-显示
     */
    private Integer visible;
    
    /**
     * 币种描述
     */
    private String description;
    
    /**
     * 币种官网URL
     */
    private String website;
    
    /**
     * 币种白皮书URL
     */
    private String whitepaper;
    
    /**
     * 币种区块浏览器URL
     */
    private String explorer;
    
    /**
     * 备注
     * 
     * 注意：划转、充值、提现相关配置已迁移到 sys_config 表，使用配置管理系统进行管理
     * 配置键格式：fund.{operation}.{scope}
     * - operation: transfer（划转）、recharge（充值）、withdraw（提现）
     * - scope: global（全局）、{fundTypeCode}（币种）、user.{userId}（用户）
     */
    private String remark;
}

