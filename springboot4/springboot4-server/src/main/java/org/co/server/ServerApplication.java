package org.co.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Server 统一启动类
 * 统一启动所有功能模块
 * 
 * 所有Controller统一在 springboot4-web 模块中，按功能分包：
 * - 后台管理接口: /admin/** (org.co.controller.admin)
 * - 通用API接口: /api/** (org.co.controller.api)
 * - H5 API接口: /api/h5/** (org.co.controller.api.h5)
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@SpringBootApplication(
    scanBasePackages = {
        "org.co.server",
        "org.co.config",
        "org.co.controller",
        "org.co.service",
        "org.co.framework"
    },
    exclude = {
        // 排除 Redisson 自动配置（与 Spring Boot 4.0.0 不兼容）
        // 使用手动配置 RedissonConfig
        org.redisson.spring.starter.RedissonAutoConfigurationV2.class,
        // 排除 MyBatis-Plus 自动配置（与 Spring Boot 4.0.0 存在兼容性问题）
        // PropertyMapper.alwaysApplyingWhenNonNull() 方法在 Spring Boot 4.0.0 中不存在
        // 使用手动配置 MyBatisConfig
        com.baomidou.mybatisplus.autoconfigure.MybatisPlusAutoConfiguration.class
    }
)
@EnableAsync
public class ServerApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(ServerApplication.class, args);
    }
}
