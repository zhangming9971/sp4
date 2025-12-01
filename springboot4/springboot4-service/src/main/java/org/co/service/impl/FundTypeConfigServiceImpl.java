package org.co.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.co.framework.entity.FundTypeConfig;
import org.co.service.FundTypeConfigService;
import org.co.service.mapper.FundTypeConfigMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 资金类型配置服务实现类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class FundTypeConfigServiceImpl extends ServiceImpl<FundTypeConfigMapper, FundTypeConfig> implements FundTypeConfigService {
    
    private static final Logger log = LoggerFactory.getLogger(FundTypeConfigServiceImpl.class);
    
    @Override
    public FundTypeConfig getByCode(String code) {
        return baseMapper.selectOne(
            new LambdaQueryWrapper<FundTypeConfig>()
                .eq(FundTypeConfig::getCode, code)
                .eq(FundTypeConfig::getDeleted, 0)
        );
    }
    
    @Override
    public List<FundTypeConfig> listByCategory(String category) {
        return baseMapper.selectList(
            new LambdaQueryWrapper<FundTypeConfig>()
                .eq(FundTypeConfig::getCategory, category)
                .eq(FundTypeConfig::getDeleted, 0)
                .orderByAsc(FundTypeConfig::getSort)
        );
    }
    
    @Override
    public List<FundTypeConfig> listEnabled() {
        return baseMapper.selectList(
            new LambdaQueryWrapper<FundTypeConfig>()
                .eq(FundTypeConfig::getStatus, 1)
                .eq(FundTypeConfig::getDeleted, 0)
                .orderByAsc(FundTypeConfig::getSort)
        );
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int initDefaultCurrencies() {
        List<FundTypeConfig> defaultCurrencies = createDefaultCurrencies();
        int count = 0;
        
        for (FundTypeConfig config : defaultCurrencies) {
            // 检查是否已存在
            FundTypeConfig existing = getByCode(config.getCode());
            if (existing == null) {
                save(config);
                count++;
                log.info("初始化币种: {}", config.getCode());
            } else {
                log.debug("币种已存在，跳过: {}", config.getCode());
            }
        }
        
        log.info("币种初始化完成，共初始化{}个币种", count);
        return count;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchImport(List<FundTypeConfig> configs) {
        if (configs == null || configs.isEmpty()) {
            return 0;
        }
        
        int count = 0;
        for (FundTypeConfig config : configs) {
            try {
                // 检查是否已存在
                FundTypeConfig existing = getByCode(config.getCode());
                if (existing != null) {
                    // 更新现有记录
                    config.setId(existing.getId());
                    updateById(config);
                    log.debug("更新币种: {}", config.getCode());
                } else {
                    // 创建新记录
                    save(config);
                    log.debug("导入币种: {}", config.getCode());
                }
                count++;
            } catch (Exception e) {
                log.error("导入币种失败: code={}", config.getCode(), e);
                // 继续处理下一个
            }
        }
        
        log.info("批量导入完成，共处理{}个币种", count);
        return count;
    }
    
    /**
     * 创建预设币种数据
     */
    private List<FundTypeConfig> createDefaultCurrencies() {
        List<FundTypeConfig> currencies = new ArrayList<>();
        
        // 加密货币
        currencies.add(createCryptoCurrency("BTC", "比特币", "BTC", 1, 8, 8));
        currencies.add(createCryptoCurrency("ETH", "以太坊", "ETH", 2, 8, 8));
        currencies.add(createCryptoCurrency("USDT", "泰达币", "USDT", 3, 8, 2));
        currencies.add(createCryptoCurrency("BNB", "币安币", "BNB", 4, 8, 8));
        currencies.add(createCryptoCurrency("SOL", "索拉纳", "SOL", 5, 8, 8));
        currencies.add(createCryptoCurrency("XRP", "瑞波币", "XRP", 6, 8, 6));
        currencies.add(createCryptoCurrency("ADA", "卡尔达诺", "ADA", 7, 8, 8));
        currencies.add(createCryptoCurrency("DOGE", "狗狗币", "DOGE", 8, 8, 8));
        currencies.add(createCryptoCurrency("DOT", "波卡", "DOT", 9, 8, 8));
        currencies.add(createCryptoCurrency("TRX", "波场", "TRX", 10, 8, 8));
        currencies.add(createCryptoCurrency("LINK", "链环", "LINK", 11, 8, 8));
        currencies.add(createCryptoCurrency("BUSD", "币安美元", "BUSD", 12, 8, 2));
        currencies.add(createCryptoCurrency("AVAX", "雪崩", "AVAX", 13, 8, 8));
        currencies.add(createCryptoCurrency("MATIC", "多边形", "MATIC", 14, 8, 8));
        currencies.add(createCryptoCurrency("UNI", "统一币", "UNI", 15, 8, 8));
        currencies.add(createCryptoCurrency("LTC", "莱特币", "LTC", 16, 8, 8));
        currencies.add(createCryptoCurrency("BCH", "比特币现金", "BCH", 17, 8, 8));
        currencies.add(createCryptoCurrency("XLM", "恒星币", "XLM", 18, 8, 8));
        currencies.add(createCryptoCurrency("XMR", "门罗币", "XMR", 19, 8, 8));
        currencies.add(createCryptoCurrency("ETC", "以太坊经典", "ETC", 20, 8, 8));
        currencies.add(createCryptoCurrency("FIL", "文件币", "FIL", 21, 8, 8));
        currencies.add(createCryptoCurrency("ALGO", "阿尔戈兰德", "ALGO", 22, 8, 8));
        
        // 法币
        currencies.add(createFiatCurrency("USD", "美元", "$", 101, 2, 2, 
            "[\"bank\",\"alipay\",\"wechat\"]", "[\"bank\",\"alipay\",\"wechat\"]"));
        currencies.add(createFiatCurrency("CNY", "人民币", "¥", 102, 2, 2,
            "[\"alipay\",\"wechat\",\"bank\"]", "[\"alipay\",\"wechat\",\"bank\"]"));
        currencies.add(createFiatCurrency("EUR", "欧元", "€", 103, 2, 2,
            "[\"bank\"]", "[\"bank\"]"));
        currencies.add(createFiatCurrency("GBP", "英镑", "£", 104, 2, 2,
            "[\"bank\"]", "[\"bank\"]"));
        currencies.add(createFiatCurrency("JPY", "日元", "¥", 105, 0, 0,
            "[\"bank\"]", "[\"bank\"]"));
        currencies.add(createFiatCurrency("KRW", "韩元", "₩", 106, 0, 0,
            "[\"bank\"]", "[\"bank\"]"));
        currencies.add(createFiatCurrency("HKD", "港币", "HK$", 107, 2, 2,
            "[\"bank\"]", "[\"bank\"]"));
        currencies.add(createFiatCurrency("SGD", "新加坡元", "S$", 108, 2, 2,
            "[\"bank\"]", "[\"bank\"]"));
        currencies.add(createFiatCurrency("AUD", "澳元", "A$", 109, 2, 2,
            "[\"bank\"]", "[\"bank\"]"));
        currencies.add(createFiatCurrency("CAD", "加元", "C$", 110, 2, 2,
            "[\"bank\"]", "[\"bank\"]"));
        currencies.add(createFiatCurrency("CHF", "瑞士法郎", "CHF", 111, 2, 2,
            "[\"bank\"]", "[\"bank\"]"));
        currencies.add(createFiatCurrency("NZD", "新西兰元", "NZ$", 112, 2, 2,
            "[\"bank\"]", "[\"bank\"]"));
        currencies.add(createFiatCurrency("TWD", "台币", "NT$", 113, 2, 2,
            "[\"bank\",\"alipay\",\"wechat\"]", "[\"bank\",\"alipay\",\"wechat\"]"));
        currencies.add(createFiatCurrency("THB", "泰铢", "฿", 114, 2, 2,
            "[\"bank\"]", "[\"bank\"]"));
        currencies.add(createFiatCurrency("INR", "印度卢比", "₹", 115, 2, 2,
            "[\"bank\"]", "[\"bank\"]"));
        currencies.add(createFiatCurrency("RUB", "俄罗斯卢布", "₽", 116, 2, 2,
            "[\"bank\"]", "[\"bank\"]"));
        currencies.add(createFiatCurrency("BRL", "巴西雷亚尔", "R$", 117, 2, 2,
            "[\"bank\"]", "[\"bank\"]"));
        currencies.add(createFiatCurrency("MXN", "墨西哥比索", "Mex$", 118, 2, 2,
            "[\"bank\"]", "[\"bank\"]"));
        
        // 代币
        currencies.add(createToken("USDC", "USD Coin", "USDC", 201, 8, 2));
        currencies.add(createToken("DAI", "Dai稳定币", "DAI", 202, 8, 2));
        currencies.add(createToken("WBTC", "Wrapped Bitcoin", "WBTC", 203, 8, 8));
        currencies.add(createToken("WETH", "Wrapped Ethereum", "WETH", 204, 8, 8));
        currencies.add(createToken("SHIB", "Shiba Inu", "SHIB", 205, 8, 8));
        currencies.add(createToken("APE", "ApeCoin", "APE", 206, 8, 8));
        
        return currencies;
    }
    
    /**
     * 创建加密货币配置
     * 注意：划转、充值、提现相关配置已迁移到 sys_config 表，使用配置管理系统进行管理
     */
    private FundTypeConfig createCryptoCurrency(String code, String name, String unit, 
            int sort, int precision, int displayDecimals) {
        FundTypeConfig config = new FundTypeConfig();
        config.setCode(code);
        config.setName(name);
        config.setDisplayName(name); // 显示名称默认与名称相同
        config.setCategory("crypto");
        config.setUnit(unit);
        config.setUnitPosition(0); // 默认单位符号在数字前
        config.setPrecision(precision);
        config.setDisplayDecimals(displayDecimals);
        config.setDisplayFormat(0); // 标准格式
        config.setUseThousandSeparator(1); // 使用千分位分隔符
        config.setThousandSeparatorStyle(0); // 逗号分隔符
        config.setDecimalSeparatorStyle(0); // 点作为小数分隔符
        config.setDisplayRoundingMode(0); // 四舍五入
        config.setCalculationRoundingMode(0); // 四舍五入
        config.setSort(sort);
        config.setStatus(1);
        config.setVisible(1); // 默认显示
        
        // 设置最小单位（根据币种类型）
        if ("BTC".equals(code)) {
            config.setMinUnitName("satoshi");
            config.setMinUnitRatio(new BigDecimal("100000000")); // 1 BTC = 100,000,000 satoshi
            config.setShowMinUnit(0); // 默认不显示最小单位
        } else if ("ETH".equals(code)) {
            config.setMinUnitName("wei");
            config.setMinUnitRatio(new BigDecimal("1000000000000000000")); // 1 ETH = 10^18 wei
            config.setShowMinUnit(0);
        }
        
        // 注意：划转、充值、提现配置已迁移到配置管理系统，不再在此处设置
        return config;
    }
    
    /**
     * 创建法币配置
     * 注意：划转、充值、提现相关配置已迁移到 sys_config 表，使用配置管理系统进行管理
     * rechargeMethods 和 withdrawMethods 参数保留用于未来可能的用途，但不会设置到实体中
     */
    private FundTypeConfig createFiatCurrency(String code, String name, String unit,
            int sort, int precision, int displayDecimals,
            String rechargeMethods, String withdrawMethods) {
        FundTypeConfig config = new FundTypeConfig();
        config.setCode(code);
        config.setName(name);
        config.setDisplayName(name); // 显示名称默认与名称相同
        config.setCategory("fiat");
        config.setUnit(unit);
        config.setUnitPosition(0); // 默认单位符号在数字前
        config.setPrecision(precision);
        config.setDisplayDecimals(displayDecimals);
        config.setDisplayFormat(0); // 标准格式
        config.setUseThousandSeparator(1); // 使用千分位分隔符
        config.setThousandSeparatorStyle(0); // 逗号分隔符
        config.setDecimalSeparatorStyle(0); // 点作为小数分隔符
        config.setDisplayRoundingMode(0); // 四舍五入
        config.setCalculationRoundingMode(0); // 四舍五入
        config.setSort(sort);
        config.setStatus(1);
        config.setVisible(1); // 默认显示
        
        // 注意：划转、充值、提现配置已迁移到配置管理系统，不再在此处设置
        // rechargeMethods 和 withdrawMethods 可以通过配置管理系统设置
        return config;
    }
    
    /**
     * 创建代币配置
     * 注意：划转、充值、提现相关配置已迁移到 sys_config 表，使用配置管理系统进行管理
     */
    private FundTypeConfig createToken(String code, String name, String unit,
            int sort, int precision, int displayDecimals) {
        FundTypeConfig config = new FundTypeConfig();
        config.setCode(code);
        config.setName(name);
        config.setDisplayName(name); // 显示名称默认与名称相同
        config.setCategory("token");
        config.setUnit(unit);
        config.setUnitPosition(0); // 默认单位符号在数字前
        config.setPrecision(precision);
        config.setDisplayDecimals(displayDecimals);
        config.setDisplayFormat(0); // 标准格式
        config.setUseThousandSeparator(1); // 使用千分位分隔符
        config.setThousandSeparatorStyle(0); // 逗号分隔符
        config.setDecimalSeparatorStyle(0); // 点作为小数分隔符
        config.setDisplayRoundingMode(0); // 四舍五入
        config.setCalculationRoundingMode(0); // 四舍五入
        config.setSort(sort);
        config.setStatus(1);
        config.setVisible(1); // 默认显示
        
        // 注意：划转、充值、提现配置已迁移到配置管理系统，不再在此处设置
        return config;
    }
}
