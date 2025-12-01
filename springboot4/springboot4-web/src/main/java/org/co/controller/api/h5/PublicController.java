package org.co.controller.api.h5;

import org.co.common.dto.BaseResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * H5 公开接口控制器
 * 
 * 不需要登录即可访问的接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController("h5PublicController")
@RequestMapping("/api/h5/public")
public class PublicController {
    
    /**
     * 健康检
     * 
     * @return 响应
     */
    @GetMapping("/health")
    public BaseResponse<Map<String, String>> health() {
        Map<String, String> data = new HashMap<>();
        data.put("status", "ok");
        data.put("service", "springboot4-api-h5");
        return BaseResponse.success(data);
    }
    
    /**
     * 获取系统信息
     * 
     * @return 响应
     */
    @GetMapping("/info")
    public BaseResponse<Map<String, Object>> info() {
        Map<String, Object> data = new HashMap<>();
        data.put("name", "SpringBoot4 H5 API");
        data.put("version", "1.0.0");
        data.put("description", "H5页面访问接口");
        return BaseResponse.success(data);
    }
}


