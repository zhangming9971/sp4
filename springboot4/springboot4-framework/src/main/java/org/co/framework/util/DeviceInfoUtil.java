package org.co.framework.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 设备信息解析工具类
 * 从 User-Agent 字符串中解析设备类型、浏览器、操作系统等信息
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public class DeviceInfoUtil {
    
    private static final Logger log = LoggerFactory.getLogger(DeviceInfoUtil.class);
    
    // 设备类型匹配模式
    private static final Pattern MOBILE_PATTERN = Pattern.compile("Mobile|Android|iPhone|iPad|iPod|BlackBerry|Windows Phone", Pattern.CASE_INSENSITIVE);
    private static final Pattern TABLET_PATTERN = Pattern.compile("iPad|Android(?!.*Mobile)|Tablet", Pattern.CASE_INSENSITIVE);
    
    // 浏览器匹配模式
    private static final Pattern CHROME_PATTERN = Pattern.compile("Chrome/([\\d.]+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern FIREFOX_PATTERN = Pattern.compile("Firefox/([\\d.]+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern SAFARI_PATTERN = Pattern.compile("Version/([\\d.]+).*Safari", Pattern.CASE_INSENSITIVE);
    private static final Pattern EDGE_PATTERN = Pattern.compile("Edg(?:e|A|iOS)?/([\\d.]+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern IE_PATTERN = Pattern.compile("(?:MSIE|Trident/.*rv:)([\\d.]+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern OPERA_PATTERN = Pattern.compile("OPR/([\\d.]+)|Opera/([\\d.]+)", Pattern.CASE_INSENSITIVE);
    
    // 操作系统匹配模式
    private static final Pattern WINDOWS_PATTERN = Pattern.compile("Windows (?:NT |)([\\d.]+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern MACOS_PATTERN = Pattern.compile("Mac OS X ([\\d_]+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern LINUX_PATTERN = Pattern.compile("Linux", Pattern.CASE_INSENSITIVE);
    private static final Pattern ANDROID_PATTERN = Pattern.compile("Android ([\\d.]+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern IOS_PATTERN = Pattern.compile("(?:iPhone|iPad|iPod) OS ([\\d_]+)", Pattern.CASE_INSENSITIVE);
    
    /**
     * 解析设备信息
     * 
     * @param userAgent User-Agent 字符串
     * @return 设备信息Map，包含 deviceType, browser, os
     */
    public static Map<String, String> parseDeviceInfo(String userAgent) {
        Map<String, String> deviceInfo = new HashMap<>();
        
        if (userAgent == null || userAgent.trim().isEmpty()) {
            deviceInfo.put("deviceType", "unknown");
            deviceInfo.put("browser", "unknown");
            deviceInfo.put("os", "unknown");
            return deviceInfo;
        }
        
        // 解析设备类型
        deviceInfo.put("deviceType", parseDeviceType(userAgent));
        
        // 解析浏览器
        deviceInfo.put("browser", parseBrowser(userAgent));
        
        // 解析操作系统
        deviceInfo.put("os", parseOS(userAgent));
        
        return deviceInfo;
    }
    
    /**
     * 解析设备类型
     * 
     * @param userAgent User-Agent 字符串
     * @return 设备类型：pc, mobile, tablet
     */
    public static String parseDeviceType(String userAgent) {
        if (userAgent == null || userAgent.trim().isEmpty()) {
            return "pc";
        }
        
        // 先检查是否是平板
        if (TABLET_PATTERN.matcher(userAgent).find()) {
            return "tablet";
        }
        
        // 再检查是否是移动设备
        if (MOBILE_PATTERN.matcher(userAgent).find()) {
            return "mobile";
        }
        
        return "pc";
    }
    
    /**
     * 解析浏览器
     * 
     * @param userAgent User-Agent 字符串
     * @return 浏览器名称和版本
     */
    public static String parseBrowser(String userAgent) {
        if (userAgent == null || userAgent.trim().isEmpty()) {
            return "unknown";
        }
        
        Matcher matcher;
        
        // Chrome
        matcher = CHROME_PATTERN.matcher(userAgent);
        if (matcher.find()) {
            return "Chrome " + matcher.group(1);
        }
        
        // Edge
        matcher = EDGE_PATTERN.matcher(userAgent);
        if (matcher.find()) {
            return "Edge " + matcher.group(1);
        }
        
        // Firefox
        matcher = FIREFOX_PATTERN.matcher(userAgent);
        if (matcher.find()) {
            return "Firefox " + matcher.group(1);
        }
        
        // Safari
        matcher = SAFARI_PATTERN.matcher(userAgent);
        if (matcher.find()) {
            return "Safari " + matcher.group(1);
        }
        
        // Opera
        matcher = OPERA_PATTERN.matcher(userAgent);
        if (matcher.find()) {
            String version = matcher.group(1) != null ? matcher.group(1) : matcher.group(2);
            return "Opera " + version;
        }
        
        // IE
        matcher = IE_PATTERN.matcher(userAgent);
        if (matcher.find()) {
            return "IE " + matcher.group(1);
        }
        
        return "unknown";
    }
    
    /**
     * 解析操作系统
     * 
     * @param userAgent User-Agent 字符串
     * @return 操作系统名称和版本
     */
    public static String parseOS(String userAgent) {
        if (userAgent == null || userAgent.trim().isEmpty()) {
            return "unknown";
        }
        
        Matcher matcher;
        
        // Windows
        matcher = WINDOWS_PATTERN.matcher(userAgent);
        if (matcher.find()) {
            String version = matcher.group(1);
            if (version != null) {
                return "Windows " + version;
            }
            return "Windows";
        }
        
        // macOS
        matcher = MACOS_PATTERN.matcher(userAgent);
        if (matcher.find()) {
            return "macOS " + matcher.group(1).replace("_", ".");
        }
        
        // Android
        matcher = ANDROID_PATTERN.matcher(userAgent);
        if (matcher.find()) {
            return "Android " + matcher.group(1);
        }
        
        // iOS
        matcher = IOS_PATTERN.matcher(userAgent);
        if (matcher.find()) {
            return "iOS " + matcher.group(1).replace("_", ".");
        }
        
        // Linux
        if (LINUX_PATTERN.matcher(userAgent).find()) {
            return "Linux";
        }
        
        return "unknown";
    }
    
    /**
     * 生成设备指纹（用于设备识别）
     * 基于 User-Agent 和设备信息生成一个简单的指纹
     * 
     * @param userAgent User-Agent 字符串
     * @param deviceType 设备类型
     * @param browser 浏览器
     * @param os 操作系统
     * @return 设备指纹（MD5或简单哈希）
     */
    public static String generateDeviceFingerprint(String userAgent, String deviceType, String browser, String os) {
        if (userAgent == null) {
            return "";
        }
        
        // 简单的设备指纹：基于关键信息组合
        String fingerprint = (deviceType != null ? deviceType : "") + "|" +
                            (browser != null ? browser : "") + "|" +
                            (os != null ? os : "");
        
        // 可以使用MD5或SHA256，这里简化处理
        return String.valueOf(fingerprint.hashCode());
    }
}

