package org.co.controller.admin;

import org.co.common.dto.BaseResponse;
import org.co.framework.annotation.RequiresPermission;
import org.co.framework.entity.SysLoginRiskConfig;
import org.co.framework.pojo.PageParam;
import org.co.framework.pojo.PageResult;
import org.co.service.SysLoginRiskConfigService;
import org.co.service.mapper.SysLoginRiskConfigMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 登录风险配置管理控制器
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/admin/system/login-risk-configs")
public class SysLoginRiskConfigController {
    
    @Autowired
    private SysLoginRiskConfigService sysLoginRiskConfigService;
    
    @Autowired
    private SysLoginRiskConfigMapper sysLoginRiskConfigMapper;
    
    /**
     * 获取风险配置列表（分页）
     */
    @GetMapping
    @RequiresPermission("system:risk-config:query")
    public BaseResponse<PageResult<SysLoginRiskConfig>> getRiskConfigList(
            PageParam pageParam,
            @RequestParam(required = false) String configKey,
            @RequestParam(required = false) String configType,
            @RequestParam(required = false) Integer status) {
        
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysLoginRiskConfig> wrapper = 
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        wrapper.like(configKey != null && !configKey.isEmpty(), SysLoginRiskConfig::getConfigKey, configKey)
               .eq(configType != null && !configType.isEmpty(), SysLoginRiskConfig::getConfigType, configType)
               .eq(status != null, SysLoginRiskConfig::getStatus, status)
               .orderByAsc(SysLoginRiskConfig::getConfigKey);
        
        PageResult<SysLoginRiskConfig> pageResult = sysLoginRiskConfigMapper.selectPage(pageParam, wrapper);
        return BaseResponse.success(pageResult);
    }
    
    /**
     * 根据ID获取风险配置详情
     */
    @GetMapping("/{id}")
    @RequiresPermission("system:risk-config:query")
    public BaseResponse<SysLoginRiskConfig> getRiskConfigById(@PathVariable Long id) {
        SysLoginRiskConfig config = sysLoginRiskConfigService.getById(id);
        return BaseResponse.success(config);
    }
    
    /**
     * 根据配置键获取风险配置
     */
    @GetMapping("/key/{configKey}")
    @RequiresPermission("system:risk-config:query")
    public BaseResponse<SysLoginRiskConfig> getRiskConfigByKey(@PathVariable String configKey) {
        SysLoginRiskConfig config = sysLoginRiskConfigMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysLoginRiskConfig>()
                        .eq(SysLoginRiskConfig::getConfigKey, configKey)
                        .last("LIMIT 1")
        );
        return BaseResponse.success(config);
    }
    
    /**
     * 创建风险配置
     */
    @PostMapping
    @RequiresPermission("system:risk-config:create")
    public BaseResponse<SysLoginRiskConfig> createRiskConfig(@RequestBody SysLoginRiskConfig config) {
        sysLoginRiskConfigService.save(config);
        return BaseResponse.success(config);
    }
    
    /**
     * 更新风险配置
     */
    @PutMapping("/{id}")
    @RequiresPermission("system:risk-config:update")
    public BaseResponse<SysLoginRiskConfig> updateRiskConfig(@PathVariable Long id, @RequestBody SysLoginRiskConfig config) {
        config.setId(id);
        sysLoginRiskConfigService.updateById(config);
        return BaseResponse.success(config);
    }
    
    /**
     * 删除风险配置
     */
    @DeleteMapping("/{id}")
    @RequiresPermission("system:risk-config:delete")
    public BaseResponse<Void> deleteRiskConfig(@PathVariable Long id) {
        sysLoginRiskConfigService.removeById(id);
        return BaseResponse.success(null);
    }
    
    /**
     * 批量删除风险配置
     */
    @DeleteMapping("/batch")
    @RequiresPermission("system:risk-config:delete")
    public BaseResponse<Void> batchDeleteRiskConfigs(@RequestBody List<Long> ids) {
        sysLoginRiskConfigService.removeByIds(ids);
        return BaseResponse.success(null);
    }
}

