package org.co.service.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.co.framework.entity.FundWithdrawApply;
import org.co.framework.mybatis.core.mapper.BaseMapperX;

/**
 * 提现申请 Mapper 接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Mapper
public interface FundWithdrawApplyMapper extends BaseMapperX<FundWithdrawApply> {
}

