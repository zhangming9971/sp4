package org.co.service.fund.exchange;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 汇率API服务接口
 * 支持多种第三方汇率API提供商
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface ExchangeRateApiService {
    
    /**
     * 获取汇率
     * 
     * @param fromCurrency 源货币代码（如：USD, BTC, ETH）
     * @param toCurrency 目标货币代码（如：CNY, USDT）
     * @return 汇率，如果获取失败返回null
     */
    BigDecimal getExchangeRate(String fromCurrency, String toCurrency);
    
    /**
     * 批量获取汇率
     * 
     * @param fromCurrency 源货币代码
     * @param toCurrencies 目标货币代码列表
     * @return 汇率映射表，key为目标货币代码，value为汇率
     */
    Map<String, BigDecimal> getExchangeRates(String fromCurrency, String... toCurrencies);
    
    /**
     * 检查API是否可用
     * 
     * @return true表示可用，false表示不可用
     */
    boolean isAvailable();
    
    /**
     * 获取API提供商名称
     * 
     * @return 提供商名称
     */
    String getProviderName();
}

