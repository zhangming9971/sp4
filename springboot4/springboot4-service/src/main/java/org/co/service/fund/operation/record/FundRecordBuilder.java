package org.co.service.fund.operation.record;

import org.co.framework.entity.FundRecord;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 资金记录建造者
 * 使用建造者模式构建完整的资金记录对象
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public class FundRecordBuilder {
    
    private FundRecord record;
    
    public FundRecordBuilder() {
        this.record = new FundRecord();
        this.record.setRecordNo("FR" + System.currentTimeMillis() + String.format("%04d", (int)(Math.random() * 10000)));
        this.record.setRecordTime(LocalDateTime.now());
        this.record.setStatus(1); // 成功
        this.record.setAccountType("available"); // 可用资金
        this.record.setRecordType("FUND_FLOW");
        if (this.record.getTraceId() == null) {
            this.record.setTraceId(UUID.randomUUID().toString());
        }
    }
    
    public FundRecordBuilder setOperationType(String operationType) {
        record.setOperationType(operationType);
        return this;
    }
    
    public FundRecordBuilder setUserId(Long userId) {
        record.setUserId(userId);
        return this;
    }
    
    public FundRecordBuilder setFundTypeId(Long fundTypeId) {
        record.setFundTypeId(fundTypeId);
        return this;
    }
    
    public FundRecordBuilder setAmount(BigDecimal amount) {
        record.setAmount(amount);
        return this;
    }
    
    public FundRecordBuilder setFee(BigDecimal fee) {
        // 如果FundRecord有fee字段，设置它
        // 否则可以在remark中记录
        if (fee != null && fee.compareTo(BigDecimal.ZERO) > 0) {
            String remark = record.getRemark();
            if (remark == null || remark.isEmpty()) {
                remark = "手续费：" + fee;
            } else {
                remark += "，手续费：" + fee;
            }
            record.setRemark(remark);
        }
        return this;
    }
    
    public FundRecordBuilder setActualAmount(BigDecimal actualAmount) {
        // 如果FundRecord有actualAmount字段，设置它
        // 否则可以在remark中记录
        if (actualAmount != null) {
            String remark = record.getRemark();
            if (remark == null || remark.isEmpty()) {
                remark = "实际金额：" + actualAmount;
            } else {
                remark += "，实际金额：" + actualAmount;
            }
            record.setRemark(remark);
        }
        return this;
    }
    
    public FundRecordBuilder setAvailableBalanceBefore(BigDecimal balanceBefore) {
        record.setBalanceBefore(balanceBefore);
        return this;
    }
    
    public FundRecordBuilder setAvailableBalanceAfter(BigDecimal balanceAfter) {
        record.setBalanceAfter(balanceAfter);
        return this;
    }
    
    public FundRecordBuilder setFrozenBalanceBefore(BigDecimal frozenBalanceBefore) {
        // 如果FundRecord有frozenBalanceBefore字段，设置它
        // 否则可以在remark中记录
        if (frozenBalanceBefore != null) {
            String remark = record.getRemark();
            if (remark == null || remark.isEmpty()) {
                remark = "冻结余额（前）：" + frozenBalanceBefore;
            } else {
                remark += "，冻结余额（前）：" + frozenBalanceBefore;
            }
            record.setRemark(remark);
        }
        return this;
    }
    
    public FundRecordBuilder setFrozenBalanceAfter(BigDecimal frozenBalanceAfter) {
        // 如果FundRecord有frozenBalanceAfter字段，设置它
        // 否则可以在remark中记录
        if (frozenBalanceAfter != null) {
            String remark = record.getRemark();
            if (remark == null || remark.isEmpty()) {
                remark = "冻结余额（后）：" + frozenBalanceAfter;
            } else {
                remark += "，冻结余额（后）：" + frozenBalanceAfter;
            }
            record.setRemark(remark);
        }
        return this;
    }
    
    public FundRecordBuilder setBusinessType(String businessType) {
        record.setBusinessType(businessType);
        return this;
    }
    
    public FundRecordBuilder setBusinessId(String businessId) {
        record.setBusinessId(businessId);
        return this;
    }
    
    public FundRecordBuilder setApplyId(Long applyId) {
        // 如果FundRecord有applyId字段，设置它
        // 否则可以在businessId或remark中记录
        if (applyId != null) {
            String remark = record.getRemark();
            if (remark == null || remark.isEmpty()) {
                remark = "申请ID：" + applyId;
            } else {
                remark += "，申请ID：" + applyId;
            }
            record.setRemark(remark);
        }
        return this;
    }
    
    public FundRecordBuilder setDescription(String description) {
        record.setDescription(description);
        return this;
    }
    
    public FundRecordBuilder setPaymentMethod(String paymentMethod) {
        // 如果FundRecord有paymentMethod字段，设置它
        // 否则可以在remark中记录
        if (paymentMethod != null && !paymentMethod.isEmpty()) {
            String remark = record.getRemark();
            if (remark == null || remark.isEmpty()) {
                remark = "支付方式：" + paymentMethod;
            } else {
                remark += "，支付方式：" + paymentMethod;
            }
            record.setRemark(remark);
        }
        return this;
    }
    
    public FundRecordBuilder setWithdrawMethod(String withdrawMethod) {
        // 如果FundRecord有withdrawMethod字段，设置它
        // 否则可以在remark中记录
        if (withdrawMethod != null && !withdrawMethod.isEmpty()) {
            String remark = record.getRemark();
            if (remark == null || remark.isEmpty()) {
                remark = "提现方式：" + withdrawMethod;
            } else {
                remark += "，提现方式：" + withdrawMethod;
            }
            record.setRemark(remark);
        }
        return this;
    }
    
    public FundRecordBuilder setExchangeRate(BigDecimal exchangeRate) {
        // 如果FundRecord有exchangeRate字段，设置它
        // 否则可以在remark中记录
        if (exchangeRate != null) {
            String remark = record.getRemark();
            if (remark == null || remark.isEmpty()) {
                remark = "汇率：" + exchangeRate;
            } else {
                remark += "，汇率：" + exchangeRate;
            }
            record.setRemark(remark);
        }
        return this;
    }
    
    public FundRecordBuilder setOperatorId(Long operatorId) {
        // 如果FundRecord有operatorId字段，设置它
        // 否则可以在remark中记录
        if (operatorId != null) {
            String remark = record.getRemark();
            if (remark == null || remark.isEmpty()) {
                remark = "操作人ID：" + operatorId;
            } else {
                remark += "，操作人ID：" + operatorId;
            }
            record.setRemark(remark);
        }
        return this;
    }
    
    public FundRecordBuilder setTraceId(String traceId) {
        record.setTraceId(traceId);
        return this;
    }
    
    /**
     * 构建完整的FundRecord对象
     * 
     * @return FundRecord对象
     */
    public FundRecord build() {
        // 确保所有必要字段都已设置
        if (record.getUserId() == null) {
            throw new IllegalStateException("用户ID不能为空");
        }
        if (record.getFundTypeId() == null) {
            throw new IllegalStateException("资金类型ID不能为空");
        }
        if (record.getOperationType() == null || record.getOperationType().isEmpty()) {
            throw new IllegalStateException("操作类型不能为空");
        }
        if (record.getAmount() == null) {
            throw new IllegalStateException("操作金额不能为空");
        }
        
        return record;
    }
}

