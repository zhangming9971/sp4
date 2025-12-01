package org.co.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.co.framework.entity.FundExchangeRate;
import org.co.framework.entity.FundExchangeRateHistory;

import java.math.BigDecimal;
import java.util.List;

/**
 * 汇率管理服务接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface FundExchangeRateService extends IService<FundExchangeRate> {
    
    /**
     * 获取汇率
     * 
     * @param fromFundTypeId 源资金类型ID
     * @param toFundTypeId 目标资金类型ID
     * @return 汇率，如果不存在返回null
     */
    BigDecimal getRate(Long fromFundTypeId, Long toFundTypeId);
    
    /**
     * 手动设置汇率（记录历史）
     * 
     * @param fromFundTypeId 源资金类型ID
     * @param toFundTypeId 目标资金类型ID
     * @param rate 汇率
     * @param operatorId 操作人ID
     * @param remark 备注
     */
    void setRate(Long fromFundTypeId, Long toFundTypeId, BigDecimal rate, Long operatorId, String remark);
    
    /**
     * 通过API更新汇率（支持第三方汇率服务）
     * 
     * @return 更新的汇率数量
     */
    int updateRateFromApi();
    
    /**
     * 获取汇率历史
     * 
     * @param exchangeRateId 汇率配置ID
     * @return 汇率历史列表
     */
    List<FundExchangeRateHistory> getRateHistory(Long exchangeRateId);
    
    /**
     * 根据汇率计算转换金额
     * 
     * @param fromAmount 源金额
     * @param fromFundTypeId 源资金类型ID
     * @param toFundTypeId 目标资金类型ID
     * @return 目标金额，如果汇率不存在返回null
     */
    BigDecimal calculateAmount(BigDecimal fromAmount, Long fromFundTypeId, Long toFundTypeId);
    
    /**
     * 获取所有启用的汇率
     * 
     * @return 汇率列表
     */
    List<FundExchangeRate> listEnabled();
}

