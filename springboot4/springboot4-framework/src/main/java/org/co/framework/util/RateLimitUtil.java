package org.co.framework.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * 限流工具
 * 
 * 基于Redis实现分布式限流，使用真正的滑动窗口算法（Lua脚本优化版）
 * 
 * 算法说明：
 * 1. 使用 Redis Sorted Set (ZSet) 存储请求时间戳
 * 2. 使用 Lua 脚本将多个操作合并为一次原子操作：
 *    - 删除窗口外的时间戳（score < currentTime - window）
 *    - 统计窗口内的请求数
 *    - 如果未超限，添加当前请求的时间戳
 *    - 设置过期时间
 * 3. 返回结果：1=允许，0=拒绝
 * 
 * 优势：
 * - 真正的滑动窗口，避免固定窗口在边界处的突发流量问题
 * - 精确控制时间窗口内的请求数
 * - 分布式环境下也能准确限流
 * - 使用 Lua 脚本确保原子性，减少网络往返次数，提高性能
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Component
public class RateLimitUtil {
    
    private static final Logger log = LoggerFactory.getLogger(RateLimitUtil.class);
    
    @Autowired
    private RedisUtil redisUtil;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    /**
     * 滑动窗口限流 Lua 脚本
     * 
     * 脚本逻辑：
     * 1. KEYS[1] = zsetKey (限流的 Sorted Set key)
     * 2. ARGV[1] = windowStart (窗口开始时间戳)
     * 3. ARGV[2] = currentTime (当前时间戳)
     * 4. ARGV[3] = limit (限制数量)
     * 5. ARGV[4] = requestId (请求唯一ID)
     * 6. ARGV[5] = expireTime (过期时间，秒)
     * 
     * 返回值：
     * - 1: 允许通过
     * - 0: 拒绝（超过限制）
     */
    private static final String SLIDING_WINDOW_LUA_SCRIPT = 
        "local zsetKey = KEYS[1]\n" +
        "local windowStart = tonumber(ARGV[1])\n" +
        "local currentTime = tonumber(ARGV[2])\n" +
        "local limit = tonumber(ARGV[3])\n" +
        "local requestId = ARGV[4]\n" +
        "local expireTime = tonumber(ARGV[5])\n" +
        "\n" +
        "-- 参数验证：确保所有数字参数都有效（tonumber 返回 nil 表示转换失败）\n" +
        "if windowStart == nil or currentTime == nil or limit == nil or expireTime == nil then\n" +
        "    return -1  -- 返回 -1 表示参数错误\n" +
        "end\n" +
        "\n" +
        "-- 确保 limit 和 expireTime 为正数\n" +
        "if limit <= 0 or expireTime <= 0 then\n" +
        "    return -1  -- 返回 -1 表示参数错误\n" +
        "end\n" +
        "\n" +
        "-- 1. 删除窗口外的时间戳（清理过期数据）\n" +
        "redis.call('ZREMRANGEBYSCORE', zsetKey, 0, windowStart - 1)\n" +
        "\n" +
        "-- 2. 统计窗口内的请求数\n" +
        "local count = redis.call('ZCOUNT', zsetKey, windowStart, currentTime)\n" +
        "\n" +
        "-- 3. 如果已达到限制，拒绝请求（返回0）\n" +
        "if count >= limit then\n" +
        "    return 0\n" +
        "end\n" +
        "\n" +
        "-- 4. 添加当前请求的时间戳到 ZSet\n" +
        "redis.call('ZADD', zsetKey, currentTime, requestId)\n" +
        "\n" +
        "-- 5. 设置 ZSet 的过期时间（防止内存泄漏）\n" +
        "redis.call('EXPIRE', zsetKey, expireTime)\n" +
        "\n" +
        "-- 6. 返回允许（返回1）\n" +
        "return 1";
    
    /**
     * Lua 脚本对象（缓存，避免重复编译）
     */
    private DefaultRedisScript<Long> slidingWindowScript;
    
    /**
     * 初始化 Lua 脚本对象
     */
    private DefaultRedisScript<Long> getSlidingWindowScript() {
        if (slidingWindowScript == null) {
            slidingWindowScript = new DefaultRedisScript<>();
            slidingWindowScript.setScriptText(SLIDING_WINDOW_LUA_SCRIPT);
            slidingWindowScript.setResultType(Long.class);
        }
        return slidingWindowScript;
    }
    
