package org.co.framework.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 配置模块枚举
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum ConfigModule {
    
    /**
     * 资金模块
     */
    FUND("fund", "资金管理", "资金相关的配置"),
    
    /**
     * 系统模块
     */
    SYSTEM("system", "系统管理", "系统相关的配置"),
    
    /**
     * 汇率模块
     */
    EXCHANGE("exchange", "汇率管理", "汇率相关的配置"),
    
    /**
     * 通知模块
     */
    NOTIFICATION("notification", "通知管理", "通知相关的配置"),
    
    /**
     * 支付模块
     */
    PAYMENT("payment", "支付管理", "支付相关的配置");
    
    /**
     * 模块代码（用于配置键）
     */
    private final String code;
    
    /**
     * 模块名称
     */
    private final String name;
    
    /**
     * 模块描述
     */
    private final String description;
    
    /**
     * 根据代码获取枚举
     */
    public static ConfigModule getByCode(String code) {
        for (ConfigModule module : values()) {
            if (module.getCode().equals(code)) {
                return module;
            }
        }
        return null;
    }
}

