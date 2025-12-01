package org.co.admin;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 后台管理系统启动
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@SpringBootApplication(scanBasePackages = {
    "org.co.admin",
    "org.co.config",
    "org.co.service",
    "org.co.framework"
})
@MapperScan("org.co.service.mapper")
public class AdminApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(AdminApplication.class, args);
    }
}


