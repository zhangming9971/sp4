package org.co.service.fund.operation.factory;

import org.co.service.fund.operation.enums.FundOperationType;
import org.co.service.fund.operation.strategy.FundOperationStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 资金操作策略工厂
 * 根据操作类型返回对应的策略实现
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Component
public class FundOperationStrategyFactory {
    
    @Autowired
    private List<FundOperationStrategy> strategies;
    
    private final Map<FundOperationType, FundOperationStrategy> strategyMap = new HashMap<>();
    
    @PostConstruct
    public void init() {
        for (FundOperationStrategy strategy : strategies) {
            strategyMap.put(strategy.getOperationType(), strategy);
        }
    }
    
    /**
     * 获取策略
     * 
     * @param operationType 操作类型
     * @return 策略实现
     */
    public FundOperationStrategy getStrategy(FundOperationType operationType) {
        FundOperationStrategy strategy = strategyMap.get(operationType);
        if (strategy == null) {
            throw new IllegalArgumentException("不支持的操作类型: " + operationType);
        }
        return strategy;
    }
}

