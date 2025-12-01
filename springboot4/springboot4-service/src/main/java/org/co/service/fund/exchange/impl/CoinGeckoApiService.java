package org.co.service.fund.exchange.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.co.service.fund.exchange.ExchangeRateApiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

/**
 * CoinGecko API服务实现
 * 支持加密货币和法币汇率查询
 * API文档：https://www.coingecko.com/en/api/documentation
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service("coinGeckoApiService")
public class CoinGeckoApiService implements ExchangeRateApiService {
    
    private static final Logger log = LoggerFactory.getLogger(CoinGeckoApiService.class);
    
    private static final String API_BASE_URL = "https://api.coingecko.com/api/v3";
    
    @Value("${fund.exchange-rate.api.coingecko.enabled:true}")
    private boolean enabled;
    
    @Value("${fund.exchange-rate.api.coingecko.api-key:}")
    private String apiKey;
    
    @Autowired(required = false)
    private RestTemplate restTemplate;
    
    private final ObjectMapper objectMapper;
    
    // 货币代码映射表（将内部代码映射到CoinGecko的ID）
    private static final Map<String, String> CURRENCY_MAP = new HashMap<>();
    
    static {
        // 加密货币映射
        CURRENCY_MAP.put("BTC", "bitcoin");
        CURRENCY_MAP.put("ETH", "ethereum");
        CURRENCY_MAP.put("USDT", "tether");
        CURRENCY_MAP.put("BNB", "binancecoin");
        CURRENCY_MAP.put("SOL", "solana");
        CURRENCY_MAP.put("XRP", "ripple");
        CURRENCY_MAP.put("ADA", "cardano");
        CURRENCY_MAP.put("DOGE", "dogecoin");
        CURRENCY_MAP.put("TRX", "tron");
        CURRENCY_MAP.put("DOT", "polkadot");
        CURRENCY_MAP.put("LINK", "chainlink");
        CURRENCY_MAP.put("BUSD", "binance-usd");
        CURRENCY_MAP.put("AVAX", "avalanche-2");
        CURRENCY_MAP.put("MATIC", "matic-network");
        CURRENCY_MAP.put("UNI", "uniswap");
        CURRENCY_MAP.put("LTC", "litecoin");
        CURRENCY_MAP.put("BCH", "bitcoin-cash");
        CURRENCY_MAP.put("XLM", "stellar");
        CURRENCY_MAP.put("XMR", "monero");
        CURRENCY_MAP.put("ETC", "ethereum-classic");
        CURRENCY_MAP.put("FIL", "filecoin");
        CURRENCY_MAP.put("ALGO", "algorand");
        // 代币映射
        CURRENCY_MAP.put("USDC", "usd-coin");
        CURRENCY_MAP.put("DAI", "dai");
        CURRENCY_MAP.put("WBTC", "wrapped-bitcoin");
        CURRENCY_MAP.put("WETH", "weth");
        CURRENCY_MAP.put("SHIB", "shiba-inu");
        CURRENCY_MAP.put("APE", "apecoin");
        
        // 法币映射（CoinGecko使用小写）
        CURRENCY_MAP.put("USD", "usd");
        CURRENCY_MAP.put("CNY", "cny");
        CURRENCY_MAP.put("EUR", "eur");
        CURRENCY_MAP.put("GBP", "gbp");
        CURRENCY_MAP.put("JPY", "jpy");
        CURRENCY_MAP.put("KRW", "krw");
        CURRENCY_MAP.put("HKD", "hkd");
        CURRENCY_MAP.put("SGD", "sgd");
        CURRENCY_MAP.put("AUD", "aud");
        CURRENCY_MAP.put("CAD", "cad");
        CURRENCY_MAP.put("CHF", "chf");
        CURRENCY_MAP.put("NZD", "nzd");
        CURRENCY_MAP.put("TWD", "twd");
        CURRENCY_MAP.put("THB", "thb");
        CURRENCY_MAP.put("INR", "inr");
        CURRENCY_MAP.put("RUB", "rub");
        CURRENCY_MAP.put("BRL", "brl");
        CURRENCY_MAP.put("MXN", "mxn");
    }
    
    public CoinGeckoApiService() {
        this.objectMapper = new ObjectMapper();
    }
    
    private RestTemplate getRestTemplate() {
        if (restTemplate == null) {
            restTemplate = new RestTemplate();
        }
        return restTemplate;
    }
    
    @Override
    public BigDecimal getExchangeRate(String fromCurrency, String toCurrency) {
        if (!enabled || !isAvailable()) {
            return null;
        }
        
        try {
            String fromId = CURRENCY_MAP.getOrDefault(fromCurrency.toUpperCase(), fromCurrency.toLowerCase());
            String toId = CURRENCY_MAP.getOrDefault(toCurrency.toUpperCase(), toCurrency.toLowerCase());
            
            // 如果源货币和目标货币相同，返回1
            if (fromId.equals(toId)) {
                return BigDecimal.ONE;
            }
            
            // 如果源货币是法币，需要特殊处理
            if (isFiatCurrency(fromCurrency)) {
                return getFiatToCryptoRate(fromCurrency, toCurrency);
            }
            
            // 获取加密货币对法币的汇率
            String url = API_BASE_URL + "/simple/price?ids=" + fromId + "&vs_currencies=" + toId;
            if (apiKey != null && !apiKey.isEmpty()) {
                url += "&x_cg_demo_api_key=" + apiKey;
            }
            
            String response = getRestTemplate().getForObject(url, String.class);
            if (response == null || response.isEmpty()) {
                log.warn("CoinGecko API返回空响应: fromCurrency={}, toCurrency={}", fromCurrency, toCurrency);
                return null;
            }
            
            JsonNode jsonNode = objectMapper.readTree(response);
            JsonNode priceNode = jsonNode.get(fromId);
            if (priceNode == null || !priceNode.has(toId)) {
                log.warn("CoinGecko API未找到汇率: fromCurrency={}, toCurrency={}", fromCurrency, toCurrency);
                return null;
            }
            
            BigDecimal rate = priceNode.get(toId).decimalValue();
            return rate.setScale(8, RoundingMode.HALF_UP);
            
        } catch (Exception e) {
            log.error("从CoinGecko获取汇率失败: fromCurrency={}, toCurrency={}", fromCurrency, toCurrency, e);
            return null;
        }
    }
    
    @Override
    public Map<String, BigDecimal> getExchangeRates(String fromCurrency, String... toCurrencies) {
        Map<String, BigDecimal> rates = new HashMap<>();
        for (String toCurrency : toCurrencies) {
            BigDecimal rate = getExchangeRate(fromCurrency, toCurrency);
            if (rate != null) {
                rates.put(toCurrency, rate);
            }
        }
        return rates;
    }
    
    @Override
    public boolean isAvailable() {
        if (!enabled) {
            return false;
        }
        try {
            // 简单测试API是否可用
            String url = API_BASE_URL + "/ping";
            String response = getRestTemplate().getForObject(url, String.class);
            return response != null && response.contains("gecko_says");
        } catch (Exception e) {
            log.warn("CoinGecko API不可用", e);
            return false;
        }
    }
    
    @Override
    public String getProviderName() {
        return "CoinGecko";
    }
    
    /**
     * 判断是否为法币
     */
    private boolean isFiatCurrency(String currency) {
        String upper = currency.toUpperCase();
        return upper.equals("USD") || upper.equals("CNY") || upper.equals("EUR") 
            || upper.equals("GBP") || upper.equals("JPY") || upper.equals("KRW")
            || upper.equals("HKD") || upper.equals("SGD") || upper.equals("AUD")
            || upper.equals("CAD") || upper.equals("CHF") || upper.equals("NZD")
            || upper.equals("TWD") || upper.equals("THB") || upper.equals("INR")
            || upper.equals("RUB") || upper.equals("BRL") || upper.equals("MXN");
    }
    
    /**
     * 获取法币到加密货币的汇率
     */
    private BigDecimal getFiatToCryptoRate(String fromCurrency, String toCurrency) {
        try {
            // 先获取加密货币对USD的汇率
            String cryptoId = CURRENCY_MAP.getOrDefault(toCurrency.toUpperCase(), toCurrency.toLowerCase());
            String url = API_BASE_URL + "/simple/price?ids=" + cryptoId + "&vs_currencies=usd";
            if (apiKey != null && !apiKey.isEmpty()) {
                url += "&x_cg_demo_api_key=" + apiKey;
            }
            
            String response = getRestTemplate().getForObject(url, String.class);
            if (response == null || response.isEmpty()) {
                return null;
            }
            
            JsonNode jsonNode = objectMapper.readTree(response);
            JsonNode priceNode = jsonNode.get(cryptoId);
            if (priceNode == null || !priceNode.has("usd")) {
                return null;
            }
            
            BigDecimal cryptoToUsd = priceNode.get("usd").decimalValue();
            
            // 如果源货币是USD，直接返回
            if (fromCurrency.toUpperCase().equals("USD")) {
                return BigDecimal.ONE.divide(cryptoToUsd, 8, RoundingMode.HALF_UP);
            }
            
            // 获取法币对USD的汇率（使用ExchangeRate-API或Fixer.io）
            // 这里简化处理，假设1 USD = 1 USD
            BigDecimal fiatToUsd = getFiatToUsdRate(fromCurrency);
            if (fiatToUsd == null) {
                return null;
            }
            
            // 计算：1 fromCurrency = (1/USD) * (USD/crypto) = 1/crypto
            // 但我们需要的是 fromCurrency -> crypto
            // 1 fromCurrency = (1/fiatToUsd) * (1/cryptoToUsd) = 1/(fiatToUsd * cryptoToUsd)
            return BigDecimal.ONE.divide(fiatToUsd.multiply(cryptoToUsd), 8, RoundingMode.HALF_UP);
            
        } catch (Exception e) {
            log.error("获取法币到加密货币汇率失败", e);
            return null;
        }
    }
    
    /**
     * 获取法币对USD的汇率（简化实现，实际应该调用法币汇率API）
     */
    private BigDecimal getFiatToUsdRate(String currency) {
        // 这里可以集成ExchangeRate-API或Fixer.io
        // 暂时返回固定汇率（仅用于演示）
        Map<String, BigDecimal> rates = new HashMap<>();
        rates.put("USD", BigDecimal.ONE);
        rates.put("CNY", new BigDecimal("0.14")); // 1 CNY = 0.14 USD
        rates.put("EUR", new BigDecimal("1.10"));
        rates.put("GBP", new BigDecimal("1.27"));
        rates.put("JPY", new BigDecimal("0.0067"));
        rates.put("KRW", new BigDecimal("0.00076"));
        rates.put("HKD", new BigDecimal("0.13"));
        rates.put("SGD", new BigDecimal("0.74"));
        rates.put("AUD", new BigDecimal("0.65"));
        rates.put("CAD", new BigDecimal("0.73"));
        rates.put("CHF", new BigDecimal("1.10"));
        rates.put("NZD", new BigDecimal("0.60"));
        rates.put("TWD", new BigDecimal("0.032"));
        rates.put("THB", new BigDecimal("0.028"));
        rates.put("INR", new BigDecimal("0.012"));
        rates.put("RUB", new BigDecimal("0.011"));
        rates.put("BRL", new BigDecimal("0.20"));
        rates.put("MXN", new BigDecimal("0.059"));
        
        return rates.get(currency.toUpperCase());
    }
}

