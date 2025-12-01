package org.co.service.fund.util;

import org.co.framework.dto.fund.FundRechargeConfig;
import org.co.framework.dto.fund.FundTransferConfig;
import org.co.framework.dto.fund.FundWithdrawConfig;
import org.co.framework.entity.FundTypeConfig;
import org.co.service.fund.config.FundConfigService;
import org.co.service.mapper.FundRechargeApplyMapper;
import org.co.service.mapper.FundWithdrawApplyMapper;
import org.co.service.mapper.FundTransferApplyMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * 资金限额检查工具类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Component
public class FundLimitChecker {
    
    @Autowired
    private FundRechargeApplyMapper fundRechargeApplyMapper;
    
    @Autowired
    private FundWithdrawApplyMapper fundWithdrawApplyMapper;
    
    @Autowired
    private FundTransferApplyMapper fundTransferApplyMapper;
    
    @Autowired
    private FundConfigService fundConfigService;
    
    /**
     * 检查充值限额
     * 
     * @param fundTypeConfig 资金类型配置（用于获取ID和code）
     * @param userId 用户ID
     * @param amount 充值金额
     * @return 错误信息，如果通过检查返回null
     */
    public String checkRechargeLimit(FundTypeConfig fundTypeConfig, Long userId, BigDecimal amount) {
        if (fundTypeConfig == null) {
            return "资金类型配置不存在";
        }
        
        // 从配置服务获取充值配置（如果不存在，会返回默认配置）
        FundRechargeConfig config = fundConfigService.getRechargeConfig(fundTypeConfig.getCode(), userId);
        
        // 检查是否启用
        if (config.getEnabled() != null && !config.getEnabled()) {
            return "充值功能已禁用";
        }
        
        // 检查单笔限额
        if (config.getMinAmount() != null && amount.compareTo(config.getMinAmount()) < 0) {
            return "充值金额不能小于" + config.getMinAmount();
        }
        if (config.getMaxAmount() != null && amount.compareTo(config.getMaxAmount()) > 0) {
            return "充值金额不能大于" + config.getMaxAmount();
        }
        
        // 检查每日限额
        if (config.getDailyLimit() != null && config.getDailyLimit().compareTo(BigDecimal.ZERO) > 0) {
            LocalDateTime todayStart = LocalDateTime.now().with(LocalTime.MIN);
            BigDecimal todayAmount = getTodayRechargeAmount(userId, fundTypeConfig.getId(), todayStart);
            if (todayAmount == null) {
                todayAmount = BigDecimal.ZERO;
            }
            if (todayAmount.add(amount).compareTo(config.getDailyLimit()) > 0) {
                return "超过每日充值限额" + config.getDailyLimit() + "，今日已充值" + todayAmount;
            }
        }
        
        // 检查每日次数限制
        if (config.getDailyCountLimit() != null && config.getDailyCountLimit() > 0) {
            LocalDateTime todayStart = LocalDateTime.now().with(LocalTime.MIN);
            int todayCount = getTodayRechargeCount(userId, fundTypeConfig.getId(), todayStart);
            if (todayCount >= config.getDailyCountLimit()) {
                return "超过每日充值次数限制" + config.getDailyCountLimit() + "次，今日已充值" + todayCount + "次";
            }
        }
        
        return null;
    }
    
