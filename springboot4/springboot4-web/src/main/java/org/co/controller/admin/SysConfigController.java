package org.co.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.co.common.dto.BaseResponse;
import org.co.framework.annotation.RequiresPermission;
import org.co.framework.entity.SysConfig;
import org.co.framework.pojo.PageParam;
import org.co.framework.pojo.PageResult;
import org.co.service.SysConfigService;
import org.co.service.mapper.SysConfigMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统配置控制（后台管理）
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/admin/system/configs")
public class SysConfigController {
    
    @Autowired
    private SysConfigService sysConfigService;
    
    @Autowired
    private SysConfigMapper sysConfigMapper;
    
    /**
     * 获取所有配置（支持分页和查询）
     */
    @GetMapping
    @RequiresPermission("system:config:query")
    public BaseResponse<PageResult<SysConfig>> getAllConfigs(
            PageParam pageParam,
            @RequestParam(required = false) String configKey,
            @RequestParam(required = false) String configGroup,
            @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(configKey != null && !configKey.isEmpty(), SysConfig::getConfigKey, configKey)
               .eq(configGroup != null && !configGroup.isEmpty(), SysConfig::getConfigGroup, configGroup)
               .eq(status != null, SysConfig::getStatus, status)
               .orderByAsc(SysConfig::getConfigGroup)
               .orderByAsc(SysConfig::getSort)
               .orderByAsc(SysConfig::getId);
        
        PageResult<SysConfig> pageResult = sysConfigMapper.selectPage(pageParam, wrapper);
        return BaseResponse.success(pageResult);
    }
    
    /**
     * 根据ID获取配置
     */
    @GetMapping("/{id}")
    @RequiresPermission("system:config:query")
    public BaseResponse<SysConfig> getConfigById(@PathVariable Long id) {
        SysConfig config = sysConfigService.getById(id);
        return BaseResponse.success(config);
    }
    
    /**
     * 根据配置键获取配置
     */
    @GetMapping("/key/{configKey}")
    @RequiresPermission("system:config:query")
    public BaseResponse<SysConfig> getConfigByKey(@PathVariable String configKey) {
        SysConfig config = sysConfigService.getByConfigKey(configKey);
        return BaseResponse.success(config);
    }
    
    /**
     * 根据配置键获取配置值
     */
    @GetMapping("/value/{configKey}")
    public BaseResponse<Map<String, String>> getConfigValue(@PathVariable String configKey) {
        String value = sysConfigService.getConfigValue(configKey);
        Map<String, String> result = new HashMap<>();
        result.put("configKey", configKey);
        result.put("configValue", value);
        return BaseResponse.success(result);
    }
    
    /**
     * 获取JSON配置（自动反序列化）
     */
    @GetMapping("/json/{configKey}")
    @RequiresPermission("system:config:query")
    public BaseResponse<Object> getConfigAsJson(@PathVariable String configKey) {
        SysConfig config = sysConfigService.getByConfigKey(configKey);
        if (config == null) {
            return BaseResponse.success(null);
        }
        
        // 如果是JSON类型，返回解析后的对象
        if (config.getConfigType() != null && config.getConfigType() == 4) {
            // 返回原始JSON字符串，让前端自己解析
            Map<String, Object> result = new HashMap<>();
            result.put("configKey", configKey);
            result.put("configValue", config.getConfigValue());
            result.put("configType", config.getConfigType());
            return BaseResponse.success(result);
        }
        
        // 非JSON类型，返回普通值
        Map<String, Object> result = new HashMap<>();
        result.put("configKey", configKey);
        result.put("configValue", config.getConfigValue());
        result.put("configType", config.getConfigType());
        return BaseResponse.success(result);
    }
    
