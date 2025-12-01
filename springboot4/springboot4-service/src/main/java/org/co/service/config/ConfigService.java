package org.co.service.config;

import org.co.framework.enums.ConfigCategory;
import org.co.framework.enums.ConfigModule;
import org.co.framework.pojo.PageParam;
import org.co.framework.pojo.PageResult;
import org.co.framework.entity.SysConfig;

import java.util.List;

/**
 * 通用配置服务接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface ConfigService {
    
    /**
     * 获取配置（支持JSON和普通类型）
     * 
     * @param configKey 配置键
     * @param clazz 目标类型
     * @param <T> 泛型类型
     * @return 配置对象
     */
    <T> T getConfig(String configKey, Class<T> clazz);
    
    /**
     * 获取配置（带默认值）
     * 
     * @param configKey 配置键
     * @param clazz 目标类型
     * @param defaultValue 默认值
     * @param <T> 泛型类型
     * @return 配置对象
     */
    <T> T getConfig(String configKey, Class<T> clazz, T defaultValue);
    
    /**
     * 设置配置
     * 
     * @param configKey 配置键
     * @param config 配置对象
     * @param configGroup 配置分组
     * @param name 配置名称
     * @param <T> 泛型类型
     * @return 是否成功
     */
    <T> boolean setConfig(String configKey, T config, String configGroup, String name);
    
    /**
     * 获取分层配置（用户 > 具体 > 全局）
     * 
     * @param module 模块
     * @param category 分类
     * @param scope 作用域（如币种代码、用户ID等）
     * @param userId 用户ID（可选）
     * @param clazz 目标类型
     * @param defaultValue 默认值
     * @param <T> 泛型类型
     * @return 配置对象
     */
    <T> T getConfigHierarchy(ConfigModule module, ConfigCategory category, String scope, 
                             Long userId, Class<T> clazz, T defaultValue);
    
    /**
     * 合并配置（用户配置覆盖具体配置，具体配置覆盖全局配置）
     * 
     * @param userConfig 用户配置
     * @param specificConfig 具体配置
     * @param globalConfig 全局配置
     * @param clazz 配置类型
     * @param <T> 泛型类型
     * @return 合并后的配置
     */
    <T> T mergeConfig(T userConfig, T specificConfig, T globalConfig, Class<T> clazz);
    
    /**
     * 根据模块查询配置列表
     * 
     * @param module 模块
     * @param pageParam 分页参数
     * @return 配置列表
     */
    PageResult<SysConfig> getConfigsByModule(ConfigModule module, PageParam pageParam);
    
    /**
     * 根据模块和分类查询配置列表
     * 
     * @param module 模块
     * @param category 分类
     * @param pageParam 分页参数
     * @return 配置列表
     */
    PageResult<SysConfig> getConfigsByCategory(ConfigModule module, ConfigCategory category, PageParam pageParam);
    
    /**
     * 根据配置分组查询配置列表
     * 
     * @param configGroup 配置分组
     * @return 配置列表
     */
    List<SysConfig> getConfigsByGroup(String configGroup);
}

