package org.co.service.record.enums;

/**
 * 记录类型枚举
 * 支持日志记录和资金记录等多种类型
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public enum RecordType {
    // ========== 日志类型 ==========
    /** 操作日志 */
    OPERATE_LOG,
    /** 访问日志 */
    ACCESS_LOG,
    /** 错误日志 */
    ERROR_LOG,
    /** 用户登录日志 */
    USER_LOGIN_LOG,
    /** H5用户登录日志 */
    H5_USER_LOGIN_LOG,
    /** 慢SQL日志 */
    SLOW_SQL_LOG,
    /** 登录风险日志 */
    LOGIN_RISK_LOG,
    
    // ========== 资金记录类型 ==========
    /** 资金流水（通用） */
    FUND_FLOW,
    /** 收入记录 */
    FUND_INCOME,
    /** 支出记录 */
    FUND_EXPENSE,
    /** 转账记录 */
    FUND_TRANSFER,
    /** 冻结记录 */
    FUND_FREEZE,
    /** 解冻记录 */
    FUND_UNFREEZE,
    /** 结算记录 */
    FUND_SETTLEMENT,
    /** 订单支付 */
    ORDER_PAYMENT,
    /** 订单退款 */
    ORDER_REFUND,
    /** 提现记录 */
    WITHDRAW,
    /** 充值记录 */
    RECHARGE
}

