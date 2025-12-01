package org.co.service.mapper;

import org.co.framework.entity.UserAgent;
import org.co.framework.mybatis.core.mapper.BaseMapperX;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户代理关系 Mapper 接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Mapper
public interface UserAgentMapper extends BaseMapperX<UserAgent> {
}
