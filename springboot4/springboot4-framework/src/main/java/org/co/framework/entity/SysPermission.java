package org.co.framework.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 权限实体类（菜单/按钮）
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_permission")
public class SysPermission extends BaseEntity {
    
    /**
     * 父级ID（0表示顶级）
     */
    private Long parentId;
    
    /**
     * 权限名称
     */
    private String name;
    
    /**
     * 权限编码（唯一）
     */
    private String code;
    
    /**
     * 类型：1-菜单，2-按钮
     */
    private Integer type;
    
    /**
     * 路由路径（菜单）
     */
    private String path;
    
    /**
     * 组件路径（菜单）
     */
    private String component;
    
    /**
     * 图标
     */
    private String icon;
    
    /**
     * 排序
     */
    private Integer sort;
    
    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;
    
    /**
     * 是否可见：0-隐藏，1-显示
     */
    private Integer visible;
    
    /**
     * 是否缓存：0-不缓存，1-缓存
     */
    private Integer keepAlive;
    
    /**
     * 备注
     */
    private String remark;
    
    /**
     * 子权限列表（用于树形结构，非数据库字段）
     */
    @TableField(exist = false)
    private List<SysPermission> children;
}
