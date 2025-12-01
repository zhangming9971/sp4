package org.co.controller.api;

import org.co.common.dto.BaseResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 公开接口控制器
 * 不需要登录即可访问的接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController("apiPublicController")
@RequestMapping("/api/public")
public class PublicController {
    
    /**
     * 健康检
     * 
     * @return 响应
     */
    @GetMapping("/health")
    public BaseResponse<Map<String, String>> health() {
        Map<String, String> data = new HashMap<>();
        data.put("status", "UP");
        data.put("service", "springboot4-api");
        return BaseResponse.success(data);
    }
    
    /**
     * 获取版本信息
     * 
     * @return 响应
     */
    @GetMapping("/version")
    public BaseResponse<Map<String, String>> version() {
        Map<String, String> data = new HashMap<>();
        data.put("version", "1.0.0");
        data.put("api", "SpringBoot4 API");
        return BaseResponse.success(data);
    }
}


