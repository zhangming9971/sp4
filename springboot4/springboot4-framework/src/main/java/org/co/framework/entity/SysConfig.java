package org.co.framework.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统配置实体类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_config")
public class SysConfig extends BaseEntity {
    
    /**
     * 配置名称
     */
    private String name;
    
    /**
     * 配置键（唯一）
     */
    private String configKey;
    
    /**
     * 配置值
     */
    private String configValue;
    
    /**
     * 配置类型：1-字符串，2-数字，3-布尔值，4-JSON
     */
    private Integer configType;
    
    /**
     * 配置分组
     */
    private String configGroup;
    
    /**
     * 是否系统配置：0-否，1-是（系统配置不可删除）
     */
    private Integer isSystem;
    
    /**
     * 是否加密：0-否，1-是
     */
    private Integer isEncrypted;
    
    /**
     * 排序
     */
    private Integer sort;
    
    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;
    
    /**
     * 备注
     */
    private String remark;
}
