package org.co.service.record.factory;

import org.co.service.record.enums.RecordType;
import org.co.service.record.strategy.RecordStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 记录策略工厂
 * 根据记录类型获取对应的策略实现
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Component
public class RecordStrategyFactory {
    
    @Autowired
    private List<RecordStrategy<?>> strategies;
    
    private final Map<RecordType, RecordStrategy<?>> strategyMap = new HashMap<>();
    
    @PostConstruct
    public void init() {
        for (RecordStrategy<?> strategy : strategies) {
            strategyMap.put(strategy.getRecordType(), strategy);
        }
    }
    
    /**
     * 获取策略
     * 
     * @param recordType 记录类型
     * @return 策略实现
     */
    public RecordStrategy<?> getStrategy(RecordType recordType) {
        RecordStrategy<?> strategy = strategyMap.get(recordType);
        if (strategy == null) {
            throw new IllegalArgumentException("不支持的记录类型: " + recordType);
        }
        return strategy;
    }
    
    /**
     * 获取策略（带类型转换）
     * 
     * @param recordType 记录类型
     * @param recordClass 记录类型Class
     * @param <T> 记录类型
     * @return 策略实现
     */
    @SuppressWarnings("unchecked")
    public <T> RecordStrategy<T> getStrategy(RecordType recordType, Class<T> recordClass) {
        return (RecordStrategy<T>) getStrategy(recordType);
    }
}

