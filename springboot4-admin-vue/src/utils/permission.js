/**
 * 权限工具函数
 */

import { useUserStore } from '@/stores/user'

/**
 * 检查用户是否有指定权限
 * @param {string|string[]} permission - 权限编码或权限编码数组
 * @returns {boolean}
 */
export function hasPermission(permission) {
  const userStore = useUserStore()
  const userPermissions = userStore.userInfo?.permissions || []
  
  if (!permission) return true
  
  if (Array.isArray(permission)) {
    // 数组：只要有一个权限即可（OR 逻辑）
    return permission.some(p => userPermissions.includes(p))
  }
  
  return userPermissions.includes(permission)
}

/**
 * 检查用户是否有所有指定权限（AND 逻辑）
 * @param {string|string[]} permissions - 权限编码或权限编码数组
 * @returns {boolean}
 */
export function hasAllPermissions(permissions) {
  const userStore = useUserStore()
  const userPermissions = userStore.userInfo?.permissions || []
  
  if (!permissions) return true
  
  const perms = Array.isArray(permissions) ? permissions : [permissions]
  return perms.every(p => userPermissions.includes(p))
}

/**
 * 检查用户是否有指定角色
 * @param {string|string[]} role - 角色编码或角色编码数组
 * @returns {boolean}
 */
export function hasRole(role) {
  const userStore = useUserStore()
  const userRoles = userStore.userInfo?.roles || []
  
  if (!role) return true
  
  if (Array.isArray(role)) {
    // 数组：只要有一个角色即可（OR 逻辑）
    return role.some(r => userRoles.includes(r))
  }
  
  return userRoles.includes(role)
}

/**
 * 检查用户是否有所有指定角色（AND 逻辑）
 * @param {string|string[]} roles - 角色编码或角色编码数组
 * @returns {boolean}
 */
export function hasAllRoles(roles) {
  const userStore = useUserStore()
  const userRoles = userStore.userInfo?.roles || []
  
  if (!roles) return true
  
  const roleList = Array.isArray(roles) ? roles : [roles]
  return roleList.every(r => userRoles.includes(r))
}

/**
 * 检查用户是否已登录
 * @returns {boolean}
 */
export function isLoggedIn() {
  const userStore = useUserStore()
  return userStore.isLoggedIn
}


