package org.co.service;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.stats.CacheStats;
import org.co.framework.util.LocalCacheUtil;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 缓存管理服务
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface CacheManageService {
    
    /**
     * 获取所有缓存名称列表
     * 
     * @return 缓存名称列表
     */
    List<String> getAllCacheNames();
    
    /**
     * 获取缓存统计信息
     * 
     * @param cacheName 缓存名称（null 表示默认缓存）
     * @return 缓存统计信息
     */
    Map<String, Object> getCacheStats(String cacheName);
    
    /**
     * 获取缓存键列表（分页）
     * 
     * @param cacheName 缓存名称（null 表示默认缓存）
     * @param pageNo 页码
     * @param pageSize 每页大小
     * @param keyword 关键字（可选，用于过滤键）
     * @return 缓存键列表和总数
     */
    Map<String, Object> getCacheKeys(String cacheName, Integer pageNo, Integer pageSize, String keyword);
    
    /**
     * 获取缓存值
     * 
     * @param cacheName 缓存名称（null 表示默认缓存）
     * @param key 缓存键
     * @return 缓存值
     */
    Object getCacheValue(String cacheName, String key);
    
    /**
     * 删除缓存键
     * 
     * @param cacheName 缓存名称（null 表示默认缓存）
     * @param key 缓存键
     */
    void removeCacheKey(String cacheName, String key);
    
    /**
     * 批量删除缓存键
     * 
     * @param cacheName 缓存名称（null 表示默认缓存）
     * @param keys 缓存键列表
     */
    void removeCacheKeys(String cacheName, List<String> keys);
    
    /**
     * 清空指定缓存
     * 
     * @param cacheName 缓存名称（null 表示默认缓存）
     */
    void clearCache(String cacheName);
    
    /**
     * 清空所有缓存
     */
    void clearAllCache();
}

