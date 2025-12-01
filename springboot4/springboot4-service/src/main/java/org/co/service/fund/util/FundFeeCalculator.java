package org.co.service.fund.util;

import org.co.framework.dto.fund.FundRechargeConfig;
import org.co.framework.dto.fund.FundTransferConfig;
import org.co.framework.dto.fund.FundWithdrawConfig;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 资金手续费计算工具类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public class FundFeeCalculator {
    
    /**
     * 计算充值手续费
     * 
     * @param config 充值配置
     * @param amount 充值金额
     * @return 手续费金额
     */
    public static BigDecimal calculateRechargeFee(FundRechargeConfig config, BigDecimal amount) {
        if (config == null || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        
        if (config.getFeeType() == null) {
            return BigDecimal.ZERO;
        }
        
        Integer feeType = config.getFeeType();
        if (feeType == 0) {
            // 无手续费
            return BigDecimal.ZERO;
        } else if (feeType == 1) {
            // 固定金额
            return config.getFeeAmount() != null && config.getFeeAmount().compareTo(BigDecimal.ZERO) > 0 
                ? config.getFeeAmount() : BigDecimal.ZERO;
        } else if (feeType == 2) {
            // 百分比
            if (config.getFeeRate() == null || config.getFeeRate().compareTo(BigDecimal.ZERO) <= 0) {
                return BigDecimal.ZERO;
            }
            return amount.multiply(config.getFeeRate()).setScale(8, RoundingMode.HALF_UP);
        }
        
        return BigDecimal.ZERO;
    }
    
    /**
     * 计算提现手续费
     * 
     * @param config 提现配置
     * @param amount 提现金额
     * @return 手续费金额
     */
    public static BigDecimal calculateWithdrawFee(FundWithdrawConfig config, BigDecimal amount) {
        if (config == null || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        
        if (config.getFeeType() == null) {
            return BigDecimal.ZERO;
        }
        
        Integer feeType = config.getFeeType();
        if (feeType == 0) {
            // 无手续费
            return BigDecimal.ZERO;
        } else if (feeType == 1) {
            // 固定金额
            return config.getFeeAmount() != null && config.getFeeAmount().compareTo(BigDecimal.ZERO) > 0 
                ? config.getFeeAmount() : BigDecimal.ZERO;
        } else if (feeType == 2) {
            // 百分比
            if (config.getFeeRate() == null || config.getFeeRate().compareTo(BigDecimal.ZERO) <= 0) {
                return BigDecimal.ZERO;
            }
            return amount.multiply(config.getFeeRate()).setScale(8, RoundingMode.HALF_UP);
        }
        
        return BigDecimal.ZERO;
    }
    
    /**
     * 计算划转手续费
     * 
     * @param config 划转配置
     * @param amount 划转金额
     * @return 手续费金额
     */
    public static BigDecimal calculateTransferFee(FundTransferConfig config, BigDecimal amount) {
        if (config == null || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        
        if (config.getFeeType() == null) {
            return BigDecimal.ZERO;
        }
        
        Integer feeType = config.getFeeType();
        if (feeType == 0) {
            // 无手续费
            return BigDecimal.ZERO;
        } else if (feeType == 1) {
            // 固定金额
            return config.getFeeAmount() != null && config.getFeeAmount().compareTo(BigDecimal.ZERO) > 0 
                ? config.getFeeAmount() : BigDecimal.ZERO;
        } else if (feeType == 2) {
            // 百分比
            if (config.getFeeRate() == null || config.getFeeRate().compareTo(BigDecimal.ZERO) <= 0) {
                return BigDecimal.ZERO;
            }
            return amount.multiply(config.getFeeRate()).setScale(8, RoundingMode.HALF_UP);
        }
        
        return BigDecimal.ZERO;
    }
}

