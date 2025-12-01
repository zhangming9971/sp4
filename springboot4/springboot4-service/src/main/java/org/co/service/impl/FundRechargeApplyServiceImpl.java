package org.co.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.co.framework.dto.FundOperationRequest;
import org.co.framework.entity.FundRechargeApply;
import org.co.framework.entity.FundTypeConfig;
import org.co.framework.pojo.PageParam;
import org.co.framework.pojo.PageResult;
import org.co.framework.dto.fund.FundRechargeConfig;
import org.co.service.FundOperationService;
import org.co.service.FundRechargeApplyService;
import org.co.service.FundTypeConfigService;
import org.co.service.UserFundAccountService;
import org.co.service.fund.config.FundConfigService;
import org.co.service.fund.util.FundFeeCalculator;
import org.co.service.fund.util.FundLimitChecker;
import org.co.service.fund.util.FundMethodValidator;
import org.co.service.mapper.FundRechargeApplyMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 充值申请服务实现类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class FundRechargeApplyServiceImpl extends ServiceImpl<FundRechargeApplyMapper, FundRechargeApply> implements FundRechargeApplyService {
    
    @Autowired
    private FundRechargeApplyMapper fundRechargeApplyMapper;
    
    @Autowired
    private FundTypeConfigService fundTypeConfigService;
    
    @Autowired
    private UserFundAccountService userFundAccountService;
    
    @Autowired
    private FundLimitChecker fundLimitChecker;
    
    @Autowired
    private FundMethodValidator fundMethodValidator;
    
    @Autowired
    private FundOperationService fundOperationService;
    
    @Autowired
    private FundConfigService fundConfigService;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public FundRechargeApply applyRecharge(Long userId, Long fundTypeId, BigDecimal amount, String paymentMethod, String paymentProof) {
        // 检查资金类型配置
        FundTypeConfig fundTypeConfig = fundTypeConfigService.getById(fundTypeId);
        if (fundTypeConfig == null) {
            throw new IllegalArgumentException("资金类型不存在");
        }
        
        // 从配置服务获取充值配置（如果不存在，会返回默认配置）
        FundRechargeConfig config = fundConfigService.getRechargeConfig(fundTypeConfig.getCode(), userId);
        
        // 检查是否启用
        if (config.getEnabled() != null && !config.getEnabled()) {
            throw new RuntimeException("该资金类型不允许充值");
        }
        
        // 检查限额（包含单笔、每日限额、每日次数）
        String limitError = fundLimitChecker.checkRechargeLimit(fundTypeConfig, userId, amount);
        if (limitError != null) {
            throw new IllegalArgumentException(limitError);
        }
        
        // 验证支付方式
        if (paymentMethod != null && !paymentMethod.isEmpty()) {
            if (!fundMethodValidator.isPaymentMethodSupported(config, paymentMethod)) {
                java.util.List<String> supportedMethods = fundMethodValidator.getSupportedRechargeMethods(config);
                String errorMsg = "不支持的支付方式：" + paymentMethod;
                if (supportedMethods != null && !supportedMethods.isEmpty()) {
                    errorMsg += "，支持的充值方式：" + String.join("、", supportedMethods);
                }
                throw new IllegalArgumentException(errorMsg);
            }
        }
        
        // 创建充值申请
        FundRechargeApply apply = new FundRechargeApply();
        apply.setApplyNo(generateApplyNo("RC"));
        apply.setUserId(userId);
        apply.setFundTypeId(fundTypeId);
        apply.setAmount(amount);
        apply.setPaymentMethod(paymentMethod);
        apply.setPaymentProof(paymentProof);
        apply.setStatus(0); // 待审核
        apply.setApplyTime(LocalDateTime.now());
        
        baseMapper.insert(apply);
        
        // 如果不需要审核，直接执行充值
        if (config.getRequireAudit() == null || !config.getRequireAudit()) {
            approveRecharge(apply.getId());
        }
        
        return apply;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditRecharge(Long applyId, Long auditorId, boolean approved, String auditRemark) {
        FundRechargeApply apply = baseMapper.selectById(applyId);
        if (apply == null) {
            throw new IllegalArgumentException("充值申请不存在");
        }
        
        if (apply.getStatus() != 0) {
            throw new RuntimeException("该申请已审核");
        }
        
        apply.setStatus(approved ? 1 : 2);
        apply.setAuditorId(auditorId);
        apply.setAuditTime(LocalDateTime.now());
        apply.setAuditRemark(auditRemark);
        
        baseMapper.updateById(apply);
        
        // 如果通过审核，执行充值
        if (approved) {
            approveRecharge(applyId);
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveRecharge(Long applyId) {
        FundRechargeApply apply = baseMapper.selectById(applyId);
        if (apply == null) {
            throw new IllegalArgumentException("充值申请不存在");
        }
        
        if (apply.getStatus() == 1) {
            // 已经执行过充值，避免重复
            return;
        }
        
        // 使用统一资金操作服务执行充值
        FundOperationRequest request = new FundOperationRequest();
        request.setOperationType("recharge");
        request.setUserId(apply.getUserId());
        request.setFundTypeId(apply.getFundTypeId());
        request.setAmount(apply.getAmount());
        request.setBusinessId(apply.getApplyNo());
        request.setApplyId(apply.getId());
        request.setPaymentMethod(apply.getPaymentMethod());
        request.setDescription("充值申请通过");
        
        fundOperationService.executeOperation(request);
        
        // 更新状态
        apply.setStatus(1);
        baseMapper.updateById(apply);
    }
    
    @Override
    public PageResult<FundRechargeApply> pageRechargeApply(PageParam pageParam, Map<String, Object> conditions) {
        LambdaQueryWrapper<FundRechargeApply> wrapper = new LambdaQueryWrapper<>();
        
        if (conditions != null) {
            if (conditions.containsKey("userId")) {
                wrapper.eq(FundRechargeApply::getUserId, conditions.get("userId"));
            }
            if (conditions.containsKey("fundTypeId")) {
                wrapper.eq(FundRechargeApply::getFundTypeId, conditions.get("fundTypeId"));
            }
            if (conditions.containsKey("status")) {
                wrapper.eq(FundRechargeApply::getStatus, conditions.get("status"));
            }
            if (conditions.containsKey("startTime")) {
                wrapper.ge(FundRechargeApply::getApplyTime, conditions.get("startTime"));
            }
            if (conditions.containsKey("endTime")) {
                wrapper.le(FundRechargeApply::getApplyTime, conditions.get("endTime"));
            }
        }
        
        wrapper.orderByDesc(FundRechargeApply::getApplyTime);
        
        if (pageParam.isPageSizeNone()) {
            return new PageResult<>(baseMapper.selectList(wrapper), (long) baseMapper.selectCount(wrapper));
        }
        
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<FundRechargeApply> page = 
            new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(
                pageParam.getPageNo(), pageParam.getPageSize());
        
        baseMapper.selectPage(page, wrapper);
        
        return new PageResult<>(page.getRecords(), page.getTotal());
    }
    
    @Override
    public Map<String, Object> getRechargeStatistics(Map<String, Object> conditions) {
        LambdaQueryWrapper<FundRechargeApply> wrapper = new LambdaQueryWrapper<>();
        
        if (conditions != null) {
            if (conditions.containsKey("userId")) {
                wrapper.eq(FundRechargeApply::getUserId, conditions.get("userId"));
            }
            if (conditions.containsKey("fundTypeId")) {
                wrapper.eq(FundRechargeApply::getFundTypeId, conditions.get("fundTypeId"));
            }
            if (conditions.containsKey("startTime")) {
                wrapper.ge(FundRechargeApply::getApplyTime, conditions.get("startTime"));
            }
            if (conditions.containsKey("endTime")) {
                wrapper.le(FundRechargeApply::getApplyTime, conditions.get("endTime"));
            }
        }
        
        // 只统计已通过的申请
        wrapper.eq(FundRechargeApply::getStatus, 1);
        
        // 查询所有已通过的申请
        java.util.List<FundRechargeApply> applies = baseMapper.selectList(wrapper);
        
        // 计算统计信息
        Map<String, Object> statistics = new HashMap<>();
        BigDecimal totalAmount = applies.stream()
            .map(FundRechargeApply::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        statistics.put("totalAmount", totalAmount);
        statistics.put("totalCount", applies.size());
        
        // 今日统计
        LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        long todayCount = applies.stream()
            .filter(a -> a.getApplyTime() != null && a.getApplyTime().isAfter(todayStart))
            .count();
        BigDecimal todayAmount = applies.stream()
            .filter(a -> a.getApplyTime() != null && a.getApplyTime().isAfter(todayStart))
            .map(FundRechargeApply::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        statistics.put("todayCount", todayCount);
        statistics.put("todayAmount", todayAmount);
        
        // 本月统计
        LocalDateTime monthStart = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
        long monthCount = applies.stream()
            .filter(a -> a.getApplyTime() != null && a.getApplyTime().isAfter(monthStart))
            .count();
        BigDecimal monthAmount = applies.stream()
            .filter(a -> a.getApplyTime() != null && a.getApplyTime().isAfter(monthStart))
            .map(FundRechargeApply::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        statistics.put("monthCount", monthCount);
        statistics.put("monthAmount", monthAmount);
        
        return statistics;
    }
    
    /**
     * 生成申请编号
     */
    private String generateApplyNo(String prefix) {
        return prefix + System.currentTimeMillis() + String.format("%04d", (int)(Math.random() * 10000));
    }
}

