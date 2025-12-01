package org.co.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.co.framework.entity.FundTypeConfig;

import java.util.List;

/**
 * 资金类型配置服务接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface FundTypeConfigService extends IService<FundTypeConfig> {
    
    /**
     * 根据编码查询资金类型
     * 
     * @param code 类型编码
     * @return 资金类型配置
     */
    FundTypeConfig getByCode(String code);
    
    /**
     * 根据分类查询资金类型列表
     * 
     * @param category 分类：crypto/fiat/token
     * @return 资金类型列表
     */
    List<FundTypeConfig> listByCategory(String category);
    
    /**
     * 获取所有启用的资金类型
     * 
     * @return 资金类型列表
     */
    List<FundTypeConfig> listEnabled();
    
    /**
     * 初始化预设币种数据
     * 
     * @return 初始化的币种数量
     */
    int initDefaultCurrencies();
    
    /**
     * 批量导入币种数据
     * 
     * @param configs 币种配置列表
     * @return 成功导入的数量
     */
    int batchImport(List<FundTypeConfig> configs);
}

