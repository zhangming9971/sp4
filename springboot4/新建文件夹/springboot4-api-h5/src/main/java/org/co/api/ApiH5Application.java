package org.co.api;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * H5 API 启动
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@SpringBootApplication(scanBasePackages = {
    "org.co.api",
    "org.co.config",
    "org.co.service",
    "org.co.framework"
})
@MapperScan("org.co.service.mapper")
public class ApiH5Application {
    
    public static void main(String[] args) {
        SpringApplication.run(ApiH5Application.class, args);
    }
}


