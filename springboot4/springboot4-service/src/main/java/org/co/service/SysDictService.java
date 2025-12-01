package org.co.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.co.framework.entity.SysDict;

import java.util.List;

/**
 * 系统字典类型服务接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface SysDictService extends IService<SysDict> {
    
    /**
     * 根据编码查询字典
     * 
     * @param code 字典编码
     * @return 字典
     */
    SysDict getByCode(String code);
    
    /**
     * 获取所有启用的字典列表
     * 
     * @return 字典列表
     */
    List<SysDict> getEnabledList();
}


