package org.co.service.record.strategy.impl.fund;

import org.co.framework.entity.FundRecord;
import org.co.service.record.enums.RecordType;
import org.springframework.stereotype.Component;

/**
 * 充值策略实现（用于记录资金流水）
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Component("fundRecordRechargeStrategy")
public class RechargeStrategy extends FundRecordStrategy {
    
    @Override
    public RecordType getRecordType() {
        return RecordType.RECHARGE;
    }
    
    @Override
    public void record(FundRecord record) {
        // 设置记录类型
        record.setRecordType(RecordType.RECHARGE.name());
        // 设置业务类型
        if (record.getBusinessType() == null || record.getBusinessType().isEmpty()) {
            record.setBusinessType("RECHARGE");
        }
        super.record(record);
    }
}

