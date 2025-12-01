package org.co.framework.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统访问日志实体类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_access_log")
public class SysAccessLog extends BaseEntity {
    
    /**
     * 用户ID（未登录时为null）
     */
    private Long userId;
    
    /**
     * 用户名（未登录时为null）
     */
    private String username;
    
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
     * 响应状态码
     */
    private Integer statusCode;
    
    /**
     * 执行时间（毫秒）
     */
    private Long executionTime;
    
    /**
     * IP地址
     */
    private String ip;
    
    /**
     * 用户代理
     */
    private String userAgent;
    
    /**
     * 请求来源
     */
    private String referer;
}
