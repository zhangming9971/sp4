package org.co.service.record.strategy.impl.fund;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.co.framework.entity.FundRecord;
import org.co.service.mapper.FundRecordMapper;
import org.co.service.record.enums.RecordType;
import org.co.service.record.strategy.impl.AbstractRecordStrategy;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * 资金记录策略基类
 * 所有资金记录类型的基础策略
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Component
public class FundRecordStrategy extends AbstractRecordStrategy<FundRecord, FundRecordMapper> {
    
    @Override
    public RecordType getRecordType() {
        return RecordType.FUND_FLOW;
    }
    
    @Override
    protected com.baomidou.mybatisplus.core.toolkit.support.SFunction<FundRecord, ?> getCreateTimeField() {
        return FundRecord::getCreateTime;
    }
    
    @Override
    public boolean validate(FundRecord record) {
        if (record == null) {
            return false;
        }
        // 验证必填字段
        if (record.getUserId() == null) {
            return false;
        }
        if (record.getAmount() == null) {
            return false;
        }
        if (record.getBalanceBefore() == null || record.getBalanceAfter() == null) {
            return false;
        }
        if (record.getAccountType() == null || record.getAccountType().isEmpty()) {
            return false;
        }
        // 验证金额一致性（允许正负金额，所以使用绝对值比较）
        java.math.BigDecimal balanceDiff = record.getBalanceAfter().subtract(record.getBalanceBefore());
        if (balanceDiff.abs().compareTo(record.getAmount().abs()) != 0) {
            log.warn("金额不一致: balanceAfter={}, balanceBefore={}, amount={}, diff={}", 
                    record.getBalanceAfter(), record.getBalanceBefore(), record.getAmount(), balanceDiff);
            return false;
        }
        return true;
    }
    
    @Override
    public void record(FundRecord record) {
        // 生成记录编号（如果未设置）
        if (record.getRecordNo() == null || record.getRecordNo().isEmpty()) {
            record.setRecordNo(generateRecordNo());
        }
        
        // 生成追踪ID（如果未设置，用于幂等性）
        if (record.getTraceId() == null || record.getTraceId().isEmpty()) {
            record.setTraceId(UUID.randomUUID().toString());
        }
        
        // 设置记录时间
        if (record.getRecordTime() == null) {
            record.setRecordTime(LocalDateTime.now());
        }
        
        // 设置记录类型（如果未设置）
        if (record.getRecordType() == null || record.getRecordType().isEmpty()) {
            record.setRecordType(getRecordType().name());
        }
        
        super.record(record);
    }
    
    @Override
    protected LambdaQueryWrapper<FundRecord> buildQueryWrapper(Map<String, Object> conditions) {
        LambdaQueryWrapper<FundRecord> wrapper = super.buildQueryWrapper(conditions);
        
        if (conditions != null) {
            if (conditions.containsKey("userId")) {
                wrapper.eq(FundRecord::getUserId, conditions.get("userId"));
            }
            if (conditions.containsKey("recordType")) {
                wrapper.eq(FundRecord::getRecordType, conditions.get("recordType"));
            }
            if (conditions.containsKey("accountType")) {
                wrapper.eq(FundRecord::getAccountType, conditions.get("accountType"));
            }
            if (conditions.containsKey("businessType")) {
                wrapper.eq(FundRecord::getBusinessType, conditions.get("businessType"));
            }
            if (conditions.containsKey("businessId")) {
                wrapper.eq(FundRecord::getBusinessId, conditions.get("businessId"));
            }
            if (conditions.containsKey("status")) {
                wrapper.eq(FundRecord::getStatus, conditions.get("status"));
            }
            if (conditions.containsKey("recordNo")) {
                wrapper.eq(FundRecord::getRecordNo, conditions.get("recordNo"));
            }
        }
        
        return wrapper;
    }
    
    /**
     * 生成记录编号
     */
    private String generateRecordNo() {
        return "FR" + System.currentTimeMillis() + String.format("%04d", (int)(Math.random() * 10000));
    }
}

