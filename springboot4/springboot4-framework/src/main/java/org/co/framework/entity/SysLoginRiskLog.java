package org.co.framework.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 登录风险记录实体类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_login_risk_log")
public class SysLoginRiskLog extends BaseEntity {
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 用户类型：admin-后台管理员，h5-H5用户
     */
    private String userType;
    
    /**
     * 风险类型：failed_count-频繁失败，ip_anomaly-IP异常，location_anomaly-异地登录，device_anomaly-设备异常
     */
    private String riskType;
    
    /**
     * 风险等级：1-低风险，2-中风险，3-高风险
     */
    private Integer riskLevel;
    
    /**
     * 风险详情（JSON格式，包含具体检测结果）
     */
    private String riskDetail;
    
    /**
     * IP地址
     */
    private String ip;
    
    /**
     * 地理位置
     */
    private String location;
    
    /**
     * 设备信息（JSON格式）
     */
    private String deviceInfo;
    
    /**
     * 处理状态：0-未处理，1-已处理
     */
    private Integer handleStatus;
    
    /**
     * 处理备注
     */
    private String handleRemark;
    
    /**
     * 处理人
     */
    private String handler;
    
    /**
     * 处理时间
     */
    private java.time.LocalDateTime handleTime;
}

