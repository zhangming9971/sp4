package org.co.config.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.co.framework.annotation.RequiresLogin;
import org.co.framework.annotation.RequiresPermission;
import org.co.framework.annotation.RequiresRole;
import org.co.framework.enums.ErrorCode;
import org.co.framework.exception.BusinessException;
import org.co.framework.service.UserPermissionCacheService;
import org.co.framework.util.JwtUtil;
import org.co.framework.util.TenantContext;
import org.co.framework.util.UserContext;
import io.jsonwebtoken.Claims;
import org.co.service.SysUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

/**
 * 权限拦截器
 * 
 * 用于拦截请求并验证用户权限
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Component
public class PermissionInterceptor implements HandlerInterceptor {
    
    private static final Logger log = LoggerFactory.getLogger(PermissionInterceptor.class);
    
    @Autowired
    private SysUserService sysUserService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private UserPermissionCacheService userPermissionCacheService;
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 只处理方法级别的请求
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        
        HandlerMethod handlerMethod = (HandlerMethod) handler;
        Method method = handlerMethod.getMethod();
        Class<?> clazz = handlerMethod.getBeanType();
        
        // 从 Token 中获取当前用户信息
        Long userId = getCurrentUserId(request);
        String username = getCurrentUsername(request);
        
        // 设置到 UserContext
        if (userId != null) {
            UserContext.setUserId(userId);
        }
        if (username != null) {
            UserContext.setUsername(username);
        }
        
        // 获取并设置租户ID（优先从请求头获取，其次从Token获取，最后使用默认值）
        Long tenantId = getCurrentTenantId(request);
        TenantContext.setTenantId(tenantId);
        
        // 检查是否需要登录
        if (hasRequiresLogin(method, clazz)) {
            if (userId == null) {
                throw new BusinessException(ErrorCode.PERMISSION_REQUIRED);
            }
        }
        
        // 如果未登录，跳过权限和角色检查
        if (userId == null) {
            return true;
        }
        
        // 从 Redis 缓存获取用户权限和角色（缓存不存在时自动从数据库查询并缓存）
        List<String> userRoles = sysUserService.getRoleCodesByUserId(userId);
        List<String> userPermissions = sysUserService.getPermissionCodesByUserId(userId);
        
        // 检查角色权限
        RequiresRole requiresRole = getRequiresRole(method, clazz);
        if (requiresRole != null) {
            if (!checkRole(userRoles, requiresRole)) {
                log.warn("用户 {} 没有所需角色: {}", userId, Arrays.toString(requiresRole.value()));
                throw new BusinessException(ErrorCode.PERMISSION_DENIED);
            }
        }
        
        // 检查权限
        RequiresPermission requiresPermission = getRequiresPermission(method, clazz);
        if (requiresPermission != null) {
            if (!checkPermission(userPermissions, requiresPermission)) {
                log.warn("用户 {} 没有所需权限: {}", userId, Arrays.toString(requiresPermission.value()));
                throw new BusinessException(ErrorCode.PERMISSION_DENIED);
            }
        }
        
        return true;
    }
    
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 请求完成后清理 UserContext 和 TenantContext
        UserContext.clear();
        TenantContext.clear();
    }
    
    /**
     * 从 Token 中获取当前用户ID
     */
    private Long getCurrentUserId(HttpServletRequest request) {
        String token = extractToken(request);
        if (token != null && jwtUtil.validateToken(token)) {
            return jwtUtil.getUserIdFromToken(token);
        }
        return null;
    }
    
    /**
     * 从 Token 中获取当前用户名
     */
    private String getCurrentUsername(HttpServletRequest request) {
        String token = extractToken(request);
        if (token != null && jwtUtil.validateToken(token)) {
            return jwtUtil.getUsernameFromToken(token);
        }
        return null;
    }
    
    /**
     * 从请求中提取 Token
     */
    private String extractToken(HttpServletRequest request) {
        String authHeader = request.getHeader(JwtUtil.TOKEN_HEADER);
        if (authHeader != null) {
            return jwtUtil.extractTokenFromHeader(authHeader);
        }
        return null;
    }
    
    /**
     * 获取当前租户ID
     * 优先级：请求头 X-Tenant-Id > JWT Token > 默认值 1L（系统租户）
     */
    private Long getCurrentTenantId(HttpServletRequest request) {
        // 1. 优先从请求头获取
        String tenantIdHeader = request.getHeader("X-Tenant-Id");
        if (tenantIdHeader != null && !tenantIdHeader.isEmpty()) {
            try {
                return Long.parseLong(tenantIdHeader);
            } catch (NumberFormatException e) {
                log.warn("请求头 X-Tenant-Id 格式错误: {}", tenantIdHeader);
            }
        }
        
        // 2. 尝试从JWT Token中获取（如果Token中包含tenantId）
        String token = extractToken(request);
        if (token != null && jwtUtil.validateToken(token)) {
            try {
                Claims claims = jwtUtil.getClaimsFromToken(token);
                if (claims != null && claims.get("tenantId") != null) {
                    Object tenantIdObj = claims.get("tenantId");
                    if (tenantIdObj instanceof Number) {
                        return ((Number) tenantIdObj).longValue();
                    }
                }
            } catch (Exception e) {
                log.debug("从Token中获取租户ID失败: {}", e.getMessage());
            }
        }
        
        // 3. 返回默认值（系统租户）
        return 1L;
    }
    
    /**
     * 检查是否需要登录
     */
    private boolean hasRequiresLogin(Method method, Class<?> clazz) {
        RequiresLogin methodAnnotation = method.getAnnotation(RequiresLogin.class);
        RequiresLogin classAnnotation = clazz.getAnnotation(RequiresLogin.class);
        return methodAnnotation != null || classAnnotation != null;
    }
    
    /**
     * 获取 RequiresRole 注解
     */
    private RequiresRole getRequiresRole(Method method, Class<?> clazz) {
        RequiresRole methodAnnotation = method.getAnnotation(RequiresRole.class);
        if (methodAnnotation != null) {
            return methodAnnotation;
        }
        return clazz.getAnnotation(RequiresRole.class);
    }
    
    /**
     * 获取 RequiresPermission 注解
     */
    private RequiresPermission getRequiresPermission(Method method, Class<?> clazz) {
        RequiresPermission methodAnnotation = method.getAnnotation(RequiresPermission.class);
        if (methodAnnotation != null) {
            return methodAnnotation;
        }
        return clazz.getAnnotation(RequiresPermission.class);
    }
    
    /**
     * 检查角色
     */
    private boolean checkRole(List<String> userRoles, RequiresRole requiresRole) {
        String[] requiredRoles = requiresRole.value();
        if (requiredRoles == null || requiredRoles.length == 0) {
            return true;
        }
        
        if (requiresRole.logical() == RequiresRole.Logical.AND) {
            // 需要拥有所有角色
            return userRoles.containsAll(Arrays.asList(requiredRoles));
        } else {
            // 拥有任意一个角色即可
            return Arrays.stream(requiredRoles).anyMatch(userRoles::contains);
        }
    }
    
    /**
     * 检查权限
     */
    private boolean checkPermission(List<String> userPermissions, RequiresPermission requiresPermission) {
        String[] requiredPermissions = requiresPermission.value();
        if (requiredPermissions == null || requiredPermissions.length == 0) {
            return true;
        }
        
        if (requiresPermission.logical() == RequiresPermission.Logical.AND) {
            // 需要拥有所有权限
            return userPermissions.containsAll(Arrays.asList(requiredPermissions));
        } else {
            // 拥有任意一个权限即可
            return Arrays.stream(requiredPermissions).anyMatch(userPermissions::contains);
        }
    }
}
