package org.co.framework.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 代理实体类
 * 存储代理的基本信息
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("agent")
public class Agent extends BaseEntity {
    
    /**
     * 代理名称
     */
    private String agentName;
    
    /**
     * 代理编码（唯一）
     */
    private String agentCode;
    
    /**
     * 关联的后台用户ID（SysUser的ID）
     */
    private Long sysUserId;
    
    /**
     * 关联的后台用户名（冗余字段）
     */
    private String sysUsername;
    
    /**
     * 代理邀请码（唯一，用于H5用户绑定）
     */
    private String inviteCode;
    
    /**
     * 代理等级：1-一级代理，2-二级代理，3-三级代理...
     */
    private Integer agentLevel;
    
    /**
     * 上级代理ID（如果存在多级代理）
     */
    private Long parentAgentId;
    
    /**
     * 联系人姓名
     */
    private String contactName;
    
    /**
     * 联系人电话
     */
    private String contactPhone;
    
    /**
     * 联系人邮箱
     */
    private String contactEmail;
    
    /**
     * 代理区域
     */
    private String region;
    
    /**
     * 代理类型：1-个人代理，2-企业代理
     */
    private Integer agentType;
    
    /**
     * 企业名称（企业代理时使用）
     */
    private String companyName;
    
    /**
     * 统一社会信用代码（企业代理时使用）
     */
    private String creditCode;
    
    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;
    
    /**
     * 备注
     */
    private String remark;
}
