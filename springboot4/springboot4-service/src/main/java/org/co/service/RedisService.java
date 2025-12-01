package org.co.service;

import org.co.framework.util.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Redis 服务示例
 */
@Service
public class RedisService {

    @Autowired
    private RedisUtil redisUtil;

    /**
     * 设置缓存
     */
    public void setCache(String key, Object value) {
        redisUtil.set(key, value);
    }

    /**
     * 设置缓存，带过期时间（秒）
     */
    public void setCache(String key, Object value, long seconds) {
        redisUtil.set(key, value, seconds, java.util.concurrent.TimeUnit.SECONDS);
    }

    /**
     * 获取缓存
     */
    public Object getCache(String key) {
        return redisUtil.get(key);
    }

    /**
     * 删除缓存
     */
    public Boolean deleteCache(String key) {
        return redisUtil.delete(key);
    }

    /**
     * 判断缓存是否存在
     */
    public Boolean hasCache(String key) {
        return redisUtil.hasKey(key);
    }
}
