package org.co.controller.admin;

import org.co.common.dto.BaseResponse;
import org.co.framework.annotation.RequiresPermission;
import org.co.framework.dto.fund.FundRechargeConfig;
import org.co.framework.dto.fund.FundTransferConfig;
import org.co.framework.dto.fund.FundWithdrawConfig;
import org.co.framework.enums.ConfigCategory;
import org.co.framework.pojo.PageParam;
import org.co.framework.pojo.PageResult;
import org.co.framework.entity.SysConfig;
import org.co.service.fund.config.FundConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 资金配置管理控制器（简化版，使用枚举）
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/admin/fund/config")
public class FundConfigController {
    
    @Autowired
    private FundConfigService fundConfigService;
    
    /**
     * 获取配置（通用方法）
     * category: transfer/recharge/withdraw
     * scope: global/{fundTypeCode}/user/{userId}
     */
    @GetMapping("/{category}/{scope}")
    @RequiresPermission("fund:config:query")
    public BaseResponse<Object> getConfig(
            @PathVariable String category,
            @PathVariable String scope) {
        ConfigCategory configCategory = ConfigCategory.getByCode(category);
        if (configCategory == null) {
            return BaseResponse.error(400, "无效的配置分类: " + category);
        }
        
        // 解析scope
        String fundTypeCode = null;
        Long userId = null;
        
        if ("global".equals(scope)) {
            fundTypeCode = "global";
        } else if (scope.startsWith("user.")) {
            String userIdStr = scope.substring(5);
            try {
                userId = Long.parseLong(userIdStr);
            } catch (NumberFormatException e) {
                return BaseResponse.error(400, "无效的用户ID: " + userIdStr);
            }
        } else {
            fundTypeCode = scope;
        }
        
        // 根据分类返回对应的配置类型
        Object config;
        if (configCategory == ConfigCategory.TRANSFER) {
            config = fundConfigService.getTransferConfig(fundTypeCode, userId);
        } else if (configCategory == ConfigCategory.RECHARGE) {
            config = fundConfigService.getRechargeConfig(fundTypeCode, userId);
        } else if (configCategory == ConfigCategory.WITHDRAW) {
            config = fundConfigService.getWithdrawConfig(fundTypeCode, userId);
        } else {
            return BaseResponse.error(400, "不支持的配置分类: " + category);
        }
        
        return BaseResponse.success(config);
    }
    
    /**
     * 设置配置（通用方法）
     */
    @PutMapping("/{category}/{scope}")
    @RequiresPermission("fund:config:edit")
    public BaseResponse<Boolean> setConfig(
            @PathVariable String category,
            @PathVariable String scope,
            @RequestBody Object config) {
        ConfigCategory configCategory = ConfigCategory.getByCode(category);
        if (configCategory == null) {
            return BaseResponse.error(400, "无效的配置分类: " + category);
        }
        
        // 解析scope
        String fundTypeCode = null;
        Long userId = null;
        
        if ("global".equals(scope)) {
            fundTypeCode = "global";
        } else if (scope.startsWith("user.")) {
            String userIdStr = scope.substring(5);
            try {
                userId = Long.parseLong(userIdStr);
            } catch (NumberFormatException e) {
                return BaseResponse.error(400, "无效的用户ID: " + userIdStr);
            }
        } else {
            fundTypeCode = scope;
        }
        
        // 根据分类和scope设置配置
        boolean success;
        if (userId != null) {
            // 用户配置
            if (configCategory == ConfigCategory.TRANSFER) {
                success = fundConfigService.setUserConfig(ConfigCategory.TRANSFER, userId, 
                    convertToConfig(config, FundTransferConfig.class));
            } else if (configCategory == ConfigCategory.RECHARGE) {
                success = fundConfigService.setUserConfig(ConfigCategory.RECHARGE, userId, 
                    convertToConfig(config, FundRechargeConfig.class));
            } else if (configCategory == ConfigCategory.WITHDRAW) {
                success = fundConfigService.setUserConfig(ConfigCategory.WITHDRAW, userId, 
                    convertToConfig(config, FundWithdrawConfig.class));
            } else {
                return BaseResponse.error(400, "不支持的配置分类: " + category);
            }
        } else {
            // 币种配置或全局配置
            if (configCategory == ConfigCategory.TRANSFER) {
                success = fundConfigService.setTransferConfig(fundTypeCode, 
                    convertToConfig(config, FundTransferConfig.class));
            } else if (configCategory == ConfigCategory.RECHARGE) {
                success = fundConfigService.setRechargeConfig(fundTypeCode, 
                    convertToConfig(config, FundRechargeConfig.class));
            } else if (configCategory == ConfigCategory.WITHDRAW) {
                success = fundConfigService.setWithdrawConfig(fundTypeCode, 
                    convertToConfig(config, FundWithdrawConfig.class));
            } else {
                return BaseResponse.error(400, "不支持的配置分类: " + category);
            }
        }
        
        return BaseResponse.success(success);
    }
    
    /**
     * 获取配置列表（支持按分类筛选）
     */
    @GetMapping("/list")
    @RequiresPermission("fund:config:query")
    public BaseResponse<PageResult<SysConfig>> getConfigList(
            PageParam pageParam,
            @RequestParam(required = false) String category) {
        ConfigCategory configCategory = category != null ? ConfigCategory.getByCode(category) : null;
        
        if (configCategory != null) {
            PageResult<SysConfig> result = fundConfigService.getConfigsByCategory(configCategory, pageParam);
            return BaseResponse.success(result);
        } else {
            // 返回所有资金配置（需要实现）
            return BaseResponse.error(400, "请指定配置分类");
        }
    }
    
    /**
     * 转换配置对象
     */
    @SuppressWarnings("unchecked")
    private <T> T convertToConfig(Object obj, Class<T> clazz) {
        if (obj == null) {
            return null;
        }
        if (clazz.isInstance(obj)) {
            return (T) obj;
        }
        // 使用Jackson转换
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            return mapper.convertValue(obj, clazz);
        } catch (Exception e) {
            throw new IllegalArgumentException("配置对象转换失败: " + e.getMessage(), e);
        }
    }
}

