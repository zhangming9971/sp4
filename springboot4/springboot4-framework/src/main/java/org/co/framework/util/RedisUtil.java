package org.co.framework.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Redis 工具类
 * 
 * 提供 Redis 常用操作的封装
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Component
public class RedisUtil {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 设置键值对
     *
     * @param key   键
     * @param value 值
     */
    public void set(String key, Object value) {
        redisTemplate.opsForValue().set(key, value);
    }

    /**
     * 设置键值对，带过期时间
     *
     * @param key      键
     * @param value    值
     * @param timeout  过期时间
     * @param timeUnit 时间单位
     */
    public void set(String key, Object value, long timeout, TimeUnit timeUnit) {
        redisTemplate.opsForValue().set(key, value, timeout, timeUnit);
    }

    /**
     * 获取值
     *
     * @param key 键
     * @return 值
     */
    public Object get(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    /**
     * 删除键
     *
     * @param key 键
     * @return 是否删除成功
     */
    public Boolean delete(String key) {
        return redisTemplate.delete(key);
    }

    /**
     * 判断键是否存在
     *
     * @param key 键
     * @return 是否存在
     */
    public Boolean hasKey(String key) {
        return redisTemplate.hasKey(key);
    }

    /**
     * 设置过期时间
     *
     * @param key      键
     * @param timeout  过期时间
     * @param timeUnit 时间单位
     * @return 是否设置成功
     */
    public Boolean expire(String key, long timeout, TimeUnit timeUnit) {
        return redisTemplate.expire(key, timeout, timeUnit);
    }

    /**
     * 获取过期时间
     * 
     * @param key 键
     * @return 过期时间（秒）
     */
    public Long getExpire(String key) {
        return redisTemplate.getExpire(key);
    }
    
    /**
     * 递增操作（用于限流）
     * 
     * @param key 键
     * @return 递增后的值
     */
    public Long incr(String key) {
        return redisTemplate.opsForValue().increment(key);
    }
    
    /**
     * 递增操作，并设置过期时间（用于限流）
     * 
     * @param key      键
     * @param timeout  过期时间（秒）
     * @return 递增后的值
     */
    public Long incr(String key, long timeout) {
        Long count = redisTemplate.opsForValue().increment(key);
        if (count != null && count == 1) {
            // 第一次设置时，设置过期时间
            redisTemplate.expire(key, timeout, TimeUnit.SECONDS);
        }
        return count;
    }
    
    /**
     * 获取当前值（用于限流）
     * 
     * @param key 键
     * @return 当前值，如果不存在返回0
     */
    public Long getLong(String key) {
        Object value = redisTemplate.opsForValue().get(key);
        if (value == null) {
            return 0L;
        }
        if (value instanceof Long) {
            return (Long) value;
        }
        if (value instanceof Integer) {
            return ((Integer) value).longValue();
        }
        if (value instanceof String) {
            try {
                return Long.parseLong((String) value);
            } catch (NumberFormatException e) {
                return 0L;
            }
        }
        return 0L;
    }
    
    /**
     * 向 Sorted Set 添加元素
     * 
     * @param key   Sorted Set 的 key
     * @param value 元素值
     * @param score 分数（通常使用时间戳）
     * @return 是否添加成功
     */
    public Boolean zAdd(String key, Object value, double score) {
        return redisTemplate.opsForZSet().add(key, value, score);
    }
    
    /**
     * 删除 Sorted Set 中指定分数范围内的元素
     * 
     * @param key Sorted Set 的 key
     * @param min 最小分数（包含）
     * @param max 最大分数（包含）
     * @return 删除的元素数量
     */
    public Long zRemoveRangeByScore(String key, double min, double max) {
        return redisTemplate.opsForZSet().removeRangeByScore(key, min, max);
    }
    
    /**
     * 统计 Sorted Set 中指定分数范围内的元素数量
     * 
     * @param key Sorted Set 的 key
     * @param min 最小分数（包含）
     * @param max 最大分数（包含）
     * @return 元素数量
     */
    public Long zCount(String key, double min, double max) {
        return redisTemplate.opsForZSet().count(key, min, max);
    }
    
    /**
     * 获取 Sorted Set 的元素数量
     * 
     * @param key Sorted Set 的 key
     * @return 元素数量
     */
    public Long zCard(String key) {
        return redisTemplate.opsForZSet().zCard(key);
    }
    
    /**
     * 删除 Sorted Set 中的元素
     * 
     * @param key    Sorted Set 的 key
     * @param values 要删除的元素值
     * @return 删除的元素数量
     */
    public Long zRemove(String key, Object... values) {
        return redisTemplate.opsForZSet().remove(key, values);
    }
    
    /**
     * 执行 Lua 脚本
     * 
     * @param script Lua 脚本
     * @param keys   键列表
     * @param args   参数列表
     * @return 执行结果
     */
    @SuppressWarnings("unchecked")
    public <T> T executeScript(String script, List<String> keys, List<Object> args) {
        org.springframework.data.redis.core.script.DefaultRedisScript<T> redisScript = 
            new org.springframework.data.redis.core.script.DefaultRedisScript<>();
        redisScript.setScriptText(script);
        redisScript.setResultType((Class<T>) Long.class);
        return redisTemplate.execute(redisScript, keys, args.toArray());
    }
    
    /**
     * 执行 Lua 脚本（泛型版本，支持指定返回类型）
     * 
     * @param script     Lua 脚本
     * @param resultType 返回类型
     * @param keys       键列表
     * @param args       参数列表
     * @return 执行结果
     */
    public <T> T executeScript(String script, Class<T> resultType, List<String> keys, List<Object> args) {
        org.springframework.data.redis.core.script.DefaultRedisScript<T> redisScript = 
            new org.springframework.data.redis.core.script.DefaultRedisScript<>();
        redisScript.setScriptText(script);
        redisScript.setResultType(resultType);
        return redisTemplate.execute(redisScript, keys, args.toArray());
    }
}
