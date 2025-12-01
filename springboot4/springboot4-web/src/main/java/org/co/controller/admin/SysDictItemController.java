package org.co.controller.admin;

import org.co.common.dto.BaseResponse;
import org.co.framework.annotation.RequiresPermission;
import org.co.framework.entity.SysDictItem;
import org.co.service.SysDictItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统字典项控制器（后台管理）
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/admin/system/dict-items")
public class SysDictItemController {
    
    @Autowired
    private SysDictItemService sysDictItemService;
    
    /**
     * 获取所有字典项
     */
    @GetMapping
    @RequiresPermission("system:dict:query")
    public BaseResponse<List<SysDictItem>> getAllDictItems() {
        List<SysDictItem> items = sysDictItemService.list();
        return BaseResponse.success(items);
    }
    
    /**
     * 根据字典编码获取字典项列表
     */
    @GetMapping("/dict-code/{dictCode}")
    @RequiresPermission("system:dict:query")
    public BaseResponse<List<SysDictItem>> getDictItemsByCode(@PathVariable String dictCode) {
        List<SysDictItem> items = sysDictItemService.getListByDictCode(dictCode);
        return BaseResponse.success(items);
    }
    
    /**
     * 根据字典编码获取启用的字典项列表
     */
    @GetMapping("/dict-code/{dictCode}/enabled")
    public BaseResponse<List<SysDictItem>> getEnabledDictItemsByCode(@PathVariable String dictCode) {
        List<SysDictItem> items = sysDictItemService.getEnabledListByDictCode(dictCode);
        return BaseResponse.success(items);
    }
    
    /**
     * 根据字典ID获取字典项列表
     */
    @GetMapping("/dict-id/{dictId}")
    @RequiresPermission("system:dict:query")
    public BaseResponse<List<SysDictItem>> getDictItemsByDictId(@PathVariable Long dictId) {
        List<SysDictItem> items = sysDictItemService.getListByDictId(dictId);
        return BaseResponse.success(items);
    }
    
    /**
     * 根据ID获取字典项
     */
    @GetMapping("/{id}")
    @RequiresPermission("system:dict:query")
    public BaseResponse<SysDictItem> getDictItemById(@PathVariable Long id) {
        SysDictItem item = sysDictItemService.getById(id);
        return BaseResponse.success(item);
    }
    
    /**
     * 创建字典项
     */
    @PostMapping
    @RequiresPermission("system:dict:add")
    public BaseResponse<SysDictItem> createDictItem(@RequestBody SysDictItem item) {
        sysDictItemService.save(item);
        return BaseResponse.success(item);
    }
    
    /**
     * 更新字典项
     */
    @PutMapping("/{id}")
    @RequiresPermission("system:dict:edit")
    public BaseResponse<SysDictItem> updateDictItem(@PathVariable Long id, @RequestBody SysDictItem item) {
        item.setId(id);
        sysDictItemService.updateById(item);
        return BaseResponse.success(item);
    }
    
    /**
     * 删除字典项
     */
    @DeleteMapping("/{id}")
    @RequiresPermission("system:dict:delete")
    public BaseResponse<Void> deleteDictItem(@PathVariable Long id) {
        sysDictItemService.removeById(id);
        return BaseResponse.success(null);
    }
}

