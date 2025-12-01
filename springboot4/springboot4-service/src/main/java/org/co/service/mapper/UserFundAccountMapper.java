package org.co.service.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.co.framework.entity.UserFundAccount;
import org.co.framework.mybatis.core.mapper.BaseMapperX;

/**
 * 用户资金账户 Mapper 接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Mapper
public interface UserFundAccountMapper extends BaseMapperX<UserFundAccount> {
}

