package org.co.service.fund.config;

import org.co.framework.dto.fund.FundRechargeConfig;
import org.co.framework.dto.fund.FundTransferConfig;
import org.co.framework.dto.fund.FundWithdrawConfig;
import org.co.framework.enums.ConfigCategory;
import org.co.framework.enums.ConfigModule;
import org.co.framework.pojo.PageParam;
import org.co.framework.pojo.PageResult;
import org.co.framework.entity.SysConfig;
import org.co.service.config.ConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 资金配置服务（应用层，简化版）
 * 使用枚举和通用方法，避免为每个配置类型定义单独的方法
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class FundConfigService {
    
    private static final ConfigModule FUND_MODULE = ConfigModule.FUND;
    
    @Autowired
    private ConfigService configService;
    
    /**
     * 获取配置（通用方法）
     * 
     * @param category 配置分类
     * @param fundTypeCode 币种代码（如BTC、USDT），如果为null或"global"则获取全局配置
     * @param userId 用户ID（可选）
     * @param clazz 配置类型
     * @param <T> 泛型类型
     * @return 配置对象
     */
    public <T> T getConfig(ConfigCategory category, String fundTypeCode, Long userId, Class<T> clazz) {
        String scope = (fundTypeCode == null || fundTypeCode.isEmpty() || "global".equals(fundTypeCode)) 
            ? "global" : fundTypeCode;
        return configService.getConfigHierarchy(FUND_MODULE, category, scope, userId, clazz, null);
    }
    
    /**
     * 设置币种配置
     * 
     * @param category 配置分类
     * @param fundTypeCode 币种代码
     * @param config 配置对象
     * @param <T> 泛型类型
     * @return 是否成功
     */
    public <T> boolean setConfig(ConfigCategory category, String fundTypeCode, T config) {
        String configKey = FUND_MODULE.getCode() + "." + category.getCode() + "." + fundTypeCode;
        String configGroup = FUND_MODULE.getCode() + "." + category.getCode();
        String name = category.getName() + " - " + fundTypeCode;
        return configService.setConfig(configKey, config, configGroup, name);
    }
    
    /**
     * 设置用户配置
     * 
     * @param category 配置分类
     * @param userId 用户ID
     * @param config 配置对象
     * @param <T> 泛型类型
     * @return 是否成功
     */
    public <T> boolean setUserConfig(ConfigCategory category, Long userId, T config) {
        String configKey = FUND_MODULE.getCode() + "." + category.getCode() + ".user." + userId;
        String configGroup = FUND_MODULE.getCode() + "." + category.getCode();
        String name = category.getName() + " - 用户" + userId;
        return configService.setConfig(configKey, config, configGroup, name);
    }
    
    /**
     * 设置全局配置
     * 
     * @param category 配置分类
     * @param config 配置对象
     * @param <T> 泛型类型
     * @return 是否成功
     */
    public <T> boolean setGlobalConfig(ConfigCategory category, T config) {
        return setConfig(category, "global", config);
    }
    
    /**
     * 获取分类下的所有配置
     * 
     * @param category 配置分类
     * @param pageParam 分页参数
     * @return 配置列表
     */
    public PageResult<SysConfig> getConfigsByCategory(ConfigCategory category, PageParam pageParam) {
        return configService.getConfigsByCategory(FUND_MODULE, category, pageParam);
    }
    
    // ========== 便捷方法（可选，提供类型安全） ==========
    
    /**
     * 获取划转配置（如果不存在，返回默认配置）
     */
    public FundTransferConfig getTransferConfig(String fundTypeCode, Long userId) {
        FundTransferConfig config = getConfig(ConfigCategory.TRANSFER, fundTypeCode, userId, FundTransferConfig.class);
        if (config == null) {
            config = new FundTransferConfig();
            config.setEnabled(true);
            config.setRequireAudit(false);
            config.setFeeType(0);
        }
        return config;
    }
    
    /**
     * 获取充值配置（如果不存在，返回默认配置）
     */
    public FundRechargeConfig getRechargeConfig(String fundTypeCode, Long userId) {
        FundRechargeConfig config = getConfig(ConfigCategory.RECHARGE, fundTypeCode, userId, FundRechargeConfig.class);
        if (config == null) {
            config = new FundRechargeConfig();
            config.setEnabled(true);
            config.setRequireAudit(true);
            config.setFeeType(0);
        }
        return config;
    }
    
    /**
     * 获取提现配置（如果不存在，返回默认配置）
     */
    public FundWithdrawConfig getWithdrawConfig(String fundTypeCode, Long userId) {
        FundWithdrawConfig config = getConfig(ConfigCategory.WITHDRAW, fundTypeCode, userId, FundWithdrawConfig.class);
        if (config == null) {
            config = new FundWithdrawConfig();
            config.setEnabled(true);
            config.setRequireAudit(true);
            config.setFeeType(0);
        }
        return config;
    }
    
    /**
     * 设置划转配置
     */
    public boolean setTransferConfig(String fundTypeCode, FundTransferConfig config) {
        return setConfig(ConfigCategory.TRANSFER, fundTypeCode, config);
    }
    
    /**
     * 设置充值配置
     */
    public boolean setRechargeConfig(String fundTypeCode, FundRechargeConfig config) {
        return setConfig(ConfigCategory.RECHARGE, fundTypeCode, config);
    }
    
    /**
     * 设置提现配置
     */
    public boolean setWithdrawConfig(String fundTypeCode, FundWithdrawConfig config) {
        return setConfig(ConfigCategory.WITHDRAW, fundTypeCode, config);
    }
}