    /**
     * 更新JSON配置（自动序列化）
     */
    @PutMapping("/json/{configKey}")
    @RequiresPermission("system:config:edit")
    public BaseResponse<Map<String, Object>> updateConfigAsJson(
            @PathVariable String configKey,
            @RequestBody Map<String, Object> request) {
        SysConfig config = sysConfigService.getByConfigKey(configKey);
        String configGroup = request.getOrDefault("configGroup", config != null ? config.getConfigGroup() : "").toString();
        String name = request.getOrDefault("name", config != null ? config.getName() : configKey).toString();
        Object configValue = request.get("configValue");
        
        // 如果configValue是对象，需要序列化为JSON字符串
        if (configValue != null && !(configValue instanceof String)) {
            // 使用ObjectMapper序列化
            try {
                com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                String jsonValue = mapper.writeValueAsString(configValue);
                boolean success = sysConfigService.setConfigAsJson(configKey, jsonValue, configGroup, name);
                Map<String, Object> result = new HashMap<>();
                result.put("configKey", configKey);
                result.put("success", success);
                return BaseResponse.success(result);
            } catch (Exception e) {
                return BaseResponse.error(400, "JSON序列化失败: " + e.getMessage());
            }
        } else {
            // 字符串类型，直接保存
            boolean success = sysConfigService.setConfigValue(configKey, configValue != null ? configValue.toString() : "");
            Map<String, Object> result = new HashMap<>();
            result.put("configKey", configKey);
            result.put("success", success);
            return BaseResponse.success(result);
        }
    }
    
    /**
     * 根据配置分组获取配置列表
     */
    @GetMapping("/group/{configGroup}")
    @RequiresPermission("system:config:query")
    public BaseResponse<List<SysConfig>> getConfigsByGroup(@PathVariable String configGroup) {
        List<SysConfig> configs = sysConfigService.getListByGroup(configGroup);
        return BaseResponse.success(configs);
    }
    
    /**
     * 创建配置
     */
    @PostMapping
    @RequiresPermission("system:config:add")
    public BaseResponse<SysConfig> createConfig(@RequestBody SysConfig config) {
        sysConfigService.save(config);
        return BaseResponse.success(config);
    }
    
    /**
     * 更新配置
     */
    @PutMapping("/{id}")
    @RequiresPermission("system:config:edit")
    public BaseResponse<SysConfig> updateConfig(@PathVariable Long id, @RequestBody SysConfig config) {
        config.setId(id);
        sysConfigService.updateById(config);
        return BaseResponse.success(config);
    }
    
    /**
     * 根据配置键更新配置
     */
    @PutMapping("/key/{configKey}")
    @RequiresPermission("system:config:edit")
    public BaseResponse<Map<String, String>> updateConfigValue(
            @PathVariable String configKey,
            @RequestBody Map<String, String> request) {
        String configValue = request.get("configValue");
        boolean success = sysConfigService.setConfigValue(configKey, configValue);
        Map<String, String> result = new HashMap<>();
        result.put("configKey", configKey);
        result.put("configValue", configValue);
        result.put("success", String.valueOf(success));
        return BaseResponse.success(result);
    }
    
    /**
     * 删除配置
     */
    @DeleteMapping("/{id}")
    @RequiresPermission("system:config:delete")
    public BaseResponse<Void> deleteConfig(@PathVariable Long id) {
        SysConfig config = sysConfigService.getById(id);
        if (config != null && config.getIsSystem() == 1) {
            return BaseResponse.error(400, "系统配置不可删除");
        }
        sysConfigService.removeById(id);
        return BaseResponse.success(null);
    }
    
    /**
     * 批量删除配置
     */
    @DeleteMapping("/batch")
    @RequiresPermission("system:config:delete")
    public BaseResponse<Void> batchDeleteConfigs(@RequestBody List<Long> ids) {
        for (Long id : ids) {
            SysConfig config = sysConfigService.getById(id);
            if (config != null && config.getIsSystem() == 1) {
                return BaseResponse.error(400, "选中的配置中包含系统配置，系统配置不可删除");
            }
        }
        sysConfigService.removeByIds(ids);
        return BaseResponse.success(null);
    }
    
    /**
     * 批量启用配置
     */
    @PutMapping("/batch/enable")
    @RequiresPermission("system:config:edit")
    public BaseResponse<Void> batchEnableConfigs(@RequestBody List<Long> ids) {
        for (Long id : ids) {
            SysConfig config = sysConfigService.getById(id);
            if (config != null) {
                config.setStatus(1);
                sysConfigService.updateById(config);
            }
        }
        return BaseResponse.success(null);
    }
    
    /**
     * 批量禁用配置
     */
    @PutMapping("/batch/disable")
    @RequiresPermission("system:config:edit")
    public BaseResponse<Void> batchDisableConfigs(@RequestBody List<Long> ids) {
        for (Long id : ids) {
            SysConfig config = sysConfigService.getById(id);
            if (config != null) {
                config.setStatus(0);
                sysConfigService.updateById(config);
            }
        }
        return BaseResponse.success(null);
    }
}

