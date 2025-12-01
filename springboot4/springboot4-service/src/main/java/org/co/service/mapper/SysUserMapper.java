package org.co.service.mapper;

import org.co.framework.entity.SysUser;
import org.co.framework.mybatis.core.mapper.BaseMapperX;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统用户 Mapper 接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Mapper
public interface SysUserMapper extends BaseMapperX<SysUser> {
    
    // 注意：以下方法已改为在 Service 层使用 Java 代码实现（SysUserServiceImpl），
    // 避免 IllegalSQLInnerInterceptor 在解析 JOIN 查询时误判索引使用情况
    
    // /**
    //  * 根据用户ID查询角色列表
    //  * 
    //  * @param userId 用户ID
    //  * @return 角色编码列表
    //  */
    // List<String> selectRoleCodesByUserId(@Param("userId") Long userId);
    
    // /**
    //  * 根据用户ID查询权限列表
    //  * 
    //  * @param userId 用户ID
    //  * @return 权限编码列表
    //  */
    // List<String> selectPermissionCodesByUserId(@Param("userId") Long userId);
}


