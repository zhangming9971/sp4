package org.co.framework.util;

/**
 * 用户上下文工具类
 * 
 * 用于存储当前登录用户信息（基ThreadLocal
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public class UserContext {
    
    /**
     * 当前用户ID
     */
    private static final ThreadLocal<Long> USER_ID = new ThreadLocal<>();
    
    /**
     * 当前用户
     */
    private static final ThreadLocal<String> USERNAME = new ThreadLocal<>();
    
    /**
     * 设置当前用户ID
     * 
     * @param userId 用户ID
     */
    public static void setUserId(Long userId) {
        USER_ID.set(userId);
    }
    
    /**
     * 获取当前用户ID
     * 
     * @return 用户ID
     */
    public static Long getUserId() {
        return USER_ID.get();
    }
    
    /**
     * 设置当前用户
     * 
     * @param username 用户�?
     */
    public static void setUsername(String username) {
        USERNAME.set(username);
    }
    
    /**
     * 获取当前用户�?
     * 
     * @return 用户�?
     */
    public static String getUsername() {
        return USERNAME.get();
    }
    
    /**
     * 清除当前用户信息
     */
    public static void clear() {
        USER_ID.remove();
        USERNAME.remove();
    }
}