    /**
     * 尝试获取许可（限流检查）
     * 
     * 使用真正的滑动窗口算法（Lua脚本优化版）
     * - 在时间窗口内，如果请求数小于限制数，允许通过
     * - 如果请求数达到或超过限制数，拒绝请求
     * 
     * 使用 Lua 脚本将所有操作合并为一次原子操作，提高性能和准确性
     * 
     * @param key    限流key
     * @param limit  时间窗口内允许的最大请求数
     * @param window 时间窗口（秒）
     * @return true-允许通过，false-限流拒绝
     */
    public boolean tryAcquire(String key, int limit, int window) {
        try {
            // 参数验证
            if (key == null || key.isEmpty() || limit <= 0 || window <= 0) {
                log.warn("限流参数无效: key={}, limit={}, window={}", key, limit, window);
                return true; // 参数无效时，允许通过
            }
            
            // 使用 Sorted Set 实现滑动窗口
            String zsetKey = "rate_limit:zset:" + key;
            long currentTime = System.currentTimeMillis() / 1000; // 当前时间戳（秒）
            long windowStart = currentTime - window; // 窗口开始时间
            long expireTime = window + 10; // 过期时间（秒），多留10秒缓冲
            
            // 确保 windowStart 不为负数
            if (windowStart < 0) {
                windowStart = 0;
            }
            
            // 生成请求唯一ID
            String requestId = UUID.randomUUID().toString();
            
            // 准备 Lua 脚本参数（确保所有参数都是字符串）
            List<String> keys = Arrays.asList(zsetKey);
            // 使用 List<Object> 而不是数组，确保参数正确传递
            List<Object> args = Arrays.asList(
                String.valueOf(windowStart),
                String.valueOf(currentTime),
                String.valueOf(limit),
                requestId,
                String.valueOf(expireTime)
            );
            
            // 执行 Lua 脚本（原子操作）
            DefaultRedisScript<Long> script = getSlidingWindowScript();
            Long result = redisTemplate.execute(script, keys, args.toArray());
            
            if (result == null) {
                log.warn("限流检查失败: key={}, Lua脚本返回null", key);
                // Redis异常时，为了不影响业务，允许通过
                return true;
            }
            
            // Lua 脚本返回：-1=参数错误，0=拒绝，1=允许
            if (result == -1) {
                log.error("限流检查参数错误: key={}, windowStart={}, currentTime={}, limit={}, expireTime={}, args={}", 
                    key, windowStart, currentTime, limit, expireTime, args);
                // 参数错误时，为了不影响业务，允许通过
                return true;
            }
            
            if (result == 0) {
                log.debug("限流触发: key={}, limit={}, window={}s", key, limit, window);
                return false;
            }
            
            return true;
        } catch (Exception e) {
            log.error("限流检查异常: key=" + key, e);
            // 异常时，为了不影响业务，允许通过
            return true;
        }
    }
    
    /**
     * 获取当前窗口内的请求数
     * 
     * @param key    限流key
     * @param window 时间窗口（秒）
     * @return 当前窗口内的请求数
     */
    public Long getCurrentCount(String key, int window) {
        try {
            String zsetKey = "rate_limit:zset:" + key;
            long currentTime = System.currentTimeMillis() / 1000;
            long windowStart = currentTime - window;
            
            // 先清理过期数据
            redisUtil.zRemoveRangeByScore(zsetKey, 0, windowStart - 1);
            
            // 统计窗口内的请求数
            Long count = redisUtil.zCount(zsetKey, windowStart, currentTime);
            return count != null ? count : 0L;
        } catch (Exception e) {
            log.error("获取限流计数异常: key=" + key, e);
            return 0L;
        }
    }
    
    /**
     * 重置限流计数
     * 
     * @param key 限流key
     */
    public void reset(String key) {
        try {
            String zsetKey = "rate_limit:zset:" + key;
            redisUtil.delete(zsetKey);
            // 同时删除旧的计数 key（兼容旧版本）
            redisUtil.delete(key);
        } catch (Exception e) {
            log.error("重置限流计数异常: key=" + key, e);
        }
    }
}
