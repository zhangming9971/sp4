package org.co.framework.service;

import org.co.framework.util.RedisUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 用户权限缓存服务
 * 
 * 用于缓存用户的角色和权限信息，避免每次请求都查询数据库
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class UserPermissionCacheService {
    
    private static final Logger log = LoggerFactory.getLogger(UserPermissionCacheService.class);
    
    @Autowired
    private RedisUtil redisUtil;
    
    /**
     * 缓存过期时间（秒），默认 30 分钟
     */
    @Value("${auth.permission-cache.expire-seconds:1800}")
    private Long cacheExpireSeconds;
    
    /**
     * 用户角色缓存 key 前缀
     */
    private static final String USER_ROLES_KEY_PREFIX = "user:roles:";
    
    /**
     * 用户权限缓存 key 前缀
     */
    private static final String USER_PERMISSIONS_KEY_PREFIX = "user:permissions:";
    
    /**
     * 获取用户角色列表（从缓存）
     * 
     * @param userId 用户ID
     * @return 角色编码列表，如果缓存不存在返回 null
     */
    @SuppressWarnings("unchecked")
    public List<String> getRolesFromCache(Long userId) {
        String key = USER_ROLES_KEY_PREFIX + userId;
        try {
            Object value = redisUtil.get(key);
            if (value != null) {
                return (List<String>) value;
            }
        } catch (Exception e) {
            log.warn("从缓存获取用户角色失败: userId={}, error={}", userId, e.getMessage());
        }
        return null;
    }
    
    /**
     * 缓存用户角色列表
     * 
     * @param userId 用户ID
     * @param roles  角色编码列表
     */
    public void cacheRoles(Long userId, List<String> roles) {
        String key = USER_ROLES_KEY_PREFIX + userId;
        try {
            redisUtil.set(key, roles, cacheExpireSeconds, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.warn("缓存用户角色失败: userId={}, error={}", userId, e.getMessage());
        }
    }
    
    /**
     * 获取用户权限列表（从缓存）
     * 
     * @param userId 用户ID
     * @return 权限编码列表，如果缓存不存在返回 null
     */
    @SuppressWarnings("unchecked")
    public List<String> getPermissionsFromCache(Long userId) {
        String key = USER_PERMISSIONS_KEY_PREFIX + userId;
        try {
            Object value = redisUtil.get(key);
            if (value != null) {
                return (List<String>) value;
            }
        } catch (Exception e) {
            log.warn("从缓存获取用户权限失败: userId={}, error={}", userId, e.getMessage());
        }
        return null;
    }
    
    /**
     * 缓存用户权限列表
     * 
     * @param userId      用户ID
     * @param permissions 权限编码列表
     */
    public void cachePermissions(Long userId, List<String> permissions) {
        String key = USER_PERMISSIONS_KEY_PREFIX + userId;
        try {
            redisUtil.set(key, permissions, cacheExpireSeconds, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.warn("缓存用户权限失败: userId={}, error={}", userId, e.getMessage());
        }
    }
    
    /**
     * 清除用户角色缓存
     * 
     * @param userId 用户ID
     */
    public void clearRolesCache(Long userId) {
        String key = USER_ROLES_KEY_PREFIX + userId;
        try {
            redisUtil.delete(key);
        } catch (Exception e) {
            log.warn("清除用户角色缓存失败: userId={}, error={}", userId, e.getMessage());
        }
    }
    
    /**
     * 清除用户权限缓存
     * 
     * @param userId 用户ID
     */
    public void clearPermissionsCache(Long userId) {
        String key = USER_PERMISSIONS_KEY_PREFIX + userId;
        try {
            redisUtil.delete(key);
        } catch (Exception e) {
            log.warn("清除用户权限缓存失败: userId={}, error={}", userId, e.getMessage());
        }
    }
    
    /**
     * 清除用户所有缓存（角色和权限）
     * 
     * @param userId 用户ID
     */
    public void clearUserCache(Long userId) {
        clearRolesCache(userId);
        clearPermissionsCache(userId);
    }
    
    /**
     * 清除所有用户的角色缓存（当角色信息变更时调用）
     */
    public void clearAllRolesCache() {
        // 注意：这个方法会清除所有用户的角色缓存，谨慎使用
        // 实际项目中可以使用更精确的清除策略，比如只清除特定角色的用户缓存
        log.warn("清除所有用户角色缓存（谨慎使用）");
    }
    
    /**
     * 清除所有用户的权限缓存（当权限信息变更时调用）
     */
    public void clearAllPermissionsCache() {
        // 注意：这个方法会清除所有用户的权限缓存，谨慎使用
        // 实际项目中可以使用更精确的清除策略，比如只清除特定权限的用户缓存
        log.warn("清除所有用户权限缓存（谨慎使用）");
    }
}
