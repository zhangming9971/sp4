package org.co.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.co.framework.entity.SysConfig;

import java.util.List;

/**
 * 系统配置服务接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface SysConfigService extends IService<SysConfig> {
    
    /**
     * 根据配置键查询配置
     * 
     * @param configKey 配置键
     * @return 配置
     */
    SysConfig getByConfigKey(String configKey);
    
    /**
     * 根据配置键获取配置值
     * 
     * @param configKey 配置键
     * @return 配置值
     */
    String getConfigValue(String configKey);
    
    /**
     * 根据配置键获取配置值（带默认值）
     * 
     * @param configKey   配置键
     * @param defaultValue 默认值
     * @return 配置值
     */
    String getConfigValue(String configKey, String defaultValue);
    
    /**
     * 根据配置键获取整数配置值
     * 
     * @param configKey   配置键
     * @param defaultValue 默认值
     * @return 配置值
     */
    Integer getConfigValueAsInt(String configKey, Integer defaultValue);
    
    /**
     * 根据配置键获取布尔配置值
     * 
     * @param configKey   配置键
     * @param defaultValue 默认值
     * @return 配置值
     */
    Boolean getConfigValueAsBoolean(String configKey, Boolean defaultValue);
    
    /**
     * 设置配置值
     * 
     * @param configKey   配置键
     * @param configValue 配置值
     * @return 是否成功
     */
    boolean setConfigValue(String configKey, String configValue);
    
    /**
     * 根据配置分组查询配置列表
     * 
     * @param configGroup 配置分组
     * @return 配置列表
     */
    List<SysConfig> getListByGroup(String configGroup);
    
    /**
     * 获取JSON配置并反序列化为对象
     * 
     * @param configKey 配置键
     * @param clazz 目标类型
     * @param <T> 泛型类型
     * @return 配置对象，如果不存在返回null
     */
    <T> T getConfigAsJson(String configKey, Class<T> clazz);
    
    /**
     * 获取JSON配置并反序列化为对象（带默认值）
     * 
     * @param configKey 配置键
     * @param clazz 目标类型
     * @param defaultValue 默认值
     * @param <T> 泛型类型
     * @return 配置对象
     */
    <T> T getConfigAsJson(String configKey, Class<T> clazz, T defaultValue);
    
    /**
     * 将对象序列化为JSON并保存
     * 
     * @param configKey 配置键
     * @param config 配置对象
     * @param configGroup 配置分组
     * @param name 配置名称
     * @param <T> 泛型类型
     * @return 是否成功
     */
    <T> boolean setConfigAsJson(String configKey, T config, String configGroup, String name);
    
    /**
     * 根据前缀查询配置
     * 
     * @param prefix 前缀（如 fund.transfer.）
     * @return 配置列表
     */
    List<SysConfig> getConfigsByPrefix(String prefix);
    
    /**
     * 根据配置键删除配置
     * 
     * @param configKey 配置键
     * @return 是否成功
     */
    boolean deleteConfigByKey(String configKey);
}
