package org.co.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.co.framework.entity.FundExchangeRate;
import org.co.framework.entity.FundExchangeRateHistory;
import org.co.framework.entity.FundTypeConfig;
import org.co.service.FundExchangeRateService;
import org.co.service.FundTypeConfigService;
import org.co.service.fund.exchange.impl.ExchangeRateApiServiceImpl;
import org.co.service.mapper.FundExchangeRateMapper;
import org.co.service.mapper.FundExchangeRateHistoryMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 汇率管理服务实现类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class FundExchangeRateServiceImpl extends ServiceImpl<FundExchangeRateMapper, FundExchangeRate> implements FundExchangeRateService {
    
    private static final Logger log = LoggerFactory.getLogger(FundExchangeRateServiceImpl.class);
    
    @Autowired
    private FundExchangeRateMapper fundExchangeRateMapper;
    
    @Autowired
    private FundExchangeRateHistoryMapper fundExchangeRateHistoryMapper;
    
    @Autowired
    private ExchangeRateApiServiceImpl exchangeRateApiService;
    
    @Autowired
    private FundTypeConfigService fundTypeConfigService;
    
    @Override
    public BigDecimal getRate(Long fromFundTypeId, Long toFundTypeId) {
        if (fromFundTypeId.equals(toFundTypeId)) {
            return BigDecimal.ONE;
        }
        
        // 先查找直接汇率
        FundExchangeRate rate = baseMapper.selectOne(
            new LambdaQueryWrapper<FundExchangeRate>()
                .eq(FundExchangeRate::getFromFundTypeId, fromFundTypeId)
                .eq(FundExchangeRate::getToFundTypeId, toFundTypeId)
                .eq(FundExchangeRate::getStatus, 1)
        );
        
        if (rate != null) {
            return rate.getRate();
        }
        
        // 尝试反向汇率
        FundExchangeRate reverseRate = baseMapper.selectOne(
            new LambdaQueryWrapper<FundExchangeRate>()
                .eq(FundExchangeRate::getFromFundTypeId, toFundTypeId)
                .eq(FundExchangeRate::getToFundTypeId, fromFundTypeId)
                .eq(FundExchangeRate::getStatus, 1)
        );
        
        if (reverseRate != null) {
            // 计算反向汇率：1 / rate
            return BigDecimal.ONE.divide(reverseRate.getRate(), 8, RoundingMode.HALF_UP);
        }
        
        // TODO: 可以通过中间币种计算（如A->USD->B）
        // 暂时返回null，表示汇率不存在
        return null;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setRate(Long fromFundTypeId, Long toFundTypeId, BigDecimal rate, Long operatorId, String remark) {
        if (rate == null || rate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("汇率必须大于0");
        }
        
        // 查找现有汇率
        FundExchangeRate exchangeRate = baseMapper.selectOne(
            new LambdaQueryWrapper<FundExchangeRate>()
                .eq(FundExchangeRate::getFromFundTypeId, fromFundTypeId)
                .eq(FundExchangeRate::getToFundTypeId, toFundTypeId)
        );
        
        BigDecimal oldRate = null;
        
        if (exchangeRate != null) {
            oldRate = exchangeRate.getRate();
            exchangeRate.setRate(rate);
            exchangeRate.setUpdateSource("manual");
            baseMapper.updateById(exchangeRate);
        } else {
            // 创建新汇率
            exchangeRate = new FundExchangeRate();
            exchangeRate.setFromFundTypeId(fromFundTypeId);
            exchangeRate.setToFundTypeId(toFundTypeId);
            exchangeRate.setRate(rate);
            exchangeRate.setUpdateSource("manual");
            exchangeRate.setStatus(1);
            baseMapper.insert(exchangeRate);
        }
        
        // 记录历史
        FundExchangeRateHistory history = new FundExchangeRateHistory();
        history.setExchangeRateId(exchangeRate.getId());
        history.setOldRate(oldRate);
        history.setNewRate(rate);
        history.setUpdateSource("manual");
        history.setOperatorId(operatorId);
        history.setRemark(remark);
        history.setUpdateTime(LocalDateTime.now());
        fundExchangeRateHistoryMapper.insert(history);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateRateFromApi() {
        if (!exchangeRateApiService.isAvailable()) {
            log.warn("汇率API服务不可用，无法更新汇率");
            return 0;
        }
        
        int updatedCount = 0;
        
        try {
            // 获取所有启用的汇率配置
            List<FundExchangeRate> exchangeRates = baseMapper.selectList(
                new LambdaQueryWrapper<FundExchangeRate>()
                    .eq(FundExchangeRate::getStatus, 1)
            );
            
            if (exchangeRates.isEmpty()) {
                log.info("没有需要更新的汇率配置");
                return 0;
            }
            
            log.info("开始从{}更新汇率，共{}条配置", exchangeRateApiService.getProviderName(), exchangeRates.size());
            
            for (FundExchangeRate exchangeRate : exchangeRates) {
                try {
                    // 从API获取汇率
                    BigDecimal newRate = exchangeRateApiService.getExchangeRate(
                        exchangeRate.getFromFundTypeId(),
                        exchangeRate.getToFundTypeId()
                    );
                    
                    if (newRate == null || newRate.compareTo(BigDecimal.ZERO) <= 0) {
                        log.warn("无法从API获取汇率: fromFundTypeId={}, toFundTypeId={}", 
                            exchangeRate.getFromFundTypeId(), exchangeRate.getToFundTypeId());
                        continue;
                    }
                    
                    // 检查汇率是否有变化（变化超过0.01%才更新）
                    BigDecimal oldRate = exchangeRate.getRate();
                    if (oldRate != null) {
                        BigDecimal changePercent = newRate.subtract(oldRate)
                            .divide(oldRate, 4, RoundingMode.HALF_UP)
                            .abs();
                        
                        if (changePercent.compareTo(new BigDecimal("0.0001")) < 0) {
                            // 变化小于0.01%，不更新
                            continue;
                        }
                    }
                    
                    // 更新汇率
                    BigDecimal previousRate = exchangeRate.getRate();
                    exchangeRate.setRate(newRate);
                    exchangeRate.setUpdateSource("api");
                    baseMapper.updateById(exchangeRate);
                    
                    // 记录历史
                    FundExchangeRateHistory history = new FundExchangeRateHistory();
                    history.setExchangeRateId(exchangeRate.getId());
                    history.setOldRate(previousRate);
                    history.setNewRate(newRate);
                    history.setUpdateSource("api");
                    history.setOperatorId(null); // API更新没有操作人
                    history.setRemark("从" + exchangeRateApiService.getProviderName() + "自动更新");
                    history.setUpdateTime(LocalDateTime.now());
                    fundExchangeRateHistoryMapper.insert(history);
                    
                    updatedCount++;
                    log.debug("更新汇率成功: fromFundTypeId={}, toFundTypeId={}, oldRate={}, newRate={}", 
                        exchangeRate.getFromFundTypeId(), exchangeRate.getToFundTypeId(), previousRate, newRate);
                    
                } catch (Exception e) {
                    log.error("更新单条汇率失败: exchangeRateId={}", exchangeRate.getId(), e);
                    // 继续处理下一条
                }
            }
            
            log.info("汇率API更新完成，共更新{}条", updatedCount);
            
        } catch (Exception e) {
            log.error("从API更新汇率失败", e);
            throw new RuntimeException("从API更新汇率失败", e);
        }
        
        return updatedCount;
    }
    
    @Override
    public List<FundExchangeRateHistory> getRateHistory(Long exchangeRateId) {
        return fundExchangeRateHistoryMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<FundExchangeRateHistory>()
                .eq(FundExchangeRateHistory::getExchangeRateId, exchangeRateId)
                .orderByDesc(FundExchangeRateHistory::getUpdateTime)
        );
    }
    
    @Override
    public BigDecimal calculateAmount(BigDecimal fromAmount, Long fromFundTypeId, Long toFundTypeId) {
        if (fromAmount == null || fromAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        
        BigDecimal rate = getRate(fromFundTypeId, toFundTypeId);
        if (rate == null) {
            return null;
        }
        
        return fromAmount.multiply(rate).setScale(8, RoundingMode.HALF_UP);
    }
    
    @Override
    public List<FundExchangeRate> listEnabled() {
        return baseMapper.selectList(
            new LambdaQueryWrapper<FundExchangeRate>()
                .eq(FundExchangeRate::getStatus, 1)
        );
    }
}

