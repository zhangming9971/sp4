package org.co.framework.annotation;

import java.lang.annotation.*;
import java.util.concurrent.TimeUnit;

/**
 * 分布式锁注解
 * 
 * 支持 EL 表达式动态生成锁的 key
 * 
 * 使用示例：
 * <pre>
 * // 1. 固定 key
 * {@code @DistributedLock(key = "user:lock")}
 * public void updateUser() { ... }
 * 
 * // 2. 使用 EL 表达式，从方法参数获取
 * {@code @DistributedLock(key = "#userId")}
 * public void updateUser(Long userId) { ... }
 * 
 * // 3. 使用 EL 表达式，从对象属性获取
 * {@code @DistributedLock(key = "#user.id")}
 * public void updateUser(User user) { ... }
 * 
 * // 4. 组合表达式
 * {@code @DistributedLock(key = "'user:' + #userId")}
 * public void updateUser(Long userId) { ... }
 * 
 * // 5. 带超时时间
 * {@code @DistributedLock(key = "#userId", waitTime = 10, leaseTime = 30)}
 * public void updateUser(Long userId) { ... }
 * </pre>
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DistributedLock {

    /**
     * 锁的 key，支持 EL 表达式
     * 
     * EL 表达式示例：
     * - #userId：获取方法参数 userId
     * - #user.id：获取方法参数 user 的 id 属性
     * - #p0：获取第一个参数
     * - #p1：获取第二个参数
     * - 'user:' + #userId：字符串拼接
     * 
     * @return 锁的 key
     */
    String key();

    /**
     * 等待获取锁的最大时间（秒）
     * 如果为 0，表示不等待，获取不到锁立即返回
     * 如果为 -1，表示一直等待直到获取到锁
     * 
     * @return 等待时间（秒），默认 0
     */
    long waitTime() default 0;

    /**
     * 锁的持有时间（秒）
     * 如果为 -1，表示不自动释放，需要手动释放
     * 
     * @return 锁的持有时间（秒），默认 -1（不自动释放）
     */
    long leaseTime() default -1;

    /**
     * 时间单位
     * 
     * @return 时间单位，默认秒
     */
    TimeUnit timeUnit() default TimeUnit.SECONDS;

    /**
     * 获取锁失败时是否抛出异常
     * true：获取锁失败时抛出 RuntimeException
     * false：获取锁失败时返回 null（仅对返回类型为 void 的方法有效）
     * 
     * @return 是否抛出异常，默认 true
     */
    boolean throwExceptionIfFailed() default true;

    /**
     * 锁失败时的错误消息
     * 仅在 throwExceptionIfFailed 为 true 时生效
     * 支持 EL 表达式
     * 
     * @return 错误消息，默认 "获取分布式锁失败"
     */
    String errorMessage() default "获取分布式锁失败";
}
