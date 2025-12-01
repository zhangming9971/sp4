package org.co.service.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.co.framework.entity.FundExchangeRate;
import org.co.framework.mybatis.core.mapper.BaseMapperX;

/**
 * 汇率配置 Mapper 接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Mapper
public interface FundExchangeRateMapper extends BaseMapperX<FundExchangeRate> {
}

