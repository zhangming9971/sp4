package org.co.service.mapper;

import org.co.framework.entity.SysRole;
import org.co.framework.mybatis.core.mapper.BaseMapperX;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色 Mapper 接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Mapper
public interface SysRoleMapper extends BaseMapperX<SysRole> {
}


