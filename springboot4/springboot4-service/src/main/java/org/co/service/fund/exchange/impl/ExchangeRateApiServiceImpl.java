package org.co.service.fund.exchange.impl;

import org.co.service.FundTypeConfigService;
import org.co.service.fund.exchange.ExchangeRateApiService;
import org.co.framework.entity.FundTypeConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 汇率API服务实现（门面模式）
 * 根据配置选择不同的API提供商
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class ExchangeRateApiServiceImpl {
    
    private static final Logger log = LoggerFactory.getLogger(ExchangeRateApiServiceImpl.class);
    
    @Value("${fund.exchange-rate.api.provider:coinGecko}")
    private String provider;
    
    @Autowired(required = false)
    @Qualifier("coinGeckoApiService")
    private ExchangeRateApiService coinGeckoApiService;
    
    @Autowired
    private FundTypeConfigService fundTypeConfigService;
    
    /**
     * 获取当前使用的API服务
     */
    private ExchangeRateApiService getApiService() {
        if ("coinGecko".equalsIgnoreCase(provider) && coinGeckoApiService != null && coinGeckoApiService.isAvailable()) {
            return coinGeckoApiService;
        }
        
        // 默认使用CoinGecko
        if (coinGeckoApiService != null && coinGeckoApiService.isAvailable()) {
            return coinGeckoApiService;
        }
        
        log.warn("没有可用的汇率API服务，provider={}", provider);
        return null;
    }
    
    /**
     * 获取汇率
     * 
     * @param fromFundTypeId 源资金类型ID
     * @param toFundTypeId 目标资金类型ID
     * @return 汇率
     */
    public BigDecimal getExchangeRate(Long fromFundTypeId, Long toFundTypeId) {
        ExchangeRateApiService apiService = getApiService();
        if (apiService == null) {
            return null;
        }
        
        try {
            // 获取资金类型配置
            FundTypeConfig fromConfig = fundTypeConfigService.getById(fromFundTypeId);
            FundTypeConfig toConfig = fundTypeConfigService.getById(toFundTypeId);
            
            if (fromConfig == null || toConfig == null) {
                log.warn("资金类型配置不存在: fromFundTypeId={}, toFundTypeId={}", fromFundTypeId, toFundTypeId);
                return null;
            }
            
            // 使用资金类型的code作为货币代码
            String fromCurrency = fromConfig.getCode();
            String toCurrency = toConfig.getCode();
            
            return apiService.getExchangeRate(fromCurrency, toCurrency);
            
        } catch (Exception e) {
            log.error("获取汇率失败: fromFundTypeId={}, toFundTypeId={}", fromFundTypeId, toFundTypeId, e);
            return null;
        }
    }
    
    /**
     * 批量获取汇率
     * 
     * @param fromFundTypeId 源资金类型ID
     * @param toFundTypeIds 目标资金类型ID列表
     * @return 汇率映射表
     */
    public Map<String, BigDecimal> getExchangeRates(Long fromFundTypeId, Long... toFundTypeIds) {
        ExchangeRateApiService apiService = getApiService();
        if (apiService == null) {
            return Map.of();
        }
        
        try {
            FundTypeConfig fromConfig = fundTypeConfigService.getById(fromFundTypeId);
            if (fromConfig == null) {
                return Map.of();
            }
            
            String fromCurrency = fromConfig.getCode();
            String[] toCurrencies = new String[toFundTypeIds.length];
            
            for (int i = 0; i < toFundTypeIds.length; i++) {
                FundTypeConfig toConfig = fundTypeConfigService.getById(toFundTypeIds[i]);
                if (toConfig != null) {
                    toCurrencies[i] = toConfig.getCode();
                }
            }
            
            return apiService.getExchangeRates(fromCurrency, toCurrencies);
            
        } catch (Exception e) {
            log.error("批量获取汇率失败: fromFundTypeId={}", fromFundTypeId, e);
            return Map.of();
        }
    }
    
    /**
     * 检查API是否可用
     */
    public boolean isAvailable() {
        ExchangeRateApiService apiService = getApiService();
        return apiService != null && apiService.isAvailable();
    }
    
    /**
     * 获取API提供商名称
     */
    public String getProviderName() {
        ExchangeRateApiService apiService = getApiService();
        return apiService != null ? apiService.getProviderName() : "None";
    }
}

