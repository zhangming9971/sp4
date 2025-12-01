package org.co.framework.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统用户（后台管理员）登录日志实体类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user_login_log")
public class SysUserLoginLog extends BaseEntity {
    
    /**
     * 用户ID（登录失败时为null）
     */
    private Long userId;
    
    /**
     * 用户名（登录失败时为null）
     */
    private String username;
    
    /**
     * 登录账号（用户名）
     */
    private String account;
    
    /**
     * 登录IP
     */
    private String loginIp;
    
    /**
     * 登录地点（根据IP解析）
     */
    private String loginLocation;
    
    /**
     * 用户代理
     */
    private String userAgent;
    
    /**
     * 设备类型：pc, mobile, tablet等
     */
    private String deviceType;
    
    /**
     * 浏览器类型
     */
    private String browser;
    
    /**
     * 操作系统
     */
    private String os;
    
    /**
     * 登录状态：0-失败，1-成功
     */
    private Integer status;
    
    /**
     * 失败原因（登录失败时记录）
     */
    private String failureReason;
    
    /**
     * 风险等级：0-正常，1-低风险，2-中风险，3-高风险
     */
    private Integer riskLevel;
    
    /**
     * 风险原因（多个原因用逗号分隔）
     */
    private String riskReason;
    
    /**
     * 登录时间
     */
    private java.time.LocalDateTime loginTime;
    
    /**
     * 登出时间
     */
    private java.time.LocalDateTime logoutTime;
    
    /**
     * 会话时长（秒）
     */
    private Long sessionDuration;
    
    /**
     * 备注
     */
    private String remark;
}

