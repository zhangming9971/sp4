package org.co.framework.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户IP登录限制实体类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user_ip_limit")
public class SysUserIpLimit extends BaseEntity {
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 允许登录的IP地址（支持多个，用逗号分隔，支持CIDR格式）
     */
    private String allowedIps;
    
    /**
     * 限制类型：0-白名单（仅允许列表中的IP），1-黑名单（禁止列表中的IP）
     */
    private Integer limitType;
    
    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;
    
    /**
     * 备注
     */
    private String remark;
}

