package org.co.service.impl;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.stats.CacheStats;
import org.co.framework.util.LocalCacheUtil;
import org.co.service.CacheManageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.lang.reflect.Method;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 缓存管理服务实现
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class CacheManageServiceImpl implements CacheManageService {
    
    private static final Logger log = LoggerFactory.getLogger(CacheManageServiceImpl.class);
    
    @Override
    public List<String> getAllCacheNames() {
        List<String> cacheNames = new ArrayList<>();
        cacheNames.add("default"); // 默认缓存
        cacheNames.addAll(LocalCacheUtil.getAllCacheNames());
        return cacheNames;
    }
    
    @Override
    public Map<String, Object> getCacheStats(String cacheName) {
        Map<String, Object> stats = new HashMap<>();
        
        Cache<String, Object> cache = getCache(cacheName);
        if (cache == null) {
            stats.put("exists", false);
            return stats;
        }
        
        CacheStats cacheStats = cache.stats();
        stats.put("exists", true);
        stats.put("hitCount", cacheStats.hitCount());
        stats.put("missCount", cacheStats.missCount());
        stats.put("loadCount", cacheStats.loadCount());
        stats.put("evictionCount", cacheStats.evictionCount());
        stats.put("hitRate", cacheStats.hitRate());
        stats.put("missRate", cacheStats.missRate());
        stats.put("loadSuccessCount", cacheStats.loadSuccessCount());
        stats.put("loadFailureCount", cacheStats.loadFailureCount());
        stats.put("totalLoadTime", cacheStats.totalLoadTime());
        stats.put("averageLoadPenalty", cacheStats.averageLoadPenalty());
        
        // 获取缓存大小（通过反射获取）
        try {
            long size = getCacheSize(cache);
            stats.put("size", size);
        } catch (Exception e) {
            log.warn("获取缓存大小失败: {}", e.getMessage());
            stats.put("size", -1);
        }
        
        return stats;
    }
    
    @Override
    public Map<String, Object> getCacheKeys(String cacheName, Integer pageNo, Integer pageSize, String keyword) {
        Map<String, Object> result = new HashMap<>();
        
        Cache<String, Object> cache = getCache(cacheName);
        if (cache == null) {
            result.put("list", Collections.emptyList());
            result.put("total", 0);
            return result;
        }
        
        // 获取所有缓存键（通过反射）
        List<String> allKeys = new ArrayList<>();
        try {
            allKeys = getAllCacheKeys(cache);
        } catch (Exception e) {
            log.warn("获取缓存键列表失败: {}", e.getMessage());
        }
        
        // 关键字过滤
        if (keyword != null && !keyword.trim().isEmpty()) {
            String lowerKeyword = keyword.toLowerCase();
            allKeys = allKeys.stream()
                    .filter(key -> key.toLowerCase().contains(lowerKeyword))
                    .collect(Collectors.toList());
        }
        
        // 分页
        int total = allKeys.size();
        int start = (pageNo - 1) * pageSize;
        int end = Math.min(start + pageSize, total);
        List<String> pagedKeys = start < total ? allKeys.subList(start, end) : Collections.emptyList();
        
        result.put("list", pagedKeys);
        result.put("total", total);
        
        return result;
    }
    
    @Override
    public Object getCacheValue(String cacheName, String key) {
        if (cacheName == null || "default".equals(cacheName)) {
            return LocalCacheUtil.get(key);
        } else {
            return LocalCacheUtil.get(cacheName, key);
        }
    }
    
    @Override
    public void removeCacheKey(String cacheName, String key) {
        if (cacheName == null || "default".equals(cacheName)) {
            LocalCacheUtil.remove(key);
        } else {
            LocalCacheUtil.remove(cacheName, key);
        }
    }
    
    @Override
    public void removeCacheKeys(String cacheName, List<String> keys) {
        if (keys == null || keys.isEmpty()) {
            return;
        }
        for (String key : keys) {
            removeCacheKey(cacheName, key);
        }
    }
    
    @Override
    public void clearCache(String cacheName) {
        if (cacheName == null || "default".equals(cacheName)) {
            LocalCacheUtil.clear();
        } else {
            LocalCacheUtil.clear(cacheName);
        }
    }
    
    @Override
    public void clearAllCache() {
        // 清空默认缓存
        LocalCacheUtil.clear();
        
        // 清空所有自定义缓存
        Collection<String> cacheNames = LocalCacheUtil.getAllCacheNames();
        for (String cacheName : cacheNames) {
            LocalCacheUtil.clear(cacheName);
        }
    }
    
    /**
     * 获取缓存实例
     * 
     * @param cacheName 缓存名称（null 或 "default" 表示默认缓存）
     * @return 缓存实例
     */
    private Cache<String, Object> getCache(String cacheName) {
        if (cacheName == null || "default".equals(cacheName)) {
            // 通过反射获取默认缓存
            try {
                java.lang.reflect.Field field = LocalCacheUtil.class.getDeclaredField("DEFAULT_CACHE");
                field.setAccessible(true);
                return (Cache<String, Object>) field.get(null);
            } catch (Exception e) {
                log.error("获取默认缓存失败", e);
                return null;
            }
        } else {
            return LocalCacheUtil.getCache(cacheName);
        }
    }
    
    /**
     * 获取缓存大小
     * 
     * @param cache 缓存实例
     * @return 缓存大小
     */
    private long getCacheSize(Cache<String, Object> cache) {
        try {
            // Caffeine Cache 的 estimatedSize() 方法
            Method method = cache.getClass().getMethod("estimatedSize");
            return (Long) method.invoke(cache);
        } catch (Exception e) {
            log.warn("获取缓存大小失败: {}", e.getMessage());
            return -1;
        }
    }
    
    /**
     * 获取所有缓存键
     * 
     * @param cache 缓存实例
     * @return 缓存键列表
     */
    @SuppressWarnings("unchecked")
    private List<String> getAllCacheKeys(Cache<String, Object> cache) {
        List<String> keys = new ArrayList<>();
        try {
            // Caffeine Cache 的 asMap() 方法返回所有键值对的视图
            // 注意：asMap() 返回的是缓存的实时视图，性能较好
            Map<String, Object> cacheMap = cache.asMap();
            keys.addAll(cacheMap.keySet());
        } catch (Exception e) {
            log.warn("获取缓存键列表失败: {}", e.getMessage());
        }
        return keys;
    }
}

