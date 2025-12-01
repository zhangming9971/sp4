package org.co.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.co.framework.entity.SysDept;
import org.co.service.SysDeptService;
import org.co.service.mapper.SysDeptMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 系统部门服务实现类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class SysDeptServiceImpl extends ServiceImpl<SysDeptMapper, SysDept> implements SysDeptService {
    
    @Override
    public List<SysDept> getDeptTree() {
        // 查询所有未删除的部门
        List<SysDept> allDepts = this.list(
            new LambdaQueryWrapper<SysDept>()
                .eq(SysDept::getDeleted, 0)
                .eq(SysDept::getStatus, 1)
                .orderByAsc(SysDept::getSort)
        );
        
        // 构建树形结构
        return buildTree(allDepts, 0L);
    }
    
    @Override
    public List<SysDept> getChildrenByParentId(Long parentId) {
        return this.list(
            new LambdaQueryWrapper<SysDept>()
                .eq(SysDept::getParentId, parentId)
                .eq(SysDept::getDeleted, 0)
                .eq(SysDept::getStatus, 1)
                .orderByAsc(SysDept::getSort)
        );
    }
    
    @Override
    public List<Long> getDeptAndChildrenIds(Long deptId) {
        List<Long> deptIds = new ArrayList<>();
        deptIds.add(deptId);
        
        // 递归获取所有子部门ID
        List<SysDept> children = getChildrenByParentId(deptId);
        for (SysDept child : children) {
            deptIds.addAll(getDeptAndChildrenIds(child.getId()));
        }
        
        return deptIds;
    }
    
    /**
     * 构建树形结构
     * 
     * @param allDepts 所有部门列表
     * @param parentId 父部门ID
     * @return 树形结构列表
     */
    private List<SysDept> buildTree(List<SysDept> allDepts, Long parentId) {
        List<SysDept> tree = new ArrayList<>();
        
        for (SysDept dept : allDepts) {
            if (dept.getParentId() != null && dept.getParentId().equals(parentId)) {
                List<SysDept> children = buildTree(allDepts, dept.getId());
                dept.setChildren(children);
                tree.add(dept);
            }
        }
        
        return tree;
    }
}

