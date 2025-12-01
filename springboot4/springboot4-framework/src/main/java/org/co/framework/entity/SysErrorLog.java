package org.co.framework.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统错误日志实体类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_error_log")
public class SysErrorLog extends BaseEntity {
    
    /**
     * 用户ID（未登录时为null）
     */
    private Long userId;
    
    /**
     * 用户名（未登录时为null）
     */
    private String username;
    
    /**
     * 错误类型（EXCEPTION, ERROR, WARNING等）
     */
    private String errorType;
    
    /**
     * 错误消息
     */
    private String errorMessage;
    
    /**
     * 错误堆栈
     */
    private String errorStack;
    
    /**
     * 请求方法（GET, POST, PUT, DELETE等）
     */
    private String method;
    
    /**
     * 请求URL
     */
    private String url;
    
    /**
     * 请求参数
     */
    private String params;
    
    /**
     * IP地址
     */
    private String ip;
    
    /**
     * 用户代理
     */
    private String userAgent;
    
    /**
     * 处理状态：0-未处理，1-已处理
     */
    private Integer handleStatus;
    
    /**
     * 处理人
     */
    private String handler;
    
    /**
     * 处理时间
     */
    private java.time.LocalDateTime handleTime;
    
    /**
     * 处理备注
     */
    private String handleRemark;
}
