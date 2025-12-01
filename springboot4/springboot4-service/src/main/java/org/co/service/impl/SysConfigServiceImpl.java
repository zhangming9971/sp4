package org.co.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.co.framework.entity.SysConfig;
import org.co.service.SysConfigService;
import org.co.service.mapper.SysConfigMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 系统配置服务实现类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class SysConfigServiceImpl extends ServiceImpl<SysConfigMapper, SysConfig> implements SysConfigService {
    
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
    public SysConfig getByConfigKey(String configKey) {
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysConfig::getConfigKey, configKey)
               .eq(SysConfig::getDeleted, 0)
               .last("LIMIT 1");
        return this.getOne(wrapper);
    }
    
    @Override
    public String getConfigValue(String configKey) {
        SysConfig config = getByConfigKey(configKey);
        return config != null && config.getStatus() == 1 ? config.getConfigValue() : null;
    }
    
    @Override
    public String getConfigValue(String configKey, String defaultValue) {
        String value = getConfigValue(configKey);
        return StringUtils.hasText(value) ? value : defaultValue;
    }
    
    @Override
    public Integer getConfigValueAsInt(String configKey, Integer defaultValue) {
        String value = getConfigValue(configKey);
        if (!StringUtils.hasText(value)) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
    
    @Override
    public Boolean getConfigValueAsBoolean(String configKey, Boolean defaultValue) {
        String value = getConfigValue(configKey);
        if (!StringUtils.hasText(value)) {
            return defaultValue;
        }
        return Boolean.parseBoolean(value) || "1".equals(value) || "true".equalsIgnoreCase(value);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean setConfigValue(String configKey, String configValue) {
        SysConfig config = getByConfigKey(configKey);
        if (config == null) {
            // 如果配置不存在，创建新配置
            config = new SysConfig();
            config.setConfigKey(configKey);
            config.setConfigValue(configValue);
            config.setConfigType(1); // 默认字符串类型
            config.setStatus(1); // 默认启用
            config.setIsSystem(0); // 默认非系统配置
            config.setIsEncrypted(0); // 默认不加密
            return this.save(config);
        } else {
            // 更新配置值
            config.setConfigValue(configValue);
            return this.updateById(config);
        }
    }
    
    @Override
    public List<SysConfig> getListByGroup(String configGroup) {
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysConfig::getConfigGroup, configGroup)
               .eq(SysConfig::getDeleted, 0);
        return this.list(wrapper);
    }
    
    @Override
    public <T> T getConfigAsJson(String configKey, Class<T> clazz) {
        return getConfigAsJson(configKey, clazz, null);
    }
    
    @Override
    public <T> T getConfigAsJson(String configKey, Class<T> clazz, T defaultValue) {
        SysConfig config = getByConfigKey(configKey);
        if (config == null || config.getStatus() == 0) {
            return defaultValue;
        }
        
        // 检查配置类型是否为JSON
        if (config.getConfigType() == null || config.getConfigType() != 4) {
            return defaultValue;
        }
        
        String configValue = config.getConfigValue();
        if (!StringUtils.hasText(configValue)) {
            return defaultValue;
        }
        
        try {
            return getObjectMapper().readValue(configValue, clazz);
        } catch (JsonProcessingException e) {
            // JSON解析失败，返回默认值
            return defaultValue;
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public <T> boolean setConfigAsJson(String configKey, T config, String configGroup, String name) {
        try {
            String jsonValue = getObjectMapper().writeValueAsString(config);
            
            SysConfig sysConfig = getByConfigKey(configKey);
            if (sysConfig == null) {
                // 创建新配置
                sysConfig = new SysConfig();
                sysConfig.setConfigKey(configKey);
                sysConfig.setConfigValue(jsonValue);
                sysConfig.setConfigType(4); // JSON类型
                sysConfig.setConfigGroup(configGroup);
                sysConfig.setName(name != null ? name : configKey);
                sysConfig.setStatus(1);
                sysConfig.setIsSystem(0);
                sysConfig.setIsEncrypted(0);
                return this.save(sysConfig);
            } else {
                // 更新配置
                sysConfig.setConfigValue(jsonValue);
                sysConfig.setConfigType(4);
                if (configGroup != null) {
                    sysConfig.setConfigGroup(configGroup);
                }
                if (name != null) {
                    sysConfig.setName(name);
                }
                return this.updateById(sysConfig);
            }
        } catch (JsonProcessingException e) {
            throw new RuntimeException("配置序列化失败: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<SysConfig> getConfigsByPrefix(String prefix) {
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(SysConfig::getConfigKey, prefix)
               .eq(SysConfig::getDeleted, 0)
               .orderByAsc(SysConfig::getConfigKey);
        return this.list(wrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteConfigByKey(String configKey) {
        SysConfig config = getByConfigKey(configKey);
        if (config == null) {
            return false;
        }
        if (config.getIsSystem() != null && config.getIsSystem() == 1) {
            throw new IllegalArgumentException("系统配置不可删除");
        }
        return this.removeById(config.getId());
    }
}
