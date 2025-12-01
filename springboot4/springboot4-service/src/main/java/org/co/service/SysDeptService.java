package org.co.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.co.framework.entity.SysDept;

import java.util.List;

/**
 * 系统部门服务接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface SysDeptService extends IService<SysDept> {
    
    /**
     * 获取部门树形列表
     * 
     * @return 部门树形列表
     */
    List<SysDept> getDeptTree();
    
    /**
     * 根据父部门ID获取子部门列表
     * 
     * @param parentId 父部门ID
     * @return 子部门列表
     */
    List<SysDept> getChildrenByParentId(Long parentId);
    
    /**
     * 获取部门及其所有子部门的ID列表
     * 
     * @param deptId 部门ID
     * @return 部门ID列表（包含自身）
     */
    List<Long> getDeptAndChildrenIds(Long deptId);
}

