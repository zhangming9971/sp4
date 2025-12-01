package org.co.framework.util;

import org.redisson.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * Redisson 工具
 * 
 * 提供分布式锁、分布式集合等高级功
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Component
public class RedissonUtil {

    @Autowired
    private RedissonClient redissonClient;

    /**
     * 获取分布式锁
     *
     * @param lockKey 锁的
     * @return 锁对
     */
    public RLock getLock(String lockKey) {
        return redissonClient.getLock(lockKey);
    }

    /**
     * 获取公平
     *
     * @param lockKey 锁的�?
     * @return 公平锁对�?
     */
    public RLock getFairLock(String lockKey) {
        return redissonClient.getFairLock(lockKey);
    }

    /**
     * 获取读写�?
     *
     * @param lockKey 锁的�?
     * @return 读写锁对�?
     */
    public RReadWriteLock getReadWriteLock(String lockKey) {
        return redissonClient.getReadWriteLock(lockKey);
    }

    /**
     * 获取信号�?
     *
     * @param semaphoreName 信号量名�?
     * @return 信号量对�?
     */
    public RSemaphore getSemaphore(String semaphoreName) {
        return redissonClient.getSemaphore(semaphoreName);
    }

    /**
     * 获取计数�?
     *
     * @param counterName 计数器名�?
     * @return 计数器对�?
     */
    public RAtomicLong getAtomicLong(String counterName) {
        return redissonClient.getAtomicLong(counterName);
    }

    /**
     * 获取分布�?Map
     *
     * @param mapName Map 名称
     * @param <K>     键类�?
     * @param <V>     值类�?
     * @return Map 对象
     */
    public <K, V> RMap<K, V> getMap(String mapName) {
        return redissonClient.getMap(mapName);
    }

    /**
     * 获取分布�?Set
     *
     * @param setName Set 名称
     * @param <V>     值类�?
     * @return Set 对象
     */
    public <V> RSet<V> getSet(String setName) {
        return redissonClient.getSet(setName);
    }

    /**
     * 获取分布�?List
     *
     * @param listName List 名称
     * @param <V>      值类�?
     * @return List 对象
     */
    public <V> RList<V> getList(String listName) {
        return redissonClient.getList(listName);
    }

    /**
     * 获取分布式队�?
     *
     * @param queueName 队列名称
     * @param <V>        值类�?
     * @return 队列对象
     */
    public <V> RQueue<V> getQueue(String queueName) {
        return redissonClient.getQueue(queueName);
    }

    /**
     * 获取分布式阻塞队�?
     *
     * @param queueName 队列名称
     * @param <V>        值类�?
     * @return 阻塞队列对象
     */
    public <V> RBlockingQueue<V> getBlockingQueue(String queueName) {
        return redissonClient.getBlockingQueue(queueName);
    }

    /**
     * 获取布隆过滤�?
     *
     * @param filterName 过滤器名�?
     * @return 布隆过滤器对�?
     */
    public RBloomFilter<Object> getBloomFilter(String filterName) {
        return redissonClient.getBloomFilter(filterName);
    }

    /**
     * 执行分布式锁操作
     *
     * @param lockKey  锁的�?
     * @param callback 回调函数
     * @param <T>      返回值类�?
     * @return 回调函数的返回�?
     */
    public <T> T executeWithLock(String lockKey, LockCallback<T> callback) {
        RLock lock = getLock(lockKey);
        try {
            lock.lock();
            return callback.execute();
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * 执行带超时的分布式锁操作
     *
     * @param lockKey  锁的�?
     * @param timeout  超时时间
     * @param timeUnit 时间单位
     * @param callback 回调函数
     * @param <T>      返回值类�?
     * @return 回调函数的返回�?
     */
    public <T> T executeWithLock(String lockKey, long timeout, TimeUnit timeUnit, LockCallback<T> callback) {
        RLock lock = getLock(lockKey);
        try {
            if (lock.tryLock(timeout, timeUnit)) {
                return callback.execute();
            } else {
                throw new RuntimeException("获取锁失�? " + lockKey);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("获取锁被中断: " + lockKey, e);
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * 锁回调接�?
     *
     * @param <T> 返回值类�?
     */
    @FunctionalInterface
    public interface LockCallback<T> {
        T execute();
    }
}


