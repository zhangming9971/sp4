package org.co.service.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.co.framework.entity.FundTransferApply;
import org.co.framework.mybatis.core.mapper.BaseMapperX;

/**
 * 资金划转申请 Mapper 接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Mapper
public interface FundTransferApplyMapper extends BaseMapperX<FundTransferApply> {
}

