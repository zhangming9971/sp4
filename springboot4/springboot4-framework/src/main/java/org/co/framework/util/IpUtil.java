package org.co.framework.util;

import jakarta.servlet.http.HttpServletRequest;
import java.math.BigInteger;
import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.regex.Pattern;

/**
 * IP地址工具
 * 支持IPv4和IPv6地址的解析、验证和转换
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public class IpUtil {
    
    /**
     * IPv4地址正则表达
     */
    private static final Pattern IPV4_PATTERN = Pattern.compile(
        "^((25[0-5]|2[0-4]\\d|[01]?\\d\\d?)\\.){3}(25[0-5]|2[0-4]\\d|[01]?\\d\\d?)$"
    );
    
    /**
     * IPv6地址正则表达式（简化版�?
     */
    private static final Pattern IPV6_PATTERN = Pattern.compile(
        "^([0-9a-fA-F]{1,4}:){7}[0-9a-fA-F]{1,4}$|^::1$|^::$|^([0-9a-fA-F]{1,4}:){1,7}:$|^:([0-9a-fA-F]{1,4}:){1,6}[0-9a-fA-F]{1,4}$|^([0-9a-fA-F]{1,4}:){1,6}:[0-9a-fA-F]{1,4}$|^([0-9a-fA-F]{1,4}:){1,5}(:[0-9a-fA-F]{1,4}){1,2}$|^([0-9a-fA-F]{1,4}:){1,4}(:[0-9a-fA-F]{1,4}){1,3}$|^([0-9a-fA-F]{1,4}:){1,3}(:[0-9a-fA-F]{1,4}){1,4}$|^([0-9a-fA-F]{1,4}:){1,2}(:[0-9a-fA-F]{1,4}){1,5}$|^[0-9a-fA-F]{1,4}:((:[0-9a-fA-F]{1,4}){1,6})$|^:((:[0-9a-fA-F]{1,4}){1,7}|:)$"
    );
    
    /**
     * 获取客户端IP地址
     * 
     * @param request HTTP请求
     * @return IP地址
     */
    public static String getClientIp(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        
        // 处理多个IP的情况（取第一个）
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        
        // 处理IPv6的本地地址
        if ("0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip)) {
            ip = "127.0.0.1";
        }
        
        return ip;
    }
    
    /**
     * 验证是否为有效的IPv4地址
     * 
     * @param ip IP地址
     * @return true表示是有效的IPv4地址
     */
    public static boolean isValidIPv4(String ip) {
        if (ip == null || ip.isEmpty()) {
            return false;
        }
        return IPV4_PATTERN.matcher(ip).matches();
    }
    
    /**
     * 验证是否为有效的IPv6地址
     * 
     * @param ip IP地址
     * @return true表示是有效的IPv6地址
     */
    public static boolean isValidIPv6(String ip) {
        if (ip == null || ip.isEmpty()) {
            return false;
        }
        try {
            InetAddress addr = InetAddress.getByName(ip);
            return addr instanceof Inet6Address;
        } catch (UnknownHostException e) {
            return false;
        }
    }
    
    /**
     * 验证是否为有效的IP地址（IPv4或IPv6�?
     * 
     * @param ip IP地址
     * @return true表示是有效的IP地址
     */
    public static boolean isValidIp(String ip) {
        return isValidIPv4(ip) || isValidIPv6(ip);
    }
    
    /**
     * 判断IP地址类型
     * 
     * @param ip IP地址
     * @return IP类型：IPv4、IPv6或UNKNOWN
     */
    public static IpType getIpType(String ip) {
        if (isValidIPv4(ip)) {
            return IpType.IPv4;
        } else if (isValidIPv6(ip)) {
            return IpType.IPv6;
        } else {
            return IpType.UNKNOWN;
        }
    }
    
    /**
     * 将IPv4地址转换为长整型
     * 
     * @param ip IPv4地址
     * @return 长整型值，如果IP无效则返�?1
     */
    public static long ipv4ToLong(String ip) {
        if (!isValidIPv4(ip)) {
            return -1;
        }
        
        String[] parts = ip.split("\\.");
        long result = 0;
        for (int i = 0; i < 4; i++) {
            result = (result << 8) + Integer.parseInt(parts[i]);
        }
        return result;
    }
    
    /**
     * 将长整型转换为IPv4地址
     * 
     * @param ipLong 长整型�?
     * @return IPv4地址
     */
    public static String longToIPv4(long ipLong) {
        if (ipLong < 0 || ipLong > 0xFFFFFFFFL) {
            return null;
        }
        
        return String.format("%d.%d.%d.%d",
            (ipLong >>> 24) & 0xFF,
            (ipLong >>> 16) & 0xFF,
            (ipLong >>> 8) & 0xFF,
            ipLong & 0xFF
        );
    }
    
    /**
     * 将IPv6地址转换为BigInteger
     * 
     * @param ip IPv6地址
     * @return BigInteger值，如果IP无效则返回null
     */
    public static BigInteger ipv6ToBigInteger(String ip) {
        if (!isValidIPv6(ip)) {
            return null;
        }
        
        try {
            InetAddress addr = InetAddress.getByName(ip);
            if (addr instanceof Inet6Address) {
                byte[] bytes = addr.getAddress();
                return new BigInteger(1, bytes);
            }
        } catch (UnknownHostException e) {
            // ignore
        }
        return null;
    }
    
    /**
     * 检查是否为内网IPv4地址
     * 
     * @param ip IPv4地址
     * @return true表示是内网IP
     */
    public static boolean isPrivateIPv4(String ip) {
        if (!isValidIPv4(ip)) {
            return false;
        }
        
        long ipLong = ipv4ToLong(ip);
        
        // 10.0.0.0/8
        if (ipLong >= ipv4ToLong("10.0.0.0") && ipLong <= ipv4ToLong("10.255.255.255")) {
            return true;
        }
        
        // 172.16.0.0/12
        if (ipLong >= ipv4ToLong("172.16.0.0") && ipLong <= ipv4ToLong("172.31.255.255")) {
            return true;
        }
        
        // 192.168.0.0/16
        if (ipLong >= ipv4ToLong("192.168.0.0") && ipLong <= ipv4ToLong("192.168.255.255")) {
            return true;
        }
        
        // 127.0.0.0/8 (localhost)
        if (ipLong >= ipv4ToLong("127.0.0.0") && ipLong <= ipv4ToLong("127.255.255.255")) {
            return true;
        }
        
        // 169.254.0.0/16 (link-local)
        if (ipLong >= ipv4ToLong("169.254.0.0") && ipLong <= ipv4ToLong("169.254.255.255")) {
            return true;
        }
        
        return false;
    }
    
    /**
     * 检查是否为内网IPv6地址
     * 
     * @param ip IPv6地址
     * @return true表示是内网IP
     */
    public static boolean isPrivateIPv6(String ip) {
        if (!isValidIPv6(ip)) {
            return false;
        }
        
        try {
            InetAddress addr = InetAddress.getByName(ip);
            if (addr instanceof Inet6Address) {
                // ::1 (localhost)
                if (ip.equals("::1") || ip.equals("0:0:0:0:0:0:0:1")) {
                    return true;
                }
                
                // fe80::/10 (link-local)
                if (ip.toLowerCase().startsWith("fe80:")) {
                    return true;
                }
                
                // fc00::/7 (unique local)
                BigInteger ipBigInt = ipv6ToBigInteger(ip);
                if (ipBigInt != null) {
                    BigInteger fc00 = new BigInteger("fc000000000000000000000000000000", 16);
                    BigInteger fe00 = new BigInteger("fe000000000000000000000000000000", 16);
                    if (ipBigInt.compareTo(fc00) >= 0 && ipBigInt.compareTo(fe00) < 0) {
                        return true;
                    }
                }
            }
        } catch (UnknownHostException e) {
            return false;
        }
        
        return false;
    }
    
    /**
     * 检查是否为内网IP地址（IPv4或IPv6�?
     * 
     * @param ip IP地址
     * @return true表示是内网IP
     */
    public static boolean isPrivateIp(String ip) {
        if (isValidIPv4(ip)) {
            return isPrivateIPv4(ip);
        } else if (isValidIPv6(ip)) {
            return isPrivateIPv6(ip);
        }
        return false;
    }
    
    /**
     * 检查是否为公网IP地址
     * 
     * @param ip IP地址
     * @return true表示是公网IP
     */
    public static boolean isPublicIp(String ip) {
        return isValidIp(ip) && !isPrivateIp(ip);
    }
    
    /**
     * 格式化IPv6地址（展开压缩格式�?
     * 
     * @param ip IPv6地址
     * @return 格式化后的IPv6地址
     */
    public static String expandIPv6(String ip) {
        if (!isValidIPv6(ip)) {
            return ip;
        }
        
        try {
            InetAddress addr = InetAddress.getByName(ip);
            if (addr instanceof Inet6Address) {
                byte[] bytes = addr.getAddress();
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < bytes.length; i += 2) {
                    if (i > 0) {
                        sb.append(":");
                    }
                    int high = (bytes[i] & 0xFF) << 8;
                    int low = bytes[i + 1] & 0xFF;
                    sb.append(String.format("%04x", high | low));
                }
                return sb.toString();
            }
        } catch (UnknownHostException e) {
            // ignore
        }
        return ip;
    }
    
    /**
     * 压缩IPv6地址（使�?:简化）
     * 
     * @param ip IPv6地址
     * @return 压缩后的IPv6地址
     */
    public static String compressIPv6(String ip) {
        if (!isValidIPv6(ip)) {
            return ip;
        }
        
        try {
            InetAddress addr = InetAddress.getByName(ip);
            if (addr instanceof Inet6Address) {
                return addr.getHostAddress();
            }
        } catch (UnknownHostException e) {
            // ignore
        }
        return ip;
    }
    
    /**
     * 解析IP地址信息
     * 
     * @param ip IP地址
     * @return IP信息对象
     */
    public static IpInfo parseIp(String ip) {
        IpInfo info = new IpInfo();
        info.setIp(ip);
        info.setType(getIpType(ip));
        info.setValid(isValidIp(ip));
        info.setPrivate(isPrivateIp(ip));
        info.setPublic(isPublicIp(ip));
        
        if (isValidIPv4(ip)) {
            info.setIpv4Long(ipv4ToLong(ip));
        } else if (isValidIPv6(ip)) {
            info.setIpv6BigInteger(ipv6ToBigInteger(ip));
            info.setExpandedIPv6(expandIPv6(ip));
            info.setCompressedIPv6(compressIPv6(ip));
        }
        
        return info;
    }
    
    /**
     * IP类型枚举
     */
    public enum IpType {
        IPv4,
        IPv6,
        UNKNOWN
    }
    
    /**
     * IP信息�?
     */
    public static class IpInfo {
        private String ip;
        private IpType type;
        private boolean valid;
        private boolean isPrivate;
        private boolean isPublic;
        private Long ipv4Long;
        private BigInteger ipv6BigInteger;
        private String expandedIPv6;
        private String compressedIPv6;
        
        // Getters and Setters
        public String getIp() {
            return ip;
        }
        
        public void setIp(String ip) {
            this.ip = ip;
        }
        
        public IpType getType() {
            return type;
        }
        
        public void setType(IpType type) {
            this.type = type;
        }
        
        public boolean isValid() {
            return valid;
        }
        
        public void setValid(boolean valid) {
            this.valid = valid;
        }
        
        public boolean isPrivate() {
            return isPrivate;
        }
        
        public void setPrivate(boolean aPrivate) {
            isPrivate = aPrivate;
        }
        
        public boolean isPublic() {
            return isPublic;
        }
        
        public void setPublic(boolean aPublic) {
            isPublic = aPublic;
        }
        
        public Long getIpv4Long() {
            return ipv4Long;
        }
        
        public void setIpv4Long(Long ipv4Long) {
            this.ipv4Long = ipv4Long;
        }
        
        public BigInteger getIpv6BigInteger() {
            return ipv6BigInteger;
        }
        
        public void setIpv6BigInteger(BigInteger ipv6BigInteger) {
            this.ipv6BigInteger = ipv6BigInteger;
        }
        
        public String getExpandedIPv6() {
            return expandedIPv6;
        }
        
        public void setExpandedIPv6(String expandedIPv6) {
            this.expandedIPv6 = expandedIPv6;
        }
        
        public String getCompressedIPv6() {
            return compressedIPv6;
        }
        
        public void setCompressedIPv6(String compressedIPv6) {
            this.compressedIPv6 = compressedIPv6;
        }
        
        @Override
        public String toString() {
            return "IpInfo{" +
                "ip='" + ip + '\'' +
                ", type=" + type +
                ", valid=" + valid +
                ", isPrivate=" + isPrivate +
                ", isPublic=" + isPublic +
                ", ipv4Long=" + ipv4Long +
                ", ipv6BigInteger=" + ipv6BigInteger +
                ", expandedIPv6='" + expandedIPv6 + '\'' +
                ", compressedIPv6='" + compressedIPv6 + '\'' +
                '}';
        }
    }
}


