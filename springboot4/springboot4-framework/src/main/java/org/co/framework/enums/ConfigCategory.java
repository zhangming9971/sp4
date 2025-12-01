package org.co.framework.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 配置分类枚举
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum ConfigCategory {
    
    // ========== 资金模块分类 ==========
    
    /**
     * 划转配置
     */
    TRANSFER("transfer", "划转配置", "资金划转相关的配置"),
    
    /**
     * 充值配置
     */
    RECHARGE("recharge", "充值配置", "资金充值相关的配置"),
    
    /**
     * 提现配置
     */
    WITHDRAW("withdraw", "提现配置", "资金提现相关的配置"),
    
    // ========== 系统模块分类 ==========
    
    /**
     * 上传配置
     */
    UPLOAD("upload", "上传配置", "文件上传相关的配置"),
    
    /**
     * 验证码配置
     */
    CAPTCHA("captcha", "验证码配置", "验证码相关的配置"),
    
    /**
     * JWT配置
     */
    JWT("jwt", "JWT配置", "JWT令牌相关的配置"),
    
    // ========== 汇率模块分类 ==========
    
    /**
     * 汇率配置
     */
    RATE("rate", "汇率配置", "汇率相关的配置"),
    
    // ========== 通知模块分类 ==========
    
    /**
     * 邮件配置
     */
    EMAIL("email", "邮件配置", "邮件通知相关的配置"),
    
    /**
     * 短信配置
     */
    SMS("sms", "短信配置", "短信通知相关的配置");
    
    /**
     * 分类代码（用于配置键）
     */
    private final String code;
    
    /**
     * 分类名称
     */
    private final String name;
    
    /**
     * 分类描述
     */
    private final String description;
    
    /**
     * 根据代码获取枚举
     */
    public static ConfigCategory getByCode(String code) {
        for (ConfigCategory category : values()) {
            if (category.getCode().equals(code)) {
                return category;
            }
        }
        return null;
    }
}

