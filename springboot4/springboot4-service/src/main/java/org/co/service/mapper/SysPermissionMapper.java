package org.co.service.mapper;

import org.co.framework.entity.SysPermission;
import org.co.framework.mybatis.core.mapper.BaseMapperX;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 权限 Mapper 接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Mapper
public interface SysPermissionMapper extends BaseMapperX<SysPermission> {
    
    // 注意：selectPermissionsByUserId 方法已改为在 Service 层使用 Java 代码实现（SysPermissionServiceImpl），
    // 避免 IllegalSQLInnerInterceptor 在解析 JOIN 查询时误判索引使用情况
    
    /**
     * 根据角色ID查询权限列表
     * 
     * @param roleId 角色ID
     * @return 权限列表
     */
    List<SysPermission> selectPermissionsByRoleId(@Param("roleId") Long roleId);
    
    /**
     * 查询所有菜单权限（树形结构）
     * 
     * @return 权限列表
     */
    List<SysPermission> selectMenuTree();
}
