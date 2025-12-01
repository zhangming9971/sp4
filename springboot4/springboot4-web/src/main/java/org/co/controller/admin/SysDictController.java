package org.co.controller.admin;

import org.co.common.dto.BaseResponse;
import org.co.framework.annotation.RequiresPermission;
import org.co.framework.entity.SysDict;
import org.co.service.SysDictService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统字典类型控制（后台管理）
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/admin/system/dicts")
public class SysDictController {
    
    @Autowired
    private SysDictService sysDictService;
    
    /**
     * 获取所有字典类型
     */
    @GetMapping
    @RequiresPermission("system:dict:query")
    public BaseResponse<List<SysDict>> getAllDicts() {
        List<SysDict> dicts = sysDictService.list();
        return BaseResponse.success(dicts);
    }
    
    /**
     * 获取所有启用的字典类型
     */
    @GetMapping("/enabled")
    @RequiresPermission("system:dict:query")
    public BaseResponse<List<SysDict>> getEnabledDicts() {
        List<SysDict> dicts = sysDictService.getEnabledList();
        return BaseResponse.success(dicts);
    }
    
    /**
     * 根据ID获取字典类型
     */
    @GetMapping("/{id}")
    @RequiresPermission("system:dict:query")
    public BaseResponse<SysDict> getDictById(@PathVariable Long id) {
        SysDict dict = sysDictService.getById(id);
        return BaseResponse.success(dict);
    }
    
    /**
     * 根据编码获取字典类型
     */
    @GetMapping("/code/{code}")
    @RequiresPermission("system:dict:query")
    public BaseResponse<SysDict> getDictByCode(@PathVariable String code) {
        SysDict dict = sysDictService.getByCode(code);
        return BaseResponse.success(dict);
    }
    
    /**
     * 创建字典类型
     */
    @PostMapping
    @RequiresPermission("system:dict:add")
    public BaseResponse<SysDict> createDict(@RequestBody SysDict dict) {
        sysDictService.save(dict);
        return BaseResponse.success(dict);
    }
    
    /**
     * 更新字典类型
     */
    @PutMapping("/{id}")
    @RequiresPermission("system:dict:edit")
    public BaseResponse<SysDict> updateDict(@PathVariable Long id, @RequestBody SysDict dict) {
        dict.setId(id);
        sysDictService.updateById(dict);
        return BaseResponse.success(dict);
    }
    
    /**
     * 删除字典类型
     */
    @DeleteMapping("/{id}")
    @RequiresPermission("system:dict:delete")
    public BaseResponse<Void> deleteDict(@PathVariable Long id) {
        sysDictService.removeById(id);
        return BaseResponse.success(null);
    }
}

