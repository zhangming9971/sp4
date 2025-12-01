package org.co.service.record.strategy.impl.fund;

import org.co.framework.entity.FundRecord;
import org.co.service.record.enums.RecordType;
import org.springframework.stereotype.Component;

/**
 * 提现策略实现
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Component("fundRecordWithdrawStrategy")
public class WithdrawStrategy extends FundRecordStrategy {
    
    @Override
    public RecordType getRecordType() {
        return RecordType.WITHDRAW;
    }
    
    @Override
    public void record(FundRecord record) {
        // 设置记录类型
        record.setRecordType(RecordType.WITHDRAW.name());
        // 设置业务类型
        if (record.getBusinessType() == null || record.getBusinessType().isEmpty()) {
            record.setBusinessType("WITHDRAW");
        }
        super.record(record);
    }
}

