package org.co.service;

import org.co.framework.entity.SysLoginRiskLog;

import java.util.List;
import java.util.Map;

/**
 * 登录风险控制服务接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface LoginRiskControlService {
    
    /**
     * 检查登录风险
     * 
     * @param userId 用户ID（登录失败时为null）
     * @param username 用户名
     * @param ip IP地址
     * @param userAgent User-Agent
     * @param userType 用户类型：admin-后台管理员，h5-H5用户
     * @return 风险检测结果，包含风险等级和风险原因列表
     */
    Map<String, Object> checkLoginRisk(Long userId, String username, String ip, String userAgent, String userType);
    
    /**
     * 检查失败登录次数
     * 
     * @param username 用户名
     * @param userType 用户类型
     * @return 失败次数
     */
    int checkFailedLoginCount(String username, String userType);
    
    /**
     * 检查IP异常
     * 
     * @param userId 用户ID
     * @param ip 当前IP
     * @param userType 用户类型
     * @return 是否异常
     */
    boolean checkIpAnomaly(Long userId, String ip, String userType);
    
    /**
     * 检查异地登录
     * 
     * @param userId 用户ID
     * @param ip 当前IP
     * @param userType 用户类型
     * @return 是否异地登录
     */
    boolean checkLocationAnomaly(Long userId, String ip, String userType);
    
    /**
     * 检查设备异常
     * 
     * @param userId 用户ID
     * @param userAgent User-Agent
     * @param userType 用户类型
     * @return 是否设备异常
     */
    boolean checkDeviceAnomaly(Long userId, String userAgent, String userType);
    
    /**
     * 锁定账户
     * 
     * @param userId 用户ID
     * @param username 用户名
     * @param reason 锁定原因
     * @param lockDurationSeconds 锁定时长（秒）
     */
    void lockAccount(Long userId, String username, String reason, long lockDurationSeconds);
    
    /**
     * 解锁账户
     * 
     * @param userId 用户ID
     * @param username 用户名
     */
    void unlockAccount(Long userId, String username);
    
    /**
     * 检查账户是否被锁定
     * 
     * @param userId 用户ID
     * @param username 用户名
     * @return 是否被锁定
     */
    boolean isAccountLocked(Long userId, String username);
    
    /**
     * 记录风险日志
     * 
     * @param riskLog 风险日志对象
     */
    void recordRiskLog(SysLoginRiskLog riskLog);
    
    /**
     * 获取风险配置值
     * 
     * @param configKey 配置键
     * @param defaultValue 默认值
     * @return 配置值
     */
    String getRiskConfig(String configKey, String defaultValue);
    
    /**
     * 获取风险配置值（布尔类型）
     * 
     * @param configKey 配置键
     * @param defaultValue 默认值
     * @return 配置值
     */
    boolean getRiskConfigBoolean(String configKey, boolean defaultValue);
    
    /**
     * 获取风险配置值（整数类型）
     * 
     * @param configKey 配置键
     * @param defaultValue 默认值
     * @return 配置值
     */
    int getRiskConfigInt(String configKey, int defaultValue);
    
    /**
     * 获取IP白名单
     * 
     * @return IP白名单列表
     */
    List<String> getIpWhitelist();
    
    /**
     * 获取IP黑名单
     * 
     * @return IP黑名单列表
     */
    List<String> getIpBlacklist();
    
    /**
     * 增加失败登录次数
     * 
     * @param username 用户名
     * @param userType 用户类型
     */
    void incrementFailedLoginCount(String username, String userType);
    
    /**
     * 清除失败登录次数（登录成功时调用）
     * 
     * @param username 用户名
     * @param userType 用户类型
     */
    void clearFailedLoginCount(String username, String userType);
}

