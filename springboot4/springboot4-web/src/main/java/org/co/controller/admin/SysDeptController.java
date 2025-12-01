package org.co.controller.admin;

import org.co.common.dto.BaseResponse;
import org.co.framework.annotation.RequiresPermission;
import org.co.framework.entity.SysDept;
import org.co.service.SysDeptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统部门控制（后台管理）
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/admin/system/depts")
public class SysDeptController {
    
    @Autowired
    private SysDeptService sysDeptService;
    
    /**
     * 获取部门树形列表
     */
    @GetMapping("/tree")
    @RequiresPermission("system:dept:query")
    public BaseResponse<List<SysDept>> getDeptTree() {
        List<SysDept> tree = sysDeptService.getDeptTree();
        return BaseResponse.success(tree);
    }
    
    /**
     * 获取所有部门列表（平铺）
     */
    @GetMapping
    @RequiresPermission("system:dept:query")
    public BaseResponse<List<SysDept>> getAllDepts() {
        List<SysDept> depts = sysDeptService.list();
        return BaseResponse.success(depts);
    }
    
    /**
     * 根据ID获取部门
     */
    @GetMapping("/{id}")
    @RequiresPermission("system:dept:query")
    public BaseResponse<SysDept> getDeptById(@PathVariable Long id) {
        SysDept dept = sysDeptService.getById(id);
        return BaseResponse.success(dept);
    }
    
    /**
     * 根据父部门ID获取子部门列表
     */
    @GetMapping("/parent/{parentId}")
    @RequiresPermission("system:dept:query")
    public BaseResponse<List<SysDept>> getChildrenByParentId(@PathVariable Long parentId) {
        List<SysDept> children = sysDeptService.getChildrenByParentId(parentId);
        return BaseResponse.success(children);
    }
    
    /**
     * 创建部门
     */
    @PostMapping
    @RequiresPermission("system:dept:add")
    public BaseResponse<SysDept> createDept(@RequestBody SysDept dept) {
        sysDeptService.save(dept);
        return BaseResponse.success(dept);
    }
    
    /**
     * 更新部门
     */
    @PutMapping("/{id}")
    @RequiresPermission("system:dept:edit")
    public BaseResponse<SysDept> updateDept(@PathVariable Long id, @RequestBody SysDept dept) {
        // 检查是否将父部门设置为自己的子部门
        if (dept.getParentId() != null && dept.getParentId().equals(id)) {
            return BaseResponse.error(400, "不能将父部门设置为自己");
        }
        
        // 检查是否将父部门设置为自己的子部门（递归检查）
        List<Long> childrenIds = sysDeptService.getDeptAndChildrenIds(id);
        if (dept.getParentId() != null && childrenIds.contains(dept.getParentId())) {
            return BaseResponse.error(400, "不能将父部门设置为自己的子部门");
        }
        
        dept.setId(id);
        sysDeptService.updateById(dept);
        return BaseResponse.success(dept);
    }
    
    /**
     * 删除部门
     */
    @DeleteMapping("/{id}")
    @RequiresPermission("system:dept:delete")
    public BaseResponse<Void> deleteDept(@PathVariable Long id) {
        // 检查是否有子部门
        List<SysDept> children = sysDeptService.getChildrenByParentId(id);
        if (!children.isEmpty()) {
            return BaseResponse.error(400, "该部门下存在子部门，无法删除");
        }
        
        sysDeptService.removeById(id);
        return BaseResponse.success(null);
    }
}

