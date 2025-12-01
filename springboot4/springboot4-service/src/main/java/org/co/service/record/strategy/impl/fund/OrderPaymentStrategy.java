package org.co.service.record.strategy.impl.fund;

import org.co.framework.entity.FundRecord;
import org.co.service.mapper.FundRecordMapper;
import org.co.service.record.enums.RecordType;
import org.springframework.stereotype.Component;

/**
 * 订单支付策略实现
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Component
public class OrderPaymentStrategy extends FundRecordStrategy {
    
    @Override
    public RecordType getRecordType() {
        return RecordType.ORDER_PAYMENT;
    }
    
    @Override
    public void record(FundRecord record) {
        // 设置记录类型
        record.setRecordType(RecordType.ORDER_PAYMENT.name());
        // 设置业务类型
        if (record.getBusinessType() == null || record.getBusinessType().isEmpty()) {
            record.setBusinessType("ORDER_PAYMENT");
        }
        super.record(record);
    }
}

