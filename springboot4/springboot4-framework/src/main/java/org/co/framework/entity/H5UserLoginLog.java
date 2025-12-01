package org.co.framework.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * H5用户登录日志实体类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("h5_user_login_log")
public class H5UserLoginLog extends BaseEntity {
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 登录账号（可能是用户名、邮箱或手机号）
     */
    private String account;
    
    /**
     * 登录方式：username-用户名，email-邮箱，phone-手机号
     */
    private String loginType;
    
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
