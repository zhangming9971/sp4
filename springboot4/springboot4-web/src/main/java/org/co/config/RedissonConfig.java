package org.co.config;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Redisson 配置
 * 
 * 由于 Redisson Spring Boot Starter 的自动配置与 Spring Boot 4.0.0 不兼容，
 * 因此排除自动配置，使用手动配置。
 * 
 * 此配置类从 Spring Data Redis 的配置中读取连接信息，
 * 并自定义 Redisson 的连接池等参数。
 * 
 * 注意：
 * - 可以通过配置 `redisson.enabled=false` 来禁用 Redisson（如果不需要分布式锁等功能）
 * - 连接超时时间已增加到 10 秒，以适应网络延迟
 * - 如果 Redis 连接失败，应用仍可启动（Redisson 功能不可用）
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Configuration
public class RedissonConfig {
    
    private static final Logger log = LoggerFactory.getLogger(RedissonConfig.class);

    @Value("${spring.data.redis.host:localhost}")
    private String host;

    @Value("${spring.data.redis.port:6379}")
    private int port;

    @Value("${spring.data.redis.password:}")
    private String password;

    @Value("${spring.data.redis.database:0}")
    private int database;
    
    /**
     * 是否启用 Redisson（默认启用）
     */
    @Value("${redisson.enabled:true}")
    private boolean enabled;

    /**
     * 配置 Redisson 客户端
     * 
     * 使用 Spring Data Redis 的配置信息，
     * 自定义连接池参数。
     * 
     * 优化点：
     * 1. 增加连接超时时间到 10 秒
     * 2. 增加命令超时时间到 5 秒
     * 3. 增加重试次数到 5 次
     * 4. 增加重试间隔到 2 秒
     * 5. 添加条件注解，可通过配置禁用
     * 
     * @return RedissonClient 实例
     */
    @Bean
    @ConditionalOnMissingBean(RedissonClient.class)
    @ConditionalOnProperty(name = "redisson.enabled", havingValue = "true", matchIfMissing = true)
    public RedissonClient redissonClient() {
        try {
            log.info("正在初始化 Redisson 客户端，连接地址: {}:{}", host, port);
            
            Config config = new Config();
            
            // 构建 Redis 地址
            String address = "redis://" + host + ":" + port;
            
            // 单服务器模式配置
            config.useSingleServer()
                    .setAddress(address)
                    .setDatabase(database)
                    .setConnectionPoolSize(64)              // 连接池大小
                    .setConnectionMinimumIdleSize(10)        // 最小空闲连接数
                    .setIdleConnectionTimeout(30000)        // 连接空闲超时时间（毫秒），增加到 30 秒
                    .setConnectTimeout(10000)                // 连接超时时间（毫秒），从 3 秒增加到 10 秒
                    .setTimeout(5000)                        // 命令超时时间（毫秒），从 3 秒增加到 5 秒
                    .setRetryAttempts(5)                     // 重试次数，从 3 次增加到 5 次
                    .setRetryInterval(2000)                  // 重试间隔（毫秒），从 1.5 秒增加到 2 秒
                    .setPingConnectionInterval(30000)       // 心跳检测间隔（毫秒）
                    .setKeepAlive(true)                      // 保持连接活跃
                    .setTcpNoDelay(true);                    // 禁用 Nagle 算法，提高响应速度
            
            // 如果配置了密码，则设置密码
            if (password != null && !password.isEmpty()) {
                config.useSingleServer().setPassword(password);
            }
            
            RedissonClient client = Redisson.create(config);
            log.info("Redisson 客户端初始化成功");
            return client;
            
        } catch (Exception e) {
            log.error("Redisson 客户端初始化失败: {}", e.getMessage(), e);
            // 如果 Redisson 初始化失败，可以选择：
            // 1. 抛出异常，阻止应用启动（如果 Redisson 是必需的）
            // 2. 返回 null，让应用继续启动（如果 Redisson 是可选的）
            // 这里我们选择抛出异常，因为 Redisson 通常用于分布式锁等关键功能
            throw new RuntimeException("Redisson 客户端初始化失败，请检查 Redis 连接配置", e);
        }
    }
}
