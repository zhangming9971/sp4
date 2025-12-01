package org.co.service.record.strategy.impl.fund;

import org.co.framework.entity.FundRecord;
import org.co.service.record.enums.RecordType;
import org.springframework.stereotype.Component;

/**
 * 订单退款策略实现
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Component
public class OrderRefundStrategy extends FundRecordStrategy {
    
    @Override
    public RecordType getRecordType() {
        return RecordType.ORDER_REFUND;
    }
    
    @Override
    public void record(FundRecord record) {
        // 设置记录类型
        record.setRecordType(RecordType.ORDER_REFUND.name());
        // 设置业务类型
        if (record.getBusinessType() == null || record.getBusinessType().isEmpty()) {
            record.setBusinessType("ORDER_REFUND");
        }
        super.record(record);
    }
}

