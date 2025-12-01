package org.co.framework.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * IP地理位置解析工具类
 * 
 * 支持多种方式：
 * 1. 本地IP库（如使用ip2region等）
 * 2. 第三方API（如ip-api.com、ipip.net等）
 * 
 * 当前实现：使用免费的ip-api.com API（限制：45次/分钟）
 * 生产环境建议使用本地IP库或付费API
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public class IpLocationUtil {
    
    private static final Logger log = LoggerFactory.getLogger(IpLocationUtil.class);
    
    // IP地址验证正则
    private static final Pattern IP_PATTERN = Pattern.compile(
        "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$"
    );
    
    // 本地IP地址
    private static final String LOCAL_IP = "127.0.0.1";
    private static final String LOCALHOST = "localhost";
    private static final String LOCAL_IPV6 = "0:0:0:0:0:0:0:1";
    
    /**
     * 获取IP地理位置信息
     * 
     * @param ip IP地址
     * @return 地理位置信息Map，包含 country, region, city, lat, lon 等
     */
    public static Map<String, String> getLocation(String ip) {
        Map<String, String> location = new HashMap<>();
        
        if (ip == null || ip.trim().isEmpty()) {
            location.put("country", "未知");
            location.put("region", "未知");
            location.put("city", "未知");
            return location;
        }
        
        // 处理本地IP
        if (isLocalIp(ip)) {
            location.put("country", "本地");
            location.put("region", "本地");
            location.put("city", "本地");
            return location;
        }
        
        // 验证IP格式
        if (!isValidIp(ip)) {
            log.warn("无效的IP地址: {}", ip);
            location.put("country", "未知");
            location.put("region", "未知");
            location.put("city", "未知");
            return location;
        }
        
        try {
            // 使用免费的ip-api.com API（JSON格式）
            // 注意：此API有频率限制（45次/分钟），生产环境建议使用本地IP库
            String apiUrl = "http://ip-api.com/json/" + ip + "?lang=zh-CN&fields=status,message,country,regionName,city,lat,lon,isp";
            
            URL url = new URL(apiUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(3000);
            connection.setReadTimeout(3000);
            
            int responseCode = connection.getResponseCode();
            if (responseCode == 200) {
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    
                    // 解析JSON响应（简化处理，生产环境建议使用Jackson或Gson）
                    String json = response.toString();
                    location = parseIpApiResponse(json);
                }
            } else {
                log.warn("IP地理位置API请求失败: responseCode={}, ip={}", responseCode, ip);
                location.put("country", "未知");
                location.put("region", "未知");
                location.put("city", "未知");
            }
        } catch (Exception e) {
            log.warn("获取IP地理位置失败: ip={}, error={}", ip, e.getMessage());
            location.put("country", "未知");
            location.put("region", "未知");
            location.put("city", "未知");
        }
        
        return location;
    }
    
    /**
     * 获取IP地理位置字符串（用于显示）
     * 
     * @param ip IP地址
     * @return 地理位置字符串，格式：国家 省份 城市
     */
    public static String getLocationString(String ip) {
        Map<String, String> location = getLocation(ip);
        String country = location.getOrDefault("country", "未知");
        String region = location.getOrDefault("region", "未知");
        String city = location.getOrDefault("city", "未知");
        
        if ("本地".equals(country)) {
            return "本地";
        }
        
        StringBuilder sb = new StringBuilder();
        if (!"未知".equals(country) && !country.isEmpty()) {
            sb.append(country);
        }
        if (!"未知".equals(region) && !region.isEmpty() && !region.equals(country)) {
            if (sb.length() > 0) sb.append(" ");
            sb.append(region);
        }
        if (!"未知".equals(city) && !city.isEmpty() && !city.equals(region)) {
            if (sb.length() > 0) sb.append(" ");
            sb.append(city);
        }
        
        return sb.length() > 0 ? sb.toString() : "未知";
    }
    
    /**
     * 计算两个地理位置之间的距离（公里）
     * 使用 Haversine 公式
     * 
     * @param lat1 纬度1
     * @param lon1 经度1
     * @param lat2 纬度2
     * @param lon2 经度2
     * @return 距离（公里）
     */
    public static double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int EARTH_RADIUS = 6371; // 地球半径（公里）
        
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return EARTH_RADIUS * c;
    }
    
    /**
     * 判断是否是本地IP
     * 
     * @param ip IP地址
     * @return 是否是本地IP
     */
    public static boolean isLocalIp(String ip) {
        if (ip == null) {
            return false;
        }
        return LOCAL_IP.equals(ip) || LOCALHOST.equalsIgnoreCase(ip) || LOCAL_IPV6.equals(ip) || ip.startsWith("192.168.") || ip.startsWith("10.") || ip.startsWith("172.16.");
    }
    
    /**
     * 验证IP地址格式
     * 
     * @param ip IP地址
     * @return 是否是有效的IP地址
     */
    public static boolean isValidIp(String ip) {
        if (ip == null || ip.trim().isEmpty()) {
            return false;
        }
        return IP_PATTERN.matcher(ip).matches();
    }
    
    /**
     * 解析ip-api.com的JSON响应
     * 
     * @param json JSON字符串
     * @return 地理位置信息Map
     */
    private static Map<String, String> parseIpApiResponse(String json) {
        Map<String, String> location = new HashMap<>();
        
        try {
            // 简单的JSON解析（生产环境建议使用Jackson或Gson）
            if (json.contains("\"status\":\"success\"")) {
                // 提取国家
                String country = extractJsonValue(json, "country");
                location.put("country", country != null ? country : "未知");
                
                // 提取省份
                String region = extractJsonValue(json, "regionName");
                location.put("region", region != null ? region : "未知");
                
                // 提取城市
                String city = extractJsonValue(json, "city");
                location.put("city", city != null ? city : "未知");
                
                // 提取纬度
                String lat = extractJsonValue(json, "lat");
                location.put("lat", lat != null ? lat : "");
                
                // 提取经度
                String lon = extractJsonValue(json, "lon");
                location.put("lon", lon != null ? lon : "");
                
                // 提取ISP
                String isp = extractJsonValue(json, "isp");
                location.put("isp", isp != null ? isp : "");
            } else {
                location.put("country", "未知");
                location.put("region", "未知");
                location.put("city", "未知");
            }
        } catch (Exception e) {
            log.warn("解析IP地理位置JSON失败: {}", e.getMessage());
            location.put("country", "未知");
            location.put("region", "未知");
            location.put("city", "未知");
        }
        
        return location;
    }
    
    /**
     * 从JSON字符串中提取值（简单实现）
     * 
     * @param json JSON字符串
     * @param key 键名
     * @return 值
     */
    private static String extractJsonValue(String json, String key) {
        try {
            String pattern = "\"" + key + "\"\\s*:\\s*\"([^\"]+)\"";
            java.util.regex.Pattern p = Pattern.compile(pattern);
            java.util.regex.Matcher m = p.matcher(json);
            if (m.find()) {
                return m.group(1);
            }
            
            // 尝试数字值
            pattern = "\"" + key + "\"\\s*:\\s*([0-9.]+)";
            p = Pattern.compile(pattern);
            m = p.matcher(json);
            if (m.find()) {
                return m.group(1);
            }
        } catch (Exception e) {
            log.debug("提取JSON值失败: key={}, error={}", key, e.getMessage());
        }
        return null;
    }
}

