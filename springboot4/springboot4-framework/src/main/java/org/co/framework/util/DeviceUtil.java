package org.co.framework.util;

/**
 * 设备信息解析工具
 * 用于从User-Agent中解析设备类型、浏览器、操作系统等信息
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public class DeviceUtil {
    
    /**
     * 获取设备类型
     * 
     * @param userAgent User-Agent字符
     * @return 设备类型：pc, mobile, tablet, unknown
     */
    public static String getDeviceType(String userAgent) {
        if (userAgent == null || userAgent.isEmpty()) {
            return "unknown";
        }
        
        String ua = userAgent.toLowerCase();
        
        // 检测移动设
        if (ua.contains("mobile") || ua.contains("android") || ua.contains("iphone") || ua.contains("ipod")) {
            return "mobile";
        }
        
        // 检测平板设
        if (ua.contains("tablet") || ua.contains("ipad")) {
            return "tablet";
        }
        
        // 默认PC
        return "pc";
    }
    
    /**
     * 获取浏览器类�?
     * 
     * @param userAgent User-Agent字符�?
     * @return 浏览器类�?
     */
    public static String getBrowser(String userAgent) {
        if (userAgent == null || userAgent.isEmpty()) {
            return "unknown";
        }
        
        String ua = userAgent.toLowerCase();
        
        if (ua.contains("edg")) {
            return "Edge";
        } else if (ua.contains("chrome") && !ua.contains("edg")) {
            return "Chrome";
        } else if (ua.contains("firefox")) {
            return "Firefox";
        } else if (ua.contains("safari") && !ua.contains("chrome")) {
            return "Safari";
        } else if (ua.contains("opera") || ua.contains("opr")) {
            return "Opera";
        } else if (ua.contains("msie") || ua.contains("trident")) {
            return "IE";
        } else if (ua.contains("micromessenger")) {
            return "WeChat";
        } else if (ua.contains("qqbrowser")) {
            return "QQ Browser";
        } else if (ua.contains("ucbrowser")) {
            return "UC Browser";
        } else {
            return "unknown";
        }
    }
    
    /**
     * 获取操作系统
     * 
     * @param userAgent User-Agent字符�?
     * @return 操作系统类型
     */
    public static String getOS(String userAgent) {
        if (userAgent == null || userAgent.isEmpty()) {
            return "unknown";
        }
        
        String ua = userAgent.toLowerCase();
        
        if (ua.contains("windows")) {
            if (ua.contains("windows nt 10.0")) {
                return "Windows 10";
            } else if (ua.contains("windows nt 6.3")) {
                return "Windows 8.1";
            } else if (ua.contains("windows nt 6.2")) {
                return "Windows 8";
            } else if (ua.contains("windows nt 6.1")) {
                return "Windows 7";
            } else {
                return "Windows";
            }
        } else if (ua.contains("mac os x") || ua.contains("macintosh")) {
            return "macOS";
        } else if (ua.contains("linux")) {
            return "Linux";
        } else if (ua.contains("android")) {
            // 提取Android版本
            if (ua.contains("android ")) {
                int start = ua.indexOf("android ");
                int end = ua.indexOf(";", start);
                if (end > start) {
                    String version = ua.substring(start + 8, end).trim();
                    return "Android " + version;
                }
            }
            return "Android";
        } else if (ua.contains("iphone") || ua.contains("ipad") || ua.contains("ipod")) {
            // 提取iOS版本
            if (ua.contains("os ")) {
                int start = ua.indexOf("os ");
                int end = ua.indexOf(" ", start + 3);
                if (end > start) {
                    String version = ua.substring(start + 3, end).replace("_", ".");
                    return "iOS " + version;
                }
            }
            return "iOS";
        } else {
            return "unknown";
        }
    }
}


