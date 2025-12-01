package org.co.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.co.framework.entity.SysLoginRiskConfig;
import org.co.framework.entity.SysLoginRiskLog;
import org.co.framework.entity.SysUserLoginLog;
import org.co.framework.util.DeviceInfoUtil;
import org.co.framework.util.IpLocationUtil;
import org.co.framework.util.LocalCacheUtil;
import org.co.service.LoginRiskControlService;
import org.co.service.SysLoginRiskConfigService;
import org.co.service.record.RecordService;
import org.co.service.record.enums.RecordType;
import org.co.service.mapper.SysLoginRiskConfigMapper;
import org.co.service.mapper.SysLoginRiskLogMapper;
import org.co.service.mapper.SysUserLoginLogMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 登录风险控制服务实现类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class LoginRiskControlServiceImpl implements LoginRiskControlService {
    
    private static final Logger log = LoggerFactory.getLogger(LoginRiskControlServiceImpl.class);
    
    // 缓存键前缀
    private static final String CACHE_PREFIX_LOCK = "login:lock:";
    private static final String CACHE_PREFIX_FAILED_COUNT = "login:failed:count:";
    private static final String CACHE_PREFIX_USER_IPS = "login:user:ips:";
    private static final String CACHE_PREFIX_USER_LOCATIONS = "login:user:locations:";
    private static final String CACHE_PREFIX_USER_DEVICES = "login:user:devices:";
    
    // 缓存名称
    private static final String CACHE_NAME_LOGIN_RISK = "login_risk";
    
    @Autowired
    private SysLoginRiskConfigMapper riskConfigMapper;
    
    @Autowired
    private SysLoginRiskLogMapper riskLogMapper;
    
    @Autowired
    private SysUserLoginLogMapper userLoginLogMapper;
    
    @Autowired
    private SysLoginRiskConfigService riskConfigService;
    
    @Autowired
    private RecordService recordService;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    // 初始化缓存
    {
        LocalCacheUtil.getOrCreateCache(CACHE_NAME_LOGIN_RISK, 10000, 3600);
    }
    
    @Override
    public Map<String, Object> checkLoginRisk(Long userId, String username, String ip, String userAgent, String userType) {
        Map<String, Object> result = new HashMap<>();
        List<String> riskReasons = new ArrayList<>();
        int maxRiskLevel = 0;
        
        // 1. 检查账户是否被锁定
        if (userId != null && isAccountLocked(userId, username)) {
            result.put("blocked", true);
            result.put("blockReason", "账户已被锁定，请稍后再试");
            result.put("riskLevel", 3);
            result.put("riskReasons", Collections.singletonList("账户锁定"));
            return result;
        }
        
        // 2. 检查失败登录次数（仅对登录失败时检查）
        if (userId == null) {
            int failedCount = checkFailedLoginCount(username, userType);
            int threshold = getRiskConfigInt("failed_login_threshold", 5);
            if (failedCount >= threshold) {
                riskReasons.add("频繁登录失败（" + failedCount + "次）");
                maxRiskLevel = Math.max(maxRiskLevel, 3);
                
                // 锁定账户
                long lockDuration = getRiskConfigInt("failed_login_lock_duration", 1800);
                if (userId == null) {
                    // 登录失败时，通过用户名锁定（需要查询用户ID）
                    // 这里简化处理，使用缓存记录锁定状态
                    String lockKey = CACHE_PREFIX_LOCK + userType + ":" + username;
                    LocalCacheUtil.put(CACHE_NAME_LOGIN_RISK, lockKey, System.currentTimeMillis() + lockDuration * 1000);
                }
            }
        }
        
        // 3. 检查IP异常（仅对登录成功时检查）
        if (userId != null && getRiskConfigBoolean("ip_anomaly_enabled", true)) {
            boolean ipAnomaly = checkIpAnomaly(userId, ip, userType);
            if (ipAnomaly) {
                riskReasons.add("IP异常");
                maxRiskLevel = Math.max(maxRiskLevel, getRiskConfigBoolean("ip_anomaly_block", false) ? 3 : 2);
            }
        }
        
        // 4. 检查异地登录（仅对登录成功时检查）
        if (userId != null && getRiskConfigBoolean("location_anomaly_enabled", true)) {
            boolean locationAnomaly = checkLocationAnomaly(userId, ip, userType);
            if (locationAnomaly) {
                riskReasons.add("异地登录");
                maxRiskLevel = Math.max(maxRiskLevel, getRiskConfigBoolean("location_anomaly_block", false) ? 3 : 2);
            }
        }
        
        // 5. 检查设备异常（仅对登录成功时检查）
        if (userId != null && getRiskConfigBoolean("device_anomaly_enabled", true)) {
            boolean deviceAnomaly = checkDeviceAnomaly(userId, userAgent, userType);
            if (deviceAnomaly) {
                riskReasons.add("设备异常");
                maxRiskLevel = Math.max(maxRiskLevel, getRiskConfigBoolean("device_anomaly_block", false) ? 3 : 1);
            }
        }
        
        result.put("blocked", maxRiskLevel >= 3 && (
                (userId != null && getRiskConfigBoolean("ip_anomaly_block", false) && riskReasons.contains("IP异常")) ||
                (userId != null && getRiskConfigBoolean("location_anomaly_block", false) && riskReasons.contains("异地登录")) ||
                (userId != null && getRiskConfigBoolean("device_anomaly_block", false) && riskReasons.contains("设备异常"))
        ));
        result.put("riskLevel", maxRiskLevel);
        result.put("riskReasons", riskReasons);
        
        return result;
    }
    
    @Override
    public int checkFailedLoginCount(String username, String userType) {
        try {
            String cacheKey = CACHE_PREFIX_FAILED_COUNT + userType + ":" + username;
            Integer count = LocalCacheUtil.get(CACHE_NAME_LOGIN_RISK, cacheKey);
            return count != null ? count : 0;
        } catch (Exception e) {
            log.warn("检查失败登录次数失败: username={}, error={}", username, e.getMessage());
            return 0;
        }
    }
    
    /**
     * 增加失败登录次数
     */
    public void incrementFailedLoginCount(String username, String userType) {
        try {
            String cacheKey = CACHE_PREFIX_FAILED_COUNT + userType + ":" + username;
            int timeWindow = getRiskConfigInt("failed_login_time_window", 1800);
            
            Integer count = LocalCacheUtil.get(CACHE_NAME_LOGIN_RISK, cacheKey);
            if (count == null) {
                count = 0;
            }
            count++;
            
            LocalCacheUtil.put(CACHE_NAME_LOGIN_RISK, cacheKey, count);
            
            // 设置过期时间（通过缓存TTL实现）
            // 注意：LocalCacheUtil的put方法不直接支持TTL，这里简化处理
            // 实际应该使用带TTL的缓存操作
        } catch (Exception e) {
            log.warn("增加失败登录次数失败: username={}, error={}", username, e.getMessage());
        }
    }
    
    /**
     * 清除失败登录次数（登录成功时调用）
     */
    public void clearFailedLoginCount(String username, String userType) {
        try {
            String cacheKey = CACHE_PREFIX_FAILED_COUNT + userType + ":" + username;
            LocalCacheUtil.remove(CACHE_NAME_LOGIN_RISK, cacheKey);
        } catch (Exception e) {
            log.warn("清除失败登录次数失败: username={}, error={}", username, e.getMessage());
        }
    }
    
    @Override
    public boolean checkIpAnomaly(Long userId, String ip, String userType) {
        try {
            // 检查IP白名单和黑名单
            List<String> whitelist = getIpWhitelist();
            if (whitelist.contains(ip)) {
                return false; // 白名单IP，不异常
            }
            
            List<String> blacklist = getIpBlacklist();
            if (blacklist.contains(ip)) {
                return true; // 黑名单IP，异常
            }
            
            // 获取用户历史常用IP
            String cacheKey = CACHE_PREFIX_USER_IPS + userType + ":" + userId;
            String ipsJson = LocalCacheUtil.get(CACHE_NAME_LOGIN_RISK, cacheKey);
            Set<String> historyIps = new HashSet<>();
            
            if (ipsJson != null) {
                try {
                    historyIps = objectMapper.readValue(ipsJson, new TypeReference<Set<String>>() {});
                } catch (Exception e) {
                    log.warn("解析用户历史IP失败: userId={}, error={}", userId, e.getMessage());
                }
            }
            
            // 如果是新IP，记录为异常
            if (!historyIps.contains(ip) && !historyIps.isEmpty()) {
                // 更新历史IP列表（保留最近10个）
                historyIps.add(ip);
                if (historyIps.size() > 10) {
                    // 保留最近添加的10个
                    List<String> ipList = new ArrayList<>(historyIps);
                    historyIps = new HashSet<>(ipList.subList(Math.max(0, ipList.size() - 10), ipList.size()));
                }
                
                try {
                    String newIpsJson = objectMapper.writeValueAsString(historyIps);
                    LocalCacheUtil.put(CACHE_NAME_LOGIN_RISK, cacheKey, newIpsJson);
                } catch (Exception e) {
                    log.warn("保存用户历史IP失败: userId={}, error={}", userId, e.getMessage());
                }
                
                return true; // 新IP，异常
            } else if (historyIps.isEmpty()) {
                // 首次登录，记录IP
                historyIps.add(ip);
                try {
                    String newIpsJson = objectMapper.writeValueAsString(historyIps);
                    LocalCacheUtil.put(CACHE_NAME_LOGIN_RISK, cacheKey, newIpsJson);
                } catch (Exception e) {
                    log.warn("保存用户历史IP失败: userId={}, error={}", userId, e.getMessage());
                }
            }
            
            return false;
        } catch (Exception e) {
            log.warn("检查IP异常失败: userId={}, ip={}, error={}", userId, ip, e.getMessage());
            return false;
        }
    }
    
    @Override
    public boolean checkLocationAnomaly(Long userId, String ip, String userType) {
        try {
            // 获取当前IP的地理位置
            Map<String, String> currentLocation = IpLocationUtil.getLocation(ip);
            String currentLat = currentLocation.get("lat");
            String currentLon = currentLocation.get("lon");
            
            if (currentLat == null || currentLon == null || currentLat.isEmpty() || currentLon.isEmpty()) {
                return false; // 无法获取地理位置，不判定为异常
            }
            
            double currentLatDouble = Double.parseDouble(currentLat);
            double currentLonDouble = Double.parseDouble(currentLon);
            
            // 获取用户历史常用登录地点
            String cacheKey = CACHE_PREFIX_USER_LOCATIONS + userType + ":" + userId;
            String locationsJson = LocalCacheUtil.get(CACHE_NAME_LOGIN_RISK, cacheKey);
            List<Map<String, String>> historyLocations = new ArrayList<>();
            
            if (locationsJson != null) {
                try {
                    historyLocations = objectMapper.readValue(locationsJson, new TypeReference<List<Map<String, String>>>() {});
                } catch (Exception e) {
                    log.warn("解析用户历史位置失败: userId={}, error={}", userId, e.getMessage());
                }
            }
            
            // 计算与历史位置的距离
            int distanceThreshold = getRiskConfigInt("location_anomaly_distance", 1000);
            boolean isAnomaly = true;
            
            if (historyLocations.isEmpty()) {
                // 首次登录，记录位置
                historyLocations.add(currentLocation);
                isAnomaly = false;
            } else {
                // 检查是否在阈值范围内
                for (Map<String, String> historyLocation : historyLocations) {
                    String histLat = historyLocation.get("lat");
                    String histLon = historyLocation.get("lon");
                    
                    if (histLat != null && histLon != null && !histLat.isEmpty() && !histLon.isEmpty()) {
                        try {
                            double histLatDouble = Double.parseDouble(histLat);
                            double histLonDouble = Double.parseDouble(histLon);
                            double distance = IpLocationUtil.calculateDistance(
                                    currentLatDouble, currentLonDouble, histLatDouble, histLonDouble);
                            
                            if (distance <= distanceThreshold) {
                                isAnomaly = false; // 在阈值范围内，不异常
                                break;
                            }
                        } catch (Exception e) {
                            log.warn("计算距离失败: userId={}, error={}", userId, e.getMessage());
                        }
                    }
                }
                
                // 更新历史位置（保留最近5个）
                if (isAnomaly) {
                    historyLocations.add(currentLocation);
                    if (historyLocations.size() > 5) {
                        historyLocations = historyLocations.subList(historyLocations.size() - 5, historyLocations.size());
                    }
                }
            }
            
            // 保存更新后的历史位置
            try {
                String newLocationsJson = objectMapper.writeValueAsString(historyLocations);
                LocalCacheUtil.put(CACHE_NAME_LOGIN_RISK, cacheKey, newLocationsJson);
            } catch (Exception e) {
                log.warn("保存用户历史位置失败: userId={}, error={}", userId, e.getMessage());
            }
            
            return isAnomaly;
        } catch (Exception e) {
            log.warn("检查异地登录失败: userId={}, ip={}, error={}", userId, ip, e.getMessage());
            return false;
        }
    }
    
    @Override
    public boolean checkDeviceAnomaly(Long userId, String userAgent, String userType) {
        try {
            if (userAgent == null || userAgent.trim().isEmpty()) {
                return false;
            }
            
            // 解析设备信息
            Map<String, String> deviceInfo = DeviceInfoUtil.parseDeviceInfo(userAgent);
            String deviceType = deviceInfo.get("deviceType");
            String browser = deviceInfo.get("browser");
            String os = deviceInfo.get("os");
            
            // 生成设备指纹
            String deviceFingerprint = DeviceInfoUtil.generateDeviceFingerprint(userAgent, deviceType, browser, os);
            
            // 获取用户历史常用设备
            String cacheKey = CACHE_PREFIX_USER_DEVICES + userType + ":" + userId;
            String devicesJson = LocalCacheUtil.get(CACHE_NAME_LOGIN_RISK, cacheKey);
            Set<String> historyDevices = new HashSet<>();
            
            if (devicesJson != null) {
                try {
                    historyDevices = objectMapper.readValue(devicesJson, new TypeReference<Set<String>>() {});
                } catch (Exception e) {
                    log.warn("解析用户历史设备失败: userId={}, error={}", userId, e.getMessage());
                }
            }
            
            // 如果是新设备，记录为异常
            if (!historyDevices.contains(deviceFingerprint) && !historyDevices.isEmpty()) {
                // 更新历史设备列表（保留最近10个）
                historyDevices.add(deviceFingerprint);
                if (historyDevices.size() > 10) {
                    List<String> deviceList = new ArrayList<>(historyDevices);
                    historyDevices = new HashSet<>(deviceList.subList(Math.max(0, deviceList.size() - 10), deviceList.size()));
                }
                
                try {
                    String newDevicesJson = objectMapper.writeValueAsString(historyDevices);
                    LocalCacheUtil.put(CACHE_NAME_LOGIN_RISK, cacheKey, newDevicesJson);
                } catch (Exception e) {
                    log.warn("保存用户历史设备失败: userId={}, error={}", userId, e.getMessage());
                }
                
                return true; // 新设备，异常
            } else if (historyDevices.isEmpty()) {
                // 首次登录，记录设备
                historyDevices.add(deviceFingerprint);
                try {
                    String newDevicesJson = objectMapper.writeValueAsString(historyDevices);
                    LocalCacheUtil.put(CACHE_NAME_LOGIN_RISK, cacheKey, newDevicesJson);
                } catch (Exception e) {
                    log.warn("保存用户历史设备失败: userId={}, error={}", userId, e.getMessage());
                }
            }
            
            return false;
        } catch (Exception e) {
            log.warn("检查设备异常失败: userId={}, error={}", userId, e.getMessage());
            return false;
        }
    }
    
    @Override
    public void lockAccount(Long userId, String username, String reason, long lockDurationSeconds) {
        try {
            String lockKey = CACHE_PREFIX_LOCK + (userId != null ? userId : username);
            long lockUntil = System.currentTimeMillis() + lockDurationSeconds * 1000;
            LocalCacheUtil.put(CACHE_NAME_LOGIN_RISK, lockKey, lockUntil);
            
            log.info("账户已锁定: userId={}, username={}, reason={}, lockUntil={}", 
                    userId, username, reason, new Date(lockUntil));
        } catch (Exception e) {
            log.error("锁定账户失败: userId={}, username={}, error={}", userId, username, e.getMessage());
        }
    }
    
    @Override
    public void unlockAccount(Long userId, String username) {
        try {
            String lockKey = CACHE_PREFIX_LOCK + (userId != null ? userId : username);
            LocalCacheUtil.remove(CACHE_NAME_LOGIN_RISK, lockKey);
            
            log.info("账户已解锁: userId={}, username={}", userId, username);
        } catch (Exception e) {
            log.error("解锁账户失败: userId={}, username={}, error={}", userId, username, e.getMessage());
        }
    }
    
    @Override
    public boolean isAccountLocked(Long userId, String username) {
        try {
            String lockKey = CACHE_PREFIX_LOCK + (userId != null ? userId : username);
            Long lockUntil = LocalCacheUtil.get(CACHE_NAME_LOGIN_RISK, lockKey);
            
            if (lockUntil == null) {
                return false;
            }
            
            // 检查是否已过期
            if (System.currentTimeMillis() > lockUntil) {
                // 已过期，清除锁定
                LocalCacheUtil.remove(CACHE_NAME_LOGIN_RISK, lockKey);
                return false;
            }
            
            return true;
        } catch (Exception e) {
            log.warn("检查账户锁定状态失败: userId={}, username={}, error={}", userId, username, e.getMessage());
            return false;
        }
    }
    
    @Override
    public void recordRiskLog(SysLoginRiskLog riskLog) {
        // 使用统一记录服务记录风险日志（异步执行）
        recordService.record(RecordType.LOGIN_RISK_LOG, riskLog);
    }
    
    @Override
    public String getRiskConfig(String configKey, String defaultValue) {
        try {
            SysLoginRiskConfig config = riskConfigMapper.selectOne(
                    new LambdaQueryWrapper<SysLoginRiskConfig>()
                            .eq(SysLoginRiskConfig::getConfigKey, configKey)
                            .eq(SysLoginRiskConfig::getStatus, 1)
                            .last("LIMIT 1")
            );
            
            if (config != null && config.getConfigValue() != null) {
                return config.getConfigValue();
            }
            
            return defaultValue;
        } catch (Exception e) {
            log.warn("获取风险配置失败: configKey={}, error={}", configKey, e.getMessage());
            return defaultValue;
        }
    }
    
    @Override
    public boolean getRiskConfigBoolean(String configKey, boolean defaultValue) {
        String value = getRiskConfig(configKey, String.valueOf(defaultValue));
        return "true".equalsIgnoreCase(value) || "1".equals(value);
    }
    
    @Override
    public int getRiskConfigInt(String configKey, int defaultValue) {
        try {
            String value = getRiskConfig(configKey, String.valueOf(defaultValue));
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            log.warn("解析风险配置整数失败: configKey={}, error={}", configKey, e.getMessage());
            return defaultValue;
        }
    }
    
    @Override
    public List<String> getIpWhitelist() {
        try {
            String value = getRiskConfig("ip_whitelist", "[]");
            return objectMapper.readValue(value, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            log.warn("获取IP白名单失败: error={}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    public List<String> getIpBlacklist() {
        try {
            String value = getRiskConfig("ip_blacklist", "[]");
            return objectMapper.readValue(value, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            log.warn("获取IP黑名单失败: error={}", e.getMessage());
            return new ArrayList<>();
        }
    }
}