    /**
     * 检查提现限额
     * 
     * @param fundTypeConfig 资金类型配置（用于获取ID和code）
     * @param userId 用户ID
     * @param amount 提现金额
     * @return 错误信息，如果通过检查返回null
     */
    public String checkWithdrawLimit(FundTypeConfig fundTypeConfig, Long userId, BigDecimal amount) {
        if (fundTypeConfig == null) {
            return "资金类型配置不存在";
        }
        
        // 从配置服务获取提现配置（如果不存在，会返回默认配置）
        FundWithdrawConfig config = fundConfigService.getWithdrawConfig(fundTypeConfig.getCode(), userId);
        
        // 检查是否启用
        if (config.getEnabled() != null && !config.getEnabled()) {
            return "提现功能已禁用";
        }
        
        // 检查单笔限额
        if (config.getMinAmount() != null && amount.compareTo(config.getMinAmount()) < 0) {
            return "提现金额不能小于" + config.getMinAmount();
        }
        if (config.getMaxAmount() != null && amount.compareTo(config.getMaxAmount()) > 0) {
            return "提现金额不能大于" + config.getMaxAmount();
        }
        
        // 检查每日限额
        if (config.getDailyLimit() != null && config.getDailyLimit().compareTo(BigDecimal.ZERO) > 0) {
            LocalDateTime todayStart = LocalDateTime.now().with(LocalTime.MIN);
            BigDecimal todayAmount = getTodayWithdrawAmount(userId, fundTypeConfig.getId(), todayStart);
            if (todayAmount == null) {
                todayAmount = BigDecimal.ZERO;
            }
            if (todayAmount.add(amount).compareTo(config.getDailyLimit()) > 0) {
                return "超过每日提现限额" + config.getDailyLimit() + "，今日已提现" + todayAmount;
            }
        }
        
        // 检查每日次数限制
        if (config.getDailyCountLimit() != null && config.getDailyCountLimit() > 0) {
            LocalDateTime todayStart = LocalDateTime.now().with(LocalTime.MIN);
            int todayCount = getTodayWithdrawCount(userId, fundTypeConfig.getId(), todayStart);
            if (todayCount >= config.getDailyCountLimit()) {
                return "超过每日提现次数限制" + config.getDailyCountLimit() + "次，今日已提现" + todayCount + "次";
            }
        }
        
        return null;
    }
    
    /**
     * 检查划转限额
     * 
     * @param fundTypeConfig 资金类型配置（用于获取ID和code）
     * @param userId 用户ID
     * @param amount 划转金额
     * @return 错误信息，如果通过检查返回null
     */
    public String checkTransferLimit(FundTypeConfig fundTypeConfig, Long userId, BigDecimal amount) {
        if (fundTypeConfig == null) {
            return "资金类型配置不存在";
        }
        
        // 从配置服务获取划转配置（如果不存在，会返回默认配置）
        FundTransferConfig config = fundConfigService.getTransferConfig(fundTypeConfig.getCode(), userId);
        
        // 检查是否启用
        if (config.getEnabled() != null && !config.getEnabled()) {
            return "划转功能已禁用";
        }
        
        // 检查单笔限额
        if (config.getMinAmount() != null && amount.compareTo(config.getMinAmount()) < 0) {
            return "划转金额不能小于" + config.getMinAmount();
        }
        if (config.getMaxAmount() != null && amount.compareTo(config.getMaxAmount()) > 0) {
            return "划转金额不能大于" + config.getMaxAmount();
        }
        
        // 检查每日限额
        if (config.getDailyLimit() != null && config.getDailyLimit().compareTo(BigDecimal.ZERO) > 0) {
            LocalDateTime todayStart = LocalDateTime.now().with(LocalTime.MIN);
            BigDecimal todayAmount = getTodayTransferAmount(userId, fundTypeConfig.getId(), todayStart);
            if (todayAmount == null) {
                todayAmount = BigDecimal.ZERO;
            }
            if (todayAmount.add(amount).compareTo(config.getDailyLimit()) > 0) {
                return "超过每日划转限额" + config.getDailyLimit() + "，今日已划转" + todayAmount;
            }
        }
        
        // 检查每日次数限制
        if (config.getDailyCountLimit() != null && config.getDailyCountLimit() > 0) {
            LocalDateTime todayStart = LocalDateTime.now().with(LocalTime.MIN);
            int todayCount = getTodayTransferCount(userId, fundTypeConfig.getId(), todayStart);
            if (todayCount >= config.getDailyCountLimit()) {
                return "超过每日划转次数限制" + config.getDailyCountLimit() + "次，今日已划转" + todayCount + "次";
            }
        }
        
        return null;
    }
    
    /**
     * 获取今日充值金额
     */
    private BigDecimal getTodayRechargeAmount(Long userId, Long fundTypeId, LocalDateTime todayStart) {
        List<org.co.framework.entity.FundRechargeApply> applies = fundRechargeApplyMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<org.co.framework.entity.FundRechargeApply>()
                .eq(org.co.framework.entity.FundRechargeApply::getUserId, userId)
                .eq(org.co.framework.entity.FundRechargeApply::getFundTypeId, fundTypeId)
                .eq(org.co.framework.entity.FundRechargeApply::getStatus, 1) // 只统计已通过的
                .ge(org.co.framework.entity.FundRechargeApply::getApplyTime, todayStart)
        );
        
