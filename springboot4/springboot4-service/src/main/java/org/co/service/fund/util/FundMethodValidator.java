package org.co.service.fund.util;

import org.co.framework.dto.fund.FundRechargeConfig;
import org.co.framework.dto.fund.FundWithdrawConfig;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 支付/提现方式验证工具类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Component
public class FundMethodValidator {
    
    /**
     * 验证支付方式是否支持
     * 
     * @param config 充值配置
     * @param paymentMethod 支付方式
     * @return 是否支持
     */
    public boolean isPaymentMethodSupported(FundRechargeConfig config, String paymentMethod) {
        if (config == null || !StringUtils.hasText(paymentMethod)) {
            return false;
        }
        
        List<String> supportedMethods = config.getSupportedMethods();
        if (supportedMethods == null || supportedMethods.isEmpty()) {
            // 如果没有配置支持的方式，默认支持所有方式
            return true;
        }
        
        return supportedMethods.contains(paymentMethod);
    }
    
    /**
     * 验证提现方式是否支持
     * 
     * @param config 提现配置
     * @param withdrawMethod 提现方式
     * @return 是否支持
     */
    public boolean isWithdrawMethodSupported(FundWithdrawConfig config, String withdrawMethod) {
        if (config == null || !StringUtils.hasText(withdrawMethod)) {
            return false;
        }
        
        List<String> supportedMethods = config.getSupportedMethods();
        if (supportedMethods == null || supportedMethods.isEmpty()) {
            // 如果没有配置支持的方式，默认支持所有方式
            return true;
        }
        
        return supportedMethods.contains(withdrawMethod);
    }
    
    /**
     * 获取支持的充值方式列表
     * 
     * @param config 充值配置
     * @return 支持的充值方式列表
     */
    public List<String> getSupportedRechargeMethods(FundRechargeConfig config) {
        if (config == null || config.getSupportedMethods() == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(config.getSupportedMethods());
    }
    
    /**
     * 获取支持的提现方式列表
     * 
     * @param config 提现配置
     * @return 支持的提现方式列表
     */
    public List<String> getSupportedWithdrawMethods(FundWithdrawConfig config) {
        if (config == null || config.getSupportedMethods() == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(config.getSupportedMethods());
    }
}

