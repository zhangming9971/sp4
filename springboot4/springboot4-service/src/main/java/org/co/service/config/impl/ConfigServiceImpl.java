package org.co.service.config.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.co.framework.enums.ConfigCategory;
import org.co.framework.enums.ConfigModule;
import org.co.framework.pojo.PageParam;
import org.co.framework.pojo.PageResult;
import org.co.framework.entity.SysConfig;
import org.co.service.SysConfigService;
import org.co.service.config.ConfigService;
import org.co.service.mapper.SysConfigMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

/**
 * 通用配置服务实现类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class ConfigServiceImpl implements ConfigService {
    
    @Autowired
    private SysConfigService sysConfigService;
    
    @Autowired
    private SysConfigMapper sysConfigMapper;
    
    @Autowired(required = false)
    private ObjectMapper objectMapper;
    
    /**
     * 获取或创建 ObjectMapper
     */
    private ObjectMapper getObjectMapper() {
        if (objectMapper == null) {
            objectMapper = new ObjectMapper();
        }
        return objectMapper;
    }
    
    @Override
    public <T> T getConfig(String configKey, Class<T> clazz) {
        return getConfig(configKey, clazz, null);
    }
    
    @Override
    public <T> T getConfig(String configKey, Class<T> clazz, T defaultValue) {
        SysConfig sysConfig = sysConfigService.getByConfigKey(configKey);
        if (sysConfig == null || sysConfig.getStatus() == 0) {
            return defaultValue;
        }
        
        // 如果是JSON类型，使用JSON反序列化
        if (sysConfig.getConfigType() != null && sysConfig.getConfigType() == 4) {
            return sysConfigService.getConfigAsJson(configKey, clazz, defaultValue);
        }
        
        // 否则使用普通类型转换
        String value = sysConfig.getConfigValue();
        if (!StringUtils.hasText(value)) {
            return defaultValue;
        }
        
        return convertValue(value, clazz, defaultValue);
    }
    
    @Override
    public <T> boolean setConfig(String configKey, T config, String configGroup, String name) {
        if (config == null) {
            return false;
        }
        
        // 判断是否为简单类型
        if (isSimpleType(config.getClass())) {
            String value = String.valueOf(config);
            return sysConfigService.setConfigValue(configKey, value);
        } else {
            // 复杂类型使用JSON序列化
            return sysConfigService.setConfigAsJson(configKey, config, configGroup, name);
        }
    }
    
    @Override
    public <T> T getConfigHierarchy(ConfigModule module, ConfigCategory category, String scope, 
                                    Long userId, Class<T> clazz, T defaultValue) {
        // 1. 尝试获取用户配置
        if (userId != null) {
            String userConfigKey = buildConfigKey(module, category, "user." + userId);
            T userConfig = getConfig(userConfigKey, clazz, null);
            if (userConfig != null) {
                // 合并用户配置和下层配置
                T mergedConfig = getConfigHierarchy(module, category, scope, null, clazz, defaultValue);
                return mergeConfig(userConfig, null, mergedConfig, clazz);
            }
        }
        
        // 2. 尝试获取具体配置
        if (scope != null && !scope.equals("global")) {
            String specificConfigKey = buildConfigKey(module, category, scope);
            T specificConfig = getConfig(specificConfigKey, clazz, null);
            if (specificConfig != null) {
                // 合并具体配置和全局配置
                T globalConfig = getConfigHierarchy(module, category, "global", null, clazz, defaultValue);
                return mergeConfig(null, specificConfig, globalConfig, clazz);
            }
        }
        
        // 3. 返回全局配置或默认值
        String globalConfigKey = buildConfigKey(module, category, "global");
        T globalConfig = getConfig(globalConfigKey, clazz, null);
        return globalConfig != null ? globalConfig : defaultValue;
    }
    
    @Override
    public <T> T mergeConfig(T userConfig, T specificConfig, T globalConfig, Class<T> clazz) {
        try {
            // 创建目标对象
            T result = clazz.getDeclaredConstructor().newInstance();
            
            // 先复制全局配置
            if (globalConfig != null) {
                BeanUtils.copyProperties(globalConfig, result);
            }
            
            // 再覆盖具体配置
            if (specificConfig != null) {
                mergeProperties(specificConfig, result);
            }
            
            // 最后覆盖用户配置
            if (userConfig != null) {
                mergeProperties(userConfig, result);
            }
            
            return result;
        } catch (Exception e) {
            throw new RuntimeException("配置合并失败: " + e.getMessage(), e);
        }
    }
    
    @Override
    public PageResult<SysConfig> getConfigsByModule(ConfigModule module, PageParam pageParam) {
        String prefix = module.getCode() + ".";
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(SysConfig::getConfigKey, prefix)
               .eq(SysConfig::getDeleted, 0)
               .orderByAsc(SysConfig::getConfigGroup)
               .orderByAsc(SysConfig::getSort)
               .orderByAsc(SysConfig::getId);
        
        Page<SysConfig> page = new Page<>(pageParam.getPageNo(), pageParam.getPageSize());
        Page<SysConfig> result = sysConfigMapper.selectPage(page, wrapper);
        return new PageResult<>(result.getRecords(), result.getTotal());
    }
    
    @Override
    public PageResult<SysConfig> getConfigsByCategory(ConfigModule module, ConfigCategory category, PageParam pageParam) {
        String prefix = module.getCode() + "." + category.getCode() + ".";
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(SysConfig::getConfigKey, prefix)
               .eq(SysConfig::getDeleted, 0)
               .orderByAsc(SysConfig::getConfigKey);
        
        Page<SysConfig> page = new Page<>(pageParam.getPageNo(), pageParam.getPageSize());
        Page<SysConfig> result = sysConfigMapper.selectPage(page, wrapper);
        return new PageResult<>(result.getRecords(), result.getTotal());
    }
    
    @Override
    public List<SysConfig> getConfigsByGroup(String configGroup) {
        return sysConfigService.getListByGroup(configGroup);
    }
    
    /**
     * 构建配置键
     */
    private String buildConfigKey(ConfigModule module, ConfigCategory category, String scope) {
        return module.getCode() + "." + category.getCode() + "." + scope;
    }
    
    /**
     * 判断是否为简单类型
     */
    private boolean isSimpleType(Class<?> clazz) {
        return clazz.isPrimitive() 
            || clazz == String.class
            || clazz == Integer.class
            || clazz == Long.class
            || clazz == Double.class
            || clazz == Float.class
            || clazz == Boolean.class
            || clazz == Byte.class
            || clazz == Short.class
            || clazz == Character.class;
    }
    
    /**
     * 转换值
     */
    @SuppressWarnings("unchecked")
    private <T> T convertValue(String value, Class<T> clazz, T defaultValue) {
        if (clazz == String.class) {
            return (T) value;
        } else if (clazz == Integer.class || clazz == int.class) {
            try {
                return (T) Integer.valueOf(value);
            } catch (NumberFormatException e) {
                return defaultValue;
            }
        } else if (clazz == Long.class || clazz == long.class) {
            try {
                return (T) Long.valueOf(value);
            } catch (NumberFormatException e) {
                return defaultValue;
            }
        } else if (clazz == Boolean.class || clazz == boolean.class) {
            return (T) Boolean.valueOf(value);
        } else if (clazz == Double.class || clazz == double.class) {
            try {
                return (T) Double.valueOf(value);
            } catch (NumberFormatException e) {
                return defaultValue;
            }
        }
        return defaultValue;
    }
    
    /**
     * 合并属性（只复制非null值）
     */
    private <T> void mergeProperties(T source, T target) {
        Field[] fields = source.getClass().getDeclaredFields();
        for (Field field : fields) {
            try {
                field.setAccessible(true);
                Object value = field.get(source);
                if (value != null) {
                    field.set(target, value);
                }
            } catch (IllegalAccessException e) {
                // 忽略无法访问的字段
            }
        }
    }
}

