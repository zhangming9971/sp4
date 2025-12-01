package org.co.framework.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 登录风险配置实体类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_login_risk_config")
public class SysLoginRiskConfig extends BaseEntity {
    
    /**
     * 配置键（唯一）
     */
    private String configKey;
    
    /**
     * 配置值（JSON格式或普通字符串）
     */
    private String configValue;
    
    /**
     * 配置描述
     */
    private String description;
    
    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;
    
    /**
     * 配置类型：threshold-阈值，list-列表（IP白名单/黑名单等），switch-开关
     */
    private String configType;
}

