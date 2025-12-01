package org.co.framework.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;

/**
 * IP限制工具类
 * 支持IP地址匹配、CIDR格式匹配
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public class IpLimitUtil {
    
    private static final Logger log = LoggerFactory.getLogger(IpLimitUtil.class);
    
    /**
     * 检查IP是否在允许列表中
     * 
     * @param ip 要检查的IP地址
     * @param allowedIps 允许的IP列表（用逗号分隔，支持CIDR格式）
     * @param limitType 限制类型：0-白名单（仅允许列表中的IP），1-黑名单（禁止列表中的IP）
     * @return true-允许登录，false-禁止登录
     */
    public static boolean isIpAllowed(String ip, String allowedIps, Integer limitType) {
        if (ip == null || ip.trim().isEmpty()) {
            return false;
        }
        
        if (allowedIps == null || allowedIps.trim().isEmpty()) {
            // 如果没有配置限制，默认允许
            return true;
        }
        
        // 解析IP列表
        String[] ipList = allowedIps.split(",");
        List<String> ipPatterns = new ArrayList<>();
        for (String ipPattern : ipList) {
            String trimmed = ipPattern.trim();
            if (!trimmed.isEmpty()) {
                ipPatterns.add(trimmed);
            }
        }
        
        if (ipPatterns.isEmpty()) {
            // 如果列表为空，默认允许
            return true;
        }
        
        // 检查IP是否匹配
        boolean matched = false;
        for (String pattern : ipPatterns) {
            if (isIpMatch(ip, pattern)) {
                matched = true;
                break;
            }
        }
        
        // 根据限制类型判断
        if (limitType == null || limitType == 0) {
            // 白名单：匹配则允许，不匹配则禁止
            return matched;
        } else {
            // 黑名单：匹配则禁止，不匹配则允许
            return !matched;
        }
    }
    
    /**
     * 检查IP是否匹配模式（支持精确匹配和CIDR格式）
     * 
     * @param ip IP地址
     * @param pattern 匹配模式（可以是精确IP或CIDR格式，如：192.168.1.1 或 192.168.1.0/24）
     * @return true-匹配，false-不匹配
     */
    public static boolean isIpMatch(String ip, String pattern) {
        if (ip == null || pattern == null) {
            return false;
        }
        
        ip = ip.trim();
        pattern = pattern.trim();
        
        // 精确匹配
        if (ip.equals(pattern)) {
            return true;
        }
        
        // CIDR格式匹配
        if (pattern.contains("/")) {
            try {
                return isIpInCidr(ip, pattern);
            } catch (Exception e) {
                log.warn("CIDR格式匹配失败: ip={}, pattern={}, error={}", ip, pattern, e.getMessage());
                return false;
            }
        }
        
        return false;
    }
    
    /**
     * 检查IP是否在CIDR范围内
     * 
     * @param ip IP地址
     * @param cidr CIDR格式（如：192.168.1.0/24）
     * @return true-在范围内，false-不在范围内
     */
    private static boolean isIpInCidr(String ip, String cidr) {
        try {
            String[] parts = cidr.split("/");
            if (parts.length != 2) {
                return false;
            }
            
            String networkIp = parts[0].trim();
            int prefixLength = Integer.parseInt(parts[1].trim());
            
            if (prefixLength < 0 || prefixLength > 32) {
                return false;
            }
            
            // 将IP地址转换为长整型
            long ipLong = ipToLong(ip);
            long networkLong = ipToLong(networkIp);
            
            // 计算子网掩码
            long mask = (0xFFFFFFFFL << (32 - prefixLength)) & 0xFFFFFFFFL;
            
            // 检查IP是否在子网内
            return (ipLong & mask) == (networkLong & mask);
        } catch (Exception e) {
            log.warn("CIDR匹配失败: ip={}, cidr={}, error={}", ip, cidr, e.getMessage());
            return false;
        }
    }
    
    /**
     * 将IP地址转换为长整型
     * 
     * @param ip IP地址
     * @return 长整型值
     */
    private static long ipToLong(String ip) {
        String[] parts = ip.split("\\.");
        if (parts.length != 4) {
            throw new IllegalArgumentException("Invalid IP address: " + ip);
        }
        
        long result = 0;
        for (int i = 0; i < 4; i++) {
            int part = Integer.parseInt(parts[i]);
            if (part < 0 || part > 255) {
                throw new IllegalArgumentException("Invalid IP address: " + ip);
            }
            result = (result << 8) + part;
        }
        
        return result;
    }
    
    /**
     * 验证IP地址格式
     * 
     * @param ip IP地址
     * @return true-有效，false-无效
     */
    public static boolean isValidIp(String ip) {
        if (ip == null || ip.trim().isEmpty()) {
            return false;
        }
        
        try {
            InetAddress.getByName(ip);
            return true;
        } catch (UnknownHostException e) {
            return false;
        }
    }
    
    /**
     * 验证CIDR格式
     * 
     * @param cidr CIDR格式（如：192.168.1.0/24）
     * @return true-有效，false-无效
     */
    public static boolean isValidCidr(String cidr) {
        if (cidr == null || cidr.trim().isEmpty()) {
            return false;
        }
        
        try {
            String[] parts = cidr.split("/");
            if (parts.length != 2) {
                return false;
            }
            
            String ip = parts[0].trim();
            int prefixLength = Integer.parseInt(parts[1].trim());
            
            if (prefixLength < 0 || prefixLength > 32) {
                return false;
            }
            
            return isValidIp(ip);
        } catch (Exception e) {
            return false;
        }
    }
}

