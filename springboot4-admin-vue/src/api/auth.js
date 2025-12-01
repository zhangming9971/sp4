import request from '@/utils/request'

/**
 * 登录
 * @param {Object} data - 登录数据
 * @param {string} data.username - 用户名
 * @param {string} data.password - 密码
 * @returns {Promise}
 */
export function login(data) {
  return request({
    url: '/admin/auth/login',
    method: 'post',
    data
  })
}

/**
 * 刷新 Token
 * @param {Object} data - 刷新 Token 数据
 * @param {string} data.refreshToken - 刷新 Token
 * @returns {Promise}
 */
export function refreshToken(data) {
  return request({
    url: '/admin/auth/refresh',
    method: 'post',
    data
  })
}

/**
 * 登出
 * @returns {Promise}
 */
export function logout() {
  return request({
    url: '/admin/auth/logout',
    method: 'post'
  })
}

/**
 * 获取当前用户信息
 * @returns {Promise}
 */
export function getCurrentUser() {
  return request({
    url: '/admin/auth/me',
    method: 'get'
  })
}

/**
 * 获取当前用户的角色和权限
 * @returns {Promise}
 */
export function getUserPermissions() {
  return request({
    url: '/admin/auth/permissions',
    method: 'get'
  })
}

