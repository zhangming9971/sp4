package org.co.framework.util;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * 本地缓存工具类
 * 
 * 基于 Caffeine 实现的高性能本地缓存工具
 * 适用于不需要分布式共享的缓存场景
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public class LocalCacheUtil {
    
    private static final Logger log = LoggerFactory.getLogger(LocalCacheUtil.class);
    
    /**
     * 默认缓存实例（使用默认配置）
     */
    private static final Cache<String, Object> DEFAULT_CACHE = createCache(1000, Duration.ofMinutes(30));
    
    /**
     * 自定义缓存实例集合（key 为缓存名称）
     */
    private static final Map<String, Cache<String, Object>> CACHE_MAP = new ConcurrentHashMap<>();
    
    /**
     * 创建缓存实例
     * 
     * @param maximumSize 最大容量
     * @param expireAfterWrite 写入后过期时间
     * @return 缓存实例
     */
    public static Cache<String, Object> createCache(long maximumSize, Duration expireAfterWrite) {
        return Caffeine.newBuilder()
                .maximumSize(maximumSize)
                .expireAfterWrite(expireAfterWrite)
                .recordStats() // 启用统计
                .build();
    }
    
    /**
     * 创建缓存实例（带名称）
     * 
     * @param cacheName 缓存名称
     * @param maximumSize 最大容量
     * @param expireAfterWrite 写入后过期时间（秒）
     * @return 缓存实例
     */
    public static Cache<String, Object> createCache(String cacheName, long maximumSize, long expireAfterWriteSeconds) {
        Cache<String, Object> cache = createCache(maximumSize, Duration.ofSeconds(expireAfterWriteSeconds));
        CACHE_MAP.put(cacheName, cache);
        return cache;
    }
    
    /**
     * 获取缓存实例（如果不存在则创建）
     * 
     * @param cacheName 缓存名称
     * @param maximumSize 最大容量
     * @param expireAfterWriteSeconds 写入后过期时间（秒）
     * @return 缓存实例
     */
    public static Cache<String, Object> getOrCreateCache(String cacheName, long maximumSize, long expireAfterWriteSeconds) {
        return CACHE_MAP.computeIfAbsent(cacheName, 
            name -> createCache(maximumSize, Duration.ofSeconds(expireAfterWriteSeconds)));
    }
    
    /**
     * 获取指定名称的缓存实例
     * 
     * @param cacheName 缓存名称
     * @return 缓存实例，如果不存在返回 null
     */
    public static Cache<String, Object> getCache(String cacheName) {
        return CACHE_MAP.get(cacheName);
    }
    
    // ========== 默认缓存操作方法 ==========
    
    /**
     * 获取缓存值
     * 
     * @param key 缓存键
     * @return 缓存值，如果不存在返回 null
     */
    @SuppressWarnings("unchecked")
    public static <T> T get(String key) {
        try {
            Object value = DEFAULT_CACHE.getIfPresent(key);
            return value != null ? (T) value : null;
        } catch (Exception e) {
            log.warn("获取缓存失败: key={}, error={}", key, e.getMessage());
            return null;
        }
    }
    
    /**
     * 获取缓存值，如果不存在则通过函数加载
     * 
     * @param key 缓存键
     * @param mappingFunction 加载函数
     * @return 缓存值
     */
    @SuppressWarnings("unchecked")
    public static <T> T get(String key, Function<String, T> mappingFunction) {
        try {
            return (T) DEFAULT_CACHE.get(key, mappingFunction);
        } catch (Exception e) {
            log.warn("获取缓存失败: key={}, error={}", key, e.getMessage());
            return mappingFunction != null ? mappingFunction.apply(key) : null;
        }
    }
    
    /**
     * 设置缓存值
     * 
     * @param key 缓存键
     * @param value 缓存值
     */
    public static void put(String key, Object value) {
        try {
            DEFAULT_CACHE.put(key, value);
        } catch (Exception e) {
            log.warn("设置缓存失败: key={}, error={}", key, e.getMessage());
        }
    }
    
    /**
     * 删除缓存
     * 
     * @param key 缓存键
     */
    public static void remove(String key) {
        try {
            DEFAULT_CACHE.invalidate(key);
        } catch (Exception e) {
            log.warn("删除缓存失败: key={}, error={}", key, e.getMessage());
        }
    }
    
    /**
     * 批量删除缓存
     * 
     * @param keys 缓存键集合
     */
    public static void removeAll(Collection<String> keys) {
        try {
            DEFAULT_CACHE.invalidateAll(keys);
        } catch (Exception e) {
            log.warn("批量删除缓存失败: keys={}, error={}", keys, e.getMessage());
        }
    }
    
    /**
     * 清空所有缓存
     */
    public static void clear() {
        try {
            DEFAULT_CACHE.invalidateAll();
        } catch (Exception e) {
            log.warn("清空缓存失败: error={}", e.getMessage());
        }
    }
    
    /**
     * 判断缓存是否存在
     * 
     * @param key 缓存键
     * @return 如果存在返回 true，否则返回 false
     */
    public static boolean containsKey(String key) {
        return DEFAULT_CACHE.getIfPresent(key) != null;
    }
    
    /**
     * 获取缓存统计信息
     * 
     * @return 统计信息字符串
     */
    public static String getStats() {
        return DEFAULT_CACHE.stats().toString();
    }
    
    // ========== 指定缓存名称的操作方法 ==========
    
    /**
     * 获取指定缓存的值
     * 
     * @param cacheName 缓存名称
     * @param key 缓存键
     * @return 缓存值，如果不存在返回 null
     */
    @SuppressWarnings("unchecked")
    public static <T> T get(String cacheName, String key) {
        Cache<String, Object> cache = getCache(cacheName);
        if (cache == null) {
            log.warn("缓存不存在: cacheName={}", cacheName);
            return null;
        }
        try {
            Object value = cache.getIfPresent(key);
            return value != null ? (T) value : null;
        } catch (Exception e) {
            log.warn("获取缓存失败: cacheName={}, key={}, error={}", cacheName, key, e.getMessage());
            return null;
        }
    }
    
    /**
     * 获取指定缓存的值，如果不存在则通过函数加载
     * 
     * @param cacheName 缓存名称
     * @param key 缓存键
     * @param mappingFunction 加载函数
     * @return 缓存值
     */
    @SuppressWarnings("unchecked")
    public static <T> T get(String cacheName, String key, Function<String, T> mappingFunction) {
        Cache<String, Object> cache = getCache(cacheName);
        if (cache == null) {
            log.warn("缓存不存在: cacheName={}", cacheName);
            return mappingFunction != null ? mappingFunction.apply(key) : null;
        }
        try {
            return (T) cache.get(key, mappingFunction);
        } catch (Exception e) {
            log.warn("获取缓存失败: cacheName={}, key={}, error={}", cacheName, key, e.getMessage());
            return mappingFunction != null ? mappingFunction.apply(key) : null;
        }
    }
    
    /**
     * 设置指定缓存的值
     * 
     * @param cacheName 缓存名称
     * @param key 缓存键
     * @param value 缓存值
     */
    public static void put(String cacheName, String key, Object value) {
        Cache<String, Object> cache = getCache(cacheName);
        if (cache == null) {
            log.warn("缓存不存在: cacheName={}", cacheName);
            return;
        }
        try {
            cache.put(key, value);
        } catch (Exception e) {
            log.warn("设置缓存失败: cacheName={}, key={}, error={}", cacheName, key, e.getMessage());
        }
    }
    
    /**
     * 删除指定缓存的值
     * 
     * @param cacheName 缓存名称
     * @param key 缓存键
     */
    public static void remove(String cacheName, String key) {
        Cache<String, Object> cache = getCache(cacheName);
        if (cache == null) {
            log.warn("缓存不存在: cacheName={}", cacheName);
            return;
        }
        try {
            cache.invalidate(key);
        } catch (Exception e) {
            log.warn("删除缓存失败: cacheName={}, key={}, error={}", cacheName, key, e.getMessage());
        }
    }
    
    /**
     * 清空指定缓存
     * 
     * @param cacheName 缓存名称
     */
    public static void clear(String cacheName) {
        Cache<String, Object> cache = getCache(cacheName);
        if (cache == null) {
            log.warn("缓存不存在: cacheName={}", cacheName);
            return;
        }
        try {
            cache.invalidateAll();
        } catch (Exception e) {
            log.warn("清空缓存失败: cacheName={}, error={}", cacheName, e.getMessage());
        }
    }
    
    /**
     * 判断指定缓存是否存在指定键
     * 
     * @param cacheName 缓存名称
     * @param key 缓存键
     * @return 如果存在返回 true，否则返回 false
     */
    public static boolean containsKey(String cacheName, String key) {
        Cache<String, Object> cache = getCache(cacheName);
        if (cache == null) {
            return false;
        }
        return cache.getIfPresent(key) != null;
    }
    
    /**
     * 获取指定缓存的统计信息
     * 
     * @param cacheName 缓存名称
     * @return 统计信息字符串
     */
    public static String getStats(String cacheName) {
        Cache<String, Object> cache = getCache(cacheName);
        if (cache == null) {
            return "缓存不存在: " + cacheName;
        }
        return cache.stats().toString();
    }
    
    /**
     * 删除指定名称的缓存实例
     * 
     * @param cacheName 缓存名称
     */
    public static void removeCache(String cacheName) {
        Cache<String, Object> cache = CACHE_MAP.remove(cacheName);
        if (cache != null) {
            cache.invalidateAll();
            log.info("已删除缓存实例: cacheName={}", cacheName);
        }
    }
    
    /**
     * 获取所有缓存名称
     * 
     * @return 缓存名称集合
     */
    public static Collection<String> getAllCacheNames() {
        return CACHE_MAP.keySet();
    }
}

