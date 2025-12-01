package org.co.framework.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户代理关系实体类
 * 用于关联后台用户（SysUser/代理）和前端用户（H5User）
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user_agent")
public class UserAgent extends BaseEntity {
    
    /**
     * 代理ID（关联agent表）
     */
    private Long agentId;
    
    /**
     * 代理名称（冗余字段，便于查询）
     */
    private String agentName;
    
    /**
     * 代理编码（冗余字段，便于查询）
     */
    private String agentCode;
    
    /**
     * 被代理用户ID（H5用户ID）
     */
    private Long userId;
    
    /**
     * 被代理用户名（冗余字段，便于查询）
     */
    private String username;
    
    /**
     * 代理层级：1-一级代理，2-二级代理，3-三级代理...
     */
    private Integer agentLevel;
    
    /**
     * 上级代理ID（如果存在多级代理）
     */
    private Long parentAgentId;
    
    /**
     * 邀请码（用于建立代理关系）
     */
    private String inviteCode;
    
    /**
     * 代理关系状态：0-已解除，1-正常
     */
    private Integer status;
    
    /**
     * 绑定时间
     */
    private java.time.LocalDateTime bindTime;
    
    /**
     * 解除时间
     */
    private java.time.LocalDateTime unbindTime;
    
    /**
     * 备注
     */
    private String remark;
}
