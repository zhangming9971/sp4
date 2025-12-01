package org.co.framework.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT Token 工具
 * 
 * 用于生成和验�?JWT Token
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Component
public class JwtUtil {
    
    private static final Logger log = LoggerFactory.getLogger(JwtUtil.class);
    
    /**
     * JWT 密钥（从配置中读取，默认值）
     */
    @Value("${jwt.secret:springboot4-secret-key-for-jwt-token-generation-minimum-256-bits}")
    private String secret;
    
    /**
     * Token 过期时间（秒），默认 7 �?
     */
    @Value("${jwt.expiration:604800}")
    private Long expiration;
    
    /**
     * Token 刷新时间（秒），默认 30 �?
     */
    @Value("${jwt.refresh-expiration:2592000}")
    private Long refreshExpiration;
    
    /**
     * Token 前缀
     */
    public static final String TOKEN_PREFIX = "Bearer ";
    
    /**
     * Token 请求头名�?
     */
    public static final String TOKEN_HEADER = "Authorization";
    
    /**
     * 获取签名密钥
     */
    private SecretKey getSigningKey() {
        // 确保密钥长度至少�?256 位（32 字节�?
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            // 如果密钥太短，进行填�?
            byte[] paddedKey = new byte[32];
            System.arraycopy(keyBytes, 0, paddedKey, 0, Math.min(keyBytes.length, 32));
            return Keys.hmacShaKeyFor(paddedKey);
        }
        return Keys.hmacShaKeyFor(keyBytes);
    }
    
    /**
     * 生成 Token
     * 
     * @param userId   用户ID
     * @param username 用户�?
     * @return Token 字符�?
     */
    public String generateToken(Long userId, String username) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("username", username);
        return generateToken(claims, expiration);
    }
    
    /**
     * 生成刷新 Token
     * 
     * @param userId   用户ID
     * @param username 用户�?
     * @return 刷新 Token 字符�?
     */
    public String generateRefreshToken(Long userId, String username) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("username", username);
        claims.put("type", "refresh");
        return generateToken(claims, refreshExpiration);
    }
    
    /**
     * 生成 Token（内部方法）
     * 
     * @param claims    声明
     * @param expiration 过期时间（秒�?
     * @return Token 字符�?
     */
    private String generateToken(Map<String, Object> claims, Long expiration) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration * 1000);
        
        JwtBuilder builder = Jwts.builder()
                .issuedAt(now)
                .expiration(expiryDate);
        
        // 添加自定义声�?
        for (Map.Entry<String, Object> entry : claims.entrySet()) {
            builder.claim(entry.getKey(), entry.getValue());
        }
        
        return builder.signWith(getSigningKey(), Jwts.SIG.HS256)
                .compact();
    }
    
    /**
     * �?Token 中获取用户ID
     * 
     * @param token Token 字符�?
     * @return 用户ID
     */
    public Long getUserIdFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        if (claims != null) {
            Object userId = claims.get("userId");
            if (userId instanceof Number) {
                return ((Number) userId).longValue();
            }
        }
        return null;
    }
    
    /**
     * �?Token 中获取用户名
     * 
     * @param token Token 字符�?
     * @return 用户�?
     */
    public String getUsernameFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        if (claims != null) {
            return claims.get("username", String.class);
        }
        return null;
    }
    
    /**
     * �?Token 中获取过期时�?
     * 
     * @param token Token 字符�?
     * @return 过期时间
     */
    public Date getExpirationDateFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        if (claims != null) {
            return claims.getExpiration();
        }
        return null;
    }
    
    /**
     * �?Token 中获�?Claims（公开方法�?
     * 
     * @param token Token 字符�?
     * @return Claims，如果Token无效则返回null
     */
    public Claims getClaimsFromToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException e) {
            log.warn("Token 已过�? {}", e.getMessage());
            return null;
        } catch (UnsupportedJwtException e) {
            log.warn("不支持的 Token: {}", e.getMessage());
            return null;
        } catch (MalformedJwtException e) {
            log.warn("Token 格式错误: {}", e.getMessage());
            return null;
        } catch (IllegalArgumentException e) {
            log.warn("Token 为空: {}", e.getMessage());
            return null;
        } catch (Exception e) {
            log.error("解析 Token 失败: {}", e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * 验证 Token 是否有效
     * 
     * @param token Token 字符�?
     * @return 是否有效
     */
    public boolean validateToken(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            if (claims != null) {
                return !isTokenExpired(claims);
            }
            return false;
        } catch (Exception e) {
            log.warn("验证 Token 失败: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * 判断 Token 是否过期
     * 
     * @param claims Claims
     * @return 是否过期
     */
    private boolean isTokenExpired(Claims claims) {
        Date expiration = claims.getExpiration();
        return expiration.before(new Date());
    }
    
    /**
     * 判断 Token 是否过期
     * 
     * @param token Token 字符�?
     * @return 是否过期
     */
    public boolean isTokenExpired(String token) {
        Claims claims = getClaimsFromToken(token);
        if (claims != null) {
            return isTokenExpired(claims);
        }
        return true;
    }
    
    /**
     * 从请求头中提�?Token
     * 
     * @param authHeader Authorization 请求�?
     * @return Token 字符串（不包�?Bearer 前缀�?
     */
    public String extractTokenFromHeader(String authHeader) {
        if (authHeader != null && authHeader.startsWith(TOKEN_PREFIX)) {
            return authHeader.substring(TOKEN_PREFIX.length());
        }
        return null;
    }
}