        return applies.stream()
            .map(org.co.framework.entity.FundRechargeApply::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    /**
     * 获取今日充值次数
     */
    private int getTodayRechargeCount(Long userId, Long fundTypeId, LocalDateTime todayStart) {
        Long count = fundRechargeApplyMapper.selectCount(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<org.co.framework.entity.FundRechargeApply>()
                .eq(org.co.framework.entity.FundRechargeApply::getUserId, userId)
                .eq(org.co.framework.entity.FundRechargeApply::getFundTypeId, fundTypeId)
                .eq(org.co.framework.entity.FundRechargeApply::getStatus, 1) // 只统计已通过的
                .ge(org.co.framework.entity.FundRechargeApply::getApplyTime, todayStart)
        );
        return count != null ? count.intValue() : 0;
    }
    
    /**
     * 获取今日提现金额
     */
    private BigDecimal getTodayWithdrawAmount(Long userId, Long fundTypeId, LocalDateTime todayStart) {
        List<org.co.framework.entity.FundWithdrawApply> applies = fundWithdrawApplyMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<org.co.framework.entity.FundWithdrawApply>()
                .eq(org.co.framework.entity.FundWithdrawApply::getUserId, userId)
                .eq(org.co.framework.entity.FundWithdrawApply::getFundTypeId, fundTypeId)
                .eq(org.co.framework.entity.FundWithdrawApply::getStatus, 1) // 只统计已通过的
                .ge(org.co.framework.entity.FundWithdrawApply::getApplyTime, todayStart)
        );
        
        if (applies == null || applies.isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        return applies.stream()
            .map(org.co.framework.entity.FundWithdrawApply::getAmount)
            .filter(amount -> amount != null)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    /**
     * 获取今日提现次数
     */
    private int getTodayWithdrawCount(Long userId, Long fundTypeId, LocalDateTime todayStart) {
        Long count = fundWithdrawApplyMapper.selectCount(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<org.co.framework.entity.FundWithdrawApply>()
                .eq(org.co.framework.entity.FundWithdrawApply::getUserId, userId)
                .eq(org.co.framework.entity.FundWithdrawApply::getFundTypeId, fundTypeId)
                .eq(org.co.framework.entity.FundWithdrawApply::getStatus, 1) // 只统计已通过的
                .ge(org.co.framework.entity.FundWithdrawApply::getApplyTime, todayStart)
        );
        return count != null ? count.intValue() : 0;
    }
    
    /**
     * 获取今日划转金额
     */
    private BigDecimal getTodayTransferAmount(Long userId, Long fundTypeId, LocalDateTime todayStart) {
        List<org.co.framework.entity.FundTransferApply> applies = fundTransferApplyMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<org.co.framework.entity.FundTransferApply>()
                .eq(org.co.framework.entity.FundTransferApply::getUserId, userId)
                .eq(org.co.framework.entity.FundTransferApply::getFromFundTypeId, fundTypeId)
                .eq(org.co.framework.entity.FundTransferApply::getStatus, 1) // 只统计已通过的
                .ge(org.co.framework.entity.FundTransferApply::getApplyTime, todayStart)
        );
        
        if (applies == null || applies.isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        return applies.stream()
            .map(org.co.framework.entity.FundTransferApply::getFromAmount)
            .filter(amount -> amount != null)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    /**
     * 获取今日划转次数
     */
    private int getTodayTransferCount(Long userId, Long fundTypeId, LocalDateTime todayStart) {
        Long count = fundTransferApplyMapper.selectCount(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<org.co.framework.entity.FundTransferApply>()
                .eq(org.co.framework.entity.FundTransferApply::getUserId, userId)
                .eq(org.co.framework.entity.FundTransferApply::getFromFundTypeId, fundTypeId)
                .eq(org.co.framework.entity.FundTransferApply::getStatus, 1) // 只统计已通过的
                .ge(org.co.framework.entity.FundTransferApply::getApplyTime, todayStart)
        );
        return count != null ? count.intValue() : 0;
    }
}

