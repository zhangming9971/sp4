package org.co.service.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.co.framework.entity.FundExchangeRateHistory;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 汇率历史 Mapper 接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Mapper
public interface FundExchangeRateHistoryMapper extends BaseMapper<FundExchangeRateHistory> {
}

