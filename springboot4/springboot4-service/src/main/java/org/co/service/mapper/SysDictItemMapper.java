package org.co.service.mapper;

import org.co.framework.entity.SysDictItem;
import org.co.framework.mybatis.core.mapper.BaseMapperX;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统字典项 Mapper 接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Mapper
public interface SysDictItemMapper extends BaseMapperX<SysDictItem> {
    
    /**
     * 根据字典编码查询字典项列表
     * 
     * @param dictCode 字典编码
     * @return 字典项列表
     */
    List<SysDictItem> selectListByDictCode(@Param("dictCode") String dictCode);
    
    /**
     * 根据字典ID查询字典项列表
     * 
     * @param dictId 字典ID
     * @return 字典项列表
     */
    List<SysDictItem> selectListByDictId(@Param("dictId") Long dictId);
}
