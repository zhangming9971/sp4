package org.co.controller.admin;

import org.co.common.dto.BaseResponse;
import org.co.framework.annotation.RequiresPermission;
import org.co.framework.entity.FundTypeConfig;
import org.co.framework.pojo.PageParam;
import org.co.framework.pojo.PageResult;
import org.co.service.FundTypeConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 资金类型配置控制器
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/admin/fund/type-config")
public class FundTypeConfigController {
    
    @Autowired
    private FundTypeConfigService fundTypeConfigService;
    
    /**
     * 分页查询资金类型配置
     */
    @GetMapping
    @RequiresPermission("fund:type-config:query")
    public BaseResponse<PageResult<FundTypeConfig>> page(PageParam pageParam,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer status) {
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<FundTypeConfig> wrapper = 
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        wrapper.eq(category != null && !category.isEmpty(), FundTypeConfig::getCategory, category)
               .eq(status != null, FundTypeConfig::getStatus, status)
               .orderByAsc(FundTypeConfig::getSort);
        
        if (pageParam.isPageSizeNone()) {
            List<FundTypeConfig> list = fundTypeConfigService.getBaseMapper().selectList(wrapper);
            return BaseResponse.success(new PageResult<>(list, (long) list.size()));
        }
        
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<FundTypeConfig> page = 
            new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(
                pageParam.getPageNo(), pageParam.getPageSize());
        
        fundTypeConfigService.getBaseMapper().selectPage(page, wrapper);
        
        return BaseResponse.success(new PageResult<>(page.getRecords(), page.getTotal()));
    }
    
    /**
     * 获取所有启用的资金类型
     */
    @GetMapping("/enabled")
    public BaseResponse<List<FundTypeConfig>> listEnabled() {
        return BaseResponse.success(fundTypeConfigService.listEnabled());
    }
    
    /**
     * 根据分类查询资金类型
     */
    @GetMapping("/category/{category}")
    public BaseResponse<List<FundTypeConfig>> listByCategory(@PathVariable String category) {
        return BaseResponse.success(fundTypeConfigService.listByCategory(category));
    }
    
    /**
     * 根据ID获取资金类型配置
     */
    @GetMapping("/{id}")
    @RequiresPermission("fund:type-config:query")
    public BaseResponse<FundTypeConfig> getById(@PathVariable Long id) {
        return BaseResponse.success(fundTypeConfigService.getById(id));
    }
    
    /**
     * 根据编码获取资金类型配置
     */
    @GetMapping("/code/{code}")
    public BaseResponse<FundTypeConfig> getByCode(@PathVariable String code) {
        return BaseResponse.success(fundTypeConfigService.getByCode(code));
    }
    
    /**
     * 创建资金类型配置
     */
    @PostMapping
    @RequiresPermission("fund:type-config:add")
    public BaseResponse<FundTypeConfig> create(@RequestBody FundTypeConfig config) {
        fundTypeConfigService.save(config);
        return BaseResponse.success(config);
    }
    
    /**
     * 更新资金类型配置
     */
    @PutMapping("/{id}")
    @RequiresPermission("fund:type-config:edit")
    public BaseResponse<Void> update(@PathVariable Long id, @RequestBody FundTypeConfig config) {
        config.setId(id);
        fundTypeConfigService.updateById(config);
        return BaseResponse.success(null);
    }
    
    /**
     * 删除资金类型配置
     */
    @DeleteMapping("/{id}")
    @RequiresPermission("fund:type-config:delete")
    public BaseResponse<Void> delete(@PathVariable Long id) {
        fundTypeConfigService.removeById(id);
        return BaseResponse.success(null);
    }
    
    /**
     * 初始化预设币种数据
     */
    @PostMapping("/init-default")
    @RequiresPermission("fund:type-config:add")
    public BaseResponse<Map<String, Object>> initDefault() {
        int count = fundTypeConfigService.initDefaultCurrencies();
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("count", count);
        result.put("message", "成功初始化 " + count + " 个币种");
        return BaseResponse.success(result);
    }
    
    /**
     * 批量导入币种数据
     */
    @PostMapping("/batch-import")
    @RequiresPermission("fund:type-config:add")
    public BaseResponse<Map<String, Object>> batchImport(@RequestBody List<FundTypeConfig> configs) {
        int count = fundTypeConfigService.batchImport(configs);
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("count", count);
        result.put("message", "成功导入 " + count + " 个币种");
        return BaseResponse.success(result);
    }
}
