package org.co.server.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * CORS 配置属性
 * 
 * 从配置文件读取 CORS 相关配置
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "cors")
public class CorsProperties {
    
    /**
     * 是否启用 CORS
     */
    private boolean enabled = true;
    
    /**
     * 允许的源地址列表（支持通配符，如 http://localhost:*）
     * 开发环境示例：http://localhost:3000,http://localhost:3001
     * 生产环境示例：https://admin.example.com,https://www.example.com
     */
    private List<String> allowedOrigins = new ArrayList<>();
    
    /**
     * 允许的 HTTP 方法
     */
    private List<String> allowedMethods = Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH");
    
    /**
     * 允许的请求头（* 表示允许所有）
     */
    private List<String> allowedHeaders = Arrays.asList("*");
    
    /**
     * 是否允许发送凭证（Cookie、Authorization 等）
     */
    private boolean allowCredentials = true;
    
    /**
     * 预检请求的缓存时间（秒）
     */
    private long maxAge = 3600;
    
    /**
     * 允许的路径模式（默认 /** 表示所有路径）
     */
    private List<String> pathPatterns = Arrays.asList("/**");
}

