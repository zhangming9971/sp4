package org.co.service.mapper;

import org.co.framework.entity.SlowSqlLog;
import org.co.framework.mybatis.core.mapper.BaseMapperX;
import org.apache.ibatis.annotations.Mapper;

/**
 * 慢SQL日志 Mapper 接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Mapper
public interface SlowSqlLogMapper extends BaseMapperX<SlowSqlLog> {
}

