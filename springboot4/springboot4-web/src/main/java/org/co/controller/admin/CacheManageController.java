package org.co.controller.admin;

import org.co.common.dto.BaseResponse;
import org.co.framework.annotation.RequiresPermission;
import org.co.service.CacheManageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 缓存管理控制器（后台管理）
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/admin/system/cache")
public class CacheManageController {
    
    @Autowired
    private CacheManageService cacheManageService;
    
    /**
     * 获取所有缓存名称列表
     */
    @GetMapping("/names")
    @RequiresPermission("system:cache:query")
    public BaseResponse<List<String>> getAllCacheNames() {
        List<String> cacheNames = cacheManageService.getAllCacheNames();
        return BaseResponse.success(cacheNames);
    }
    
    /**
     * 获取缓存统计信息
     */
    @GetMapping("/{cacheName}/stats")
    @RequiresPermission("system:cache:query")
    public BaseResponse<Map<String, Object>> getCacheStats(@PathVariable String cacheName) {
        // 处理 "default" 缓存名称
        if ("default".equals(cacheName)) {
            cacheName = null;
        }
        Map<String, Object> stats = cacheManageService.getCacheStats(cacheName);
        return BaseResponse.success(stats);
    }
    
    /**
     * 获取缓存键列表（分页）
     */
    @GetMapping("/{cacheName}/keys")
    @RequiresPermission("system:cache:query")
    public BaseResponse<Map<String, Object>> getCacheKeys(
            @PathVariable String cacheName,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(required = false) String keyword) {
        // 处理 "default" 缓存名称
        if ("default".equals(cacheName)) {
            cacheName = null;
        }
        Map<String, Object> result = cacheManageService.getCacheKeys(cacheName, pageNo, pageSize, keyword);
        return BaseResponse.success(result);
    }
    
    /**
     * 获取缓存值
     */
    @GetMapping("/{cacheName}/value")
    @RequiresPermission("system:cache:query")
    public BaseResponse<Map<String, Object>> getCacheValue(
            @PathVariable String cacheName,
            @RequestParam String key) {
        // 处理 "default" 缓存名称
        if ("default".equals(cacheName)) {
            cacheName = null;
        }
        Object value = cacheManageService.getCacheValue(cacheName, key);
        Map<String, Object> result = new HashMap<>();
        result.put("key", key);
        result.put("value", value);
        result.put("valueType", value != null ? value.getClass().getName() : null);
        return BaseResponse.success(result);
    }
    
    /**
     * 删除缓存键
     */
    @DeleteMapping("/{cacheName}/key")
    @RequiresPermission("system:cache:delete")
    public BaseResponse<Void> removeCacheKey(
            @PathVariable String cacheName,
            @RequestParam String key) {
        // 处理 "default" 缓存名称
        if ("default".equals(cacheName)) {
            cacheName = null;
        }
        cacheManageService.removeCacheKey(cacheName, key);
        return BaseResponse.success(null);
    }
    
    /**
     * 批量删除缓存键
     */
    @DeleteMapping("/{cacheName}/keys")
    @RequiresPermission("system:cache:delete")
    public BaseResponse<Void> removeCacheKeys(
            @PathVariable String cacheName,
            @RequestBody List<String> keys) {
        // 处理 "default" 缓存名称
        if ("default".equals(cacheName)) {
            cacheName = null;
        }
        cacheManageService.removeCacheKeys(cacheName, keys);
        return BaseResponse.success(null);
    }
    
    /**
     * 清空指定缓存
     */
    @DeleteMapping("/{cacheName}/clear")
    @RequiresPermission("system:cache:delete")
    public BaseResponse<Void> clearCache(@PathVariable String cacheName) {
        // 处理 "default" 缓存名称
        if ("default".equals(cacheName)) {
            cacheName = null;
        }
        cacheManageService.clearCache(cacheName);
        return BaseResponse.success(null);
    }
    
    /**
     * 清空所有缓存
     */
    @DeleteMapping("/clear-all")
    @RequiresPermission("system:cache:delete")
    public BaseResponse<Void> clearAllCache() {
        cacheManageService.clearAllCache();
        return BaseResponse.success(null);
    }
}

