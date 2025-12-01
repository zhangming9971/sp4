package org.co.controller.admin;

import org.co.common.dto.BaseResponse;
import org.co.framework.annotation.RequiresPermission;
import org.co.framework.dto.fund.FundRechargeConfig;
import org.co.framework.dto.fund.FundTransferConfig;
import org.co.framework.dto.fund.FundWithdrawConfig;
import org.co.framework.entity.FundTypeConfig;
import org.co.service.FundTypeConfigService;
import org.co.service.fund.config.FundConfigService;
import org.co.service.fund.util.FundFeeCalculator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * 资金手续费计算控制器
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/admin/fund/fee")
public class FundFeeController {
    
    @Autowired
    private FundTypeConfigService fundTypeConfigService;
    
    @Autowired
    private FundConfigService fundConfigService;
    
    /**
     * 计算充值手续费
     */
    @PostMapping("/calculate-recharge")
    public BaseResponse<Map<String, Object>> calculateRechargeFee(@RequestBody Map<String, Object> request) {
        Long fundTypeId = Long.valueOf(request.get("fundTypeId").toString());
        BigDecimal amount = new BigDecimal(request.get("amount").toString());
        Long userId = request.get("userId") != null ? Long.valueOf(request.get("userId").toString()) : null;
        
        FundTypeConfig fundTypeConfig = fundTypeConfigService.getById(fundTypeId);
        if (fundTypeConfig == null) {
            throw new IllegalArgumentException("资金类型配置不存在");
        }
        
        // 从配置服务获取充值配置（如果不存在，返回默认配置）
        FundRechargeConfig config = fundConfigService.getRechargeConfig(fundTypeConfig.getCode(), userId);
        if (config == null) {
            // 返回默认配置
            config = new FundRechargeConfig();
            config.setEnabled(true);
            config.setRequireAudit(false);
            config.setFeeType(0); // 无手续费
        }
        
        BigDecimal fee = FundFeeCalculator.calculateRechargeFee(config, amount);
        BigDecimal actualAmount = amount.subtract(fee);
        
        Map<String, Object> result = new HashMap<>();
        result.put("fee", fee);
        result.put("amount", amount);
        result.put("actualAmount", actualAmount);
        result.put("feeType", config.getFeeType());
        result.put("feeAmount", config.getFeeAmount());
        result.put("feeRate", config.getFeeRate());
        
        return BaseResponse.success(result);
    }
    
    /**
     * 计算提现手续费
     */
    @PostMapping("/calculate-withdraw")
    public BaseResponse<Map<String, Object>> calculateWithdrawFee(@RequestBody Map<String, Object> request) {
        Long fundTypeId = Long.valueOf(request.get("fundTypeId").toString());
        BigDecimal amount = new BigDecimal(request.get("amount").toString());
        Long userId = request.get("userId") != null ? Long.valueOf(request.get("userId").toString()) : null;
        
        FundTypeConfig fundTypeConfig = fundTypeConfigService.getById(fundTypeId);
        if (fundTypeConfig == null) {
            throw new IllegalArgumentException("资金类型配置不存在");
        }
        
        // 从配置服务获取提现配置（如果不存在，返回默认配置）
        FundWithdrawConfig config = fundConfigService.getWithdrawConfig(fundTypeConfig.getCode(), userId);
        if (config == null) {
            // 返回默认配置
            config = new FundWithdrawConfig();
            config.setEnabled(true);
            config.setRequireAudit(true);
            config.setFeeType(0); // 无手续费
        }
        
        BigDecimal fee = FundFeeCalculator.calculateWithdrawFee(config, amount);
        BigDecimal totalAmount = amount.add(fee);
        
        Map<String, Object> result = new HashMap<>();
        result.put("fee", fee);
        result.put("amount", amount);
        result.put("totalAmount", totalAmount);
        result.put("feeType", config.getFeeType());
        result.put("feeAmount", config.getFeeAmount());
        result.put("feeRate", config.getFeeRate());
        
        return BaseResponse.success(result);
    }
    
    /**
     * 计算划转手续费
     */
    @PostMapping("/calculate-transfer")
    public BaseResponse<Map<String, Object>> calculateTransferFee(@RequestBody Map<String, Object> request) {
        Long fundTypeId = Long.valueOf(request.get("fundTypeId").toString());
        BigDecimal amount = new BigDecimal(request.get("amount").toString());
        Long userId = request.get("userId") != null ? Long.valueOf(request.get("userId").toString()) : null;
        
        FundTypeConfig fundTypeConfig = fundTypeConfigService.getById(fundTypeId);
        if (fundTypeConfig == null) {
            throw new IllegalArgumentException("资金类型配置不存在");
        }
        
        // 从配置服务获取划转配置（如果不存在，返回默认配置）
        FundTransferConfig config = fundConfigService.getTransferConfig(fundTypeConfig.getCode(), userId);
        if (config == null) {
            // 返回默认配置
            config = new FundTransferConfig();
            config.setEnabled(true);
            config.setRequireAudit(false);
            config.setFeeType(0); // 无手续费
        }
        
        BigDecimal fee = FundFeeCalculator.calculateTransferFee(config, amount);
        BigDecimal actualAmount = amount.subtract(fee);
        
        Map<String, Object> result = new HashMap<>();
        result.put("fee", fee);
        result.put("amount", amount);
        result.put("actualAmount", actualAmount);
        result.put("feeType", config.getFeeType());
        result.put("feeAmount", config.getFeeAmount());
        result.put("feeRate", config.getFeeRate());
        
        return BaseResponse.success(result);
    }
}

