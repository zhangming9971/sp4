package org.co.service.mapper;

import org.co.framework.entity.SysUserIpLimit;
import org.co.framework.mybatis.core.mapper.BaseMapperX;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户IP登录限制Mapper
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Mapper
public interface SysUserIpLimitMapper extends BaseMapperX<SysUserIpLimit> {
}

