package org.co.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.co.framework.dto.FundOperationRequest;
import org.co.framework.entity.FundTypeConfig;
import org.co.framework.entity.FundWithdrawApply;
import org.co.framework.pojo.PageParam;
import org.co.framework.pojo.PageResult;
import org.co.framework.dto.fund.FundWithdrawConfig;
import org.co.service.FundOperationService;
import org.co.service.FundTypeConfigService;
import org.co.service.FundWithdrawApplyService;
import org.co.service.UserFundAccountService;
import org.co.service.fund.config.FundConfigService;
import org.co.service.fund.util.FundFeeCalculator;
import org.co.service.fund.util.FundLimitChecker;
import org.co.service.fund.util.FundMethodValidator;
import org.co.service.mapper.FundWithdrawApplyMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 提现申请服务实现类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class FundWithdrawApplyServiceImpl extends ServiceImpl<FundWithdrawApplyMapper, FundWithdrawApply> implements FundWithdrawApplyService {
    
    @Autowired
    private FundWithdrawApplyMapper fundWithdrawApplyMapper;
    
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
    public FundWithdrawApply applyWithdraw(Long userId, Long fundTypeId, BigDecimal amount, String withdrawMethod, String withdrawAccount) {
        // 检查资金类型配置
        FundTypeConfig fundTypeConfig = fundTypeConfigService.getById(fundTypeId);
        if (fundTypeConfig == null) {
            throw new IllegalArgumentException("资金类型不存在");
        }
        
        // 从配置服务获取提现配置（如果不存在，会返回默认配置）
        FundWithdrawConfig config = fundConfigService.getWithdrawConfig(fundTypeConfig.getCode(), userId);
        
        // 检查是否启用
        if (config.getEnabled() != null && !config.getEnabled()) {
            throw new RuntimeException("该资金类型不允许提现");
        }
        
        // 检查限额（包含单笔、每日限额、每日次数）
        String limitError = fundLimitChecker.checkWithdrawLimit(fundTypeConfig, userId, amount);
        if (limitError != null) {
            throw new IllegalArgumentException(limitError);
        }
        
        // 验证提现方式
        if (withdrawMethod != null && !withdrawMethod.isEmpty()) {
            if (!fundMethodValidator.isWithdrawMethodSupported(config, withdrawMethod)) {
                List<String> supportedMethods = fundMethodValidator.getSupportedWithdrawMethods(config);
                String errorMsg = "不支持的提现方式：" + withdrawMethod;
                if (supportedMethods != null && !supportedMethods.isEmpty()) {
                    errorMsg += "，支持的提现方式：" + String.join("、", supportedMethods);
                }
                throw new IllegalArgumentException(errorMsg);
            }
        }
        
        // 计算手续费
        BigDecimal fee = FundFeeCalculator.calculateWithdrawFee(config, amount);
        BigDecimal totalAmount = amount.add(fee); // 用户需要扣除的总额（提现金额+手续费）
        
        // 检查可用资金是否充足（需要包含手续费）
        var account = userFundAccountService.getOrCreateAccount(userId, fundTypeId);
        if (account.getAvailableAmount().compareTo(totalAmount) < 0) {
            throw new RuntimeException("可用资金不足，需要" + totalAmount + "（含手续费" + fee + "）");
        }
        
        // 创建提现申请
        FundWithdrawApply apply = new FundWithdrawApply();
        apply.setApplyNo(generateApplyNo("WD"));
        apply.setUserId(userId);
        apply.setFundTypeId(fundTypeId);
        apply.setAmount(amount);
        apply.setWithdrawMethod(withdrawMethod);
        apply.setWithdrawAccount(withdrawAccount);
        apply.setStatus(0); // 待审核
        apply.setApplyTime(LocalDateTime.now());
        
        baseMapper.insert(apply);
        
        // 如果不需要审核，直接执行提现
        if (config.getRequireAudit() == null || !config.getRequireAudit()) {
            approveWithdraw(apply.getId());
        }
        
        return apply;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditWithdraw(Long applyId, Long auditorId, boolean approved, String auditRemark) {
        FundWithdrawApply apply = baseMapper.selectById(applyId);
        if (apply == null) {
            throw new IllegalArgumentException("提现申请不存在");
        }
        
        if (apply.getStatus() != 0) {
            throw new RuntimeException("该申请已审核");
        }
        
        apply.setStatus(approved ? 1 : 2);
        apply.setAuditorId(auditorId);
        apply.setAuditTime(LocalDateTime.now());
        apply.setAuditRemark(auditRemark);
        
        baseMapper.updateById(apply);
        
        // 如果通过审核，执行提现
        if (approved) {
            approveWithdraw(applyId);
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveWithdraw(Long applyId) {
        FundWithdrawApply apply = baseMapper.selectById(applyId);
        if (apply == null) {
            throw new IllegalArgumentException("提现申请不存在");
        }
        
        if (apply.getStatus() == 1) {
            // 已经执行过提现，避免重复
            return;
        }
        
        // 使用统一资金操作服务执行提现
        FundOperationRequest request = new FundOperationRequest();
        request.setOperationType("withdraw");
        request.setUserId(apply.getUserId());
        request.setFundTypeId(apply.getFundTypeId());
        request.setAmount(apply.getAmount());
        request.setBusinessId(apply.getApplyNo());
        request.setApplyId(apply.getId());
        request.setWithdrawMethod(apply.getWithdrawMethod());
        request.setDescription("提现申请通过");
        
        fundOperationService.executeOperation(request);
        
        // 更新状态
        apply.setStatus(1);
        baseMapper.updateById(apply);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeWithdraw(Long applyId) {
        FundWithdrawApply apply = baseMapper.selectById(applyId);
        if (apply == null) {
            throw new IllegalArgumentException("提现申请不存在");
        }
        
        if (apply.getStatus() != 1) {
            throw new RuntimeException("只有已通过的申请才能标记为已完成");
        }
        
        apply.setStatus(3); // 已完成
        apply.setCompleteTime(LocalDateTime.now());
        baseMapper.updateById(apply);
    }
    
    @Override
    public PageResult<FundWithdrawApply> pageWithdrawApply(PageParam pageParam, Map<String, Object> conditions) {
        LambdaQueryWrapper<FundWithdrawApply> wrapper = new LambdaQueryWrapper<>();
        
        if (conditions != null) {
            if (conditions.containsKey("userId")) {
                wrapper.eq(FundWithdrawApply::getUserId, conditions.get("userId"));
            }
            if (conditions.containsKey("fundTypeId")) {
                wrapper.eq(FundWithdrawApply::getFundTypeId, conditions.get("fundTypeId"));
            }
            if (conditions.containsKey("status")) {
                wrapper.eq(FundWithdrawApply::getStatus, conditions.get("status"));
            }
            if (conditions.containsKey("startTime")) {
                wrapper.ge(FundWithdrawApply::getApplyTime, conditions.get("startTime"));
            }
            if (conditions.containsKey("endTime")) {
                wrapper.le(FundWithdrawApply::getApplyTime, conditions.get("endTime"));
            }
        }
        
        wrapper.orderByDesc(FundWithdrawApply::getApplyTime);
        
        if (pageParam.isPageSizeNone()) {
            return new PageResult<>(baseMapper.selectList(wrapper), (long) baseMapper.selectCount(wrapper));
        }
        
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<FundWithdrawApply> page = 
            new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(
                pageParam.getPageNo(), pageParam.getPageSize());
        
        baseMapper.selectPage(page, wrapper);
        
        return new PageResult<>(page.getRecords(), page.getTotal());
    }
    
    @Override
    public Map<String, Object> getWithdrawStatistics(Map<String, Object> conditions) {
        LambdaQueryWrapper<FundWithdrawApply> wrapper = new LambdaQueryWrapper<>();
        
        if (conditions != null) {
            if (conditions.containsKey("userId")) {
                wrapper.eq(FundWithdrawApply::getUserId, conditions.get("userId"));
            }
            if (conditions.containsKey("fundTypeId")) {
                wrapper.eq(FundWithdrawApply::getFundTypeId, conditions.get("fundTypeId"));
            }
            if (conditions.containsKey("startTime")) {
                wrapper.ge(FundWithdrawApply::getApplyTime, conditions.get("startTime"));
            }
            if (conditions.containsKey("endTime")) {
                wrapper.le(FundWithdrawApply::getApplyTime, conditions.get("endTime"));
            }
        }
        
        // 只统计已通过的申请
        wrapper.eq(FundWithdrawApply::getStatus, 1);
        
        // 查询所有已通过的申请
        java.util.List<FundWithdrawApply> applies = baseMapper.selectList(wrapper);
        
        // 计算统计信息
        Map<String, Object> statistics = new HashMap<>();
        BigDecimal totalAmount = applies.stream()
            .map(FundWithdrawApply::getAmount)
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
            .map(FundWithdrawApply::getAmount)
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
            .map(FundWithdrawApply::getAmount)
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

