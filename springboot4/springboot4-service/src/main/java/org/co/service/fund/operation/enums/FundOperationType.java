package org.co.service.fund.operation.enums;

/**
 * 资金操作类型枚举
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public enum FundOperationType {
    
    /**
     * 充值
     */
    RECHARGE("recharge", "充值"),
    
    /**
     * 提现
     */
    WITHDRAW("withdraw", "提现"),
    
    /**
     * 划转
     */
    TRANSFER("transfer", "划转"),
    
    /**
     * 冻结
     */
    FREEZE("freeze", "冻结"),
    
    /**
     * 解冻
     */
    UNFREEZE("unfreeze", "解冻"),
    
    /**
     * 消费
     */
    CONSUME("consume", "消费"),
    
    /**
     * 赠送
     */
    GIFT("gift", "赠送");
    
    private final String code;
    private final String name;
    
    FundOperationType(String code, String name) {
        this.code = code;
        this.name = name;
    }
    
    public String getCode() {
        return code;
    }
    
    public String getName() {
        return name;
    }
    
    /**
     * 根据code获取枚举
     */
    public static FundOperationType fromCode(String code) {
        for (FundOperationType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("未知的操作类型: " + code);
    }
}

