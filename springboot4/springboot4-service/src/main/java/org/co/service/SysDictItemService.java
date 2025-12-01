package org.co.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.co.framework.entity.SysDictItem;

import java.util.List;

/**
 * 系统字典项服务接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface SysDictItemService extends IService<SysDictItem> {
    
    /**
     * 根据字典编码查询字典项列表
     * 
     * @param dictCode 字典编码
     * @return 字典项列表
     */
    List<SysDictItem> getListByDictCode(String dictCode);
    
    /**
     * 根据字典ID查询字典项列表
     * 
     * @param dictId 字典ID
     * @return 字典项列表
     */
    List<SysDictItem> getListByDictId(Long dictId);
    
    /**
     * 根据字典编码和值查询字典项
     * 
     * @param dictCode 字典编码
     * @param value    字典项值
     * @return 字典项
     */
    SysDictItem getByDictCodeAndValue(String dictCode, String value);
    
    /**
     * 获取启用的字典项列表（根据字典编码）
     * 
     * @param dictCode 字典编码
     * @return 字典项列表
     */
    List<SysDictItem> getEnabledListByDictCode(String dictCode);
}
