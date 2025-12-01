package org.co.service;

import org.co.framework.util.RedissonUtil;
import org.redisson.api.RLock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * Redisson 服务示例
 */
@Service
public class RedissonService {

    @Autowired
    private RedissonUtil redissonUtil;

    /**
     * 使用分布式锁执行任务
     */
    public void executeWithLock(String lockKey, Runnable task) {
        redissonUtil.executeWithLock(lockKey, () -> {
            task.run();
            return null;
        });
    }

    /**
     * 使用分布式锁执行任务，带超时时间
     */
    public void executeWithLock(String lockKey, long timeout, TimeUnit timeUnit, Runnable task) {
        redissonUtil.executeWithLock(lockKey, timeout, timeUnit, () -> {
            task.run();
            return null;
        });
    }

    /**
     * 获取分布式锁
     */
    public RLock getLock(String lockKey) {
        return redissonUtil.getLock(lockKey);
    }

    /**
     * 使用分布式锁的示例
     */
    public void exampleLockUsage() {
        String lockKey = "example:lock";
        RLock lock = redissonUtil.getLock(lockKey);
        try {
            // 尝试加锁，最多等待 10 秒，锁定后 30 秒自动解锁
            if (lock.tryLock(10, 30, TimeUnit.SECONDS)) {
                try {
                    // 执行业务逻辑
                    System.out.println("执行业务逻辑");
                } finally {
                    // 释放锁
                    if (lock.isHeldByCurrentThread()) {
                        lock.unlock();
                    }
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
