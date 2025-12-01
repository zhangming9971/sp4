/**
 * H5认证API
 * 接口路径：/api/h5/auth
 */

import request from '@/utils/request'

/**
 * H5用户登录
 * 支持用户名、邮箱、手机号三种登录方式
 * @param {Object} data - 登录数据
 * @param {string} data.account - 账号（用户名/邮箱/手机号）
 * @param {string} data.password - 密码
 * @returns {Promise}
 */
export function login(data) {
  return request({
    url: '/api/h5/auth/login',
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
    url: '/api/h5/auth/refresh',
    method: 'post',
    data
  })
}

/**
 * H5用户登出
 * @returns {Promise}
 */
export function logout() {
  return request({
    url: '/api/h5/auth/logout',
    method: 'post'
  })
}

/**
 * 发送重置密码验证码
 * @param {Object} data - 发送验证码数据
 * @param {string} data.email - 邮箱（可选）
 * @param {string} data.phone - 手机号（可选）
 * @returns {Promise}
 */
export function sendResetCode(data) {
  return request({
    url: '/api/h5/auth/send-reset-code',
    method: 'post',
    data
  })
}

/**
 * 验证重置密码验证码
 * @param {Object} data - 验证码数据
 * @param {string} data.email - 邮箱（可选）
 * @param {string} data.phone - 手机号（可选）
 * @param {string} data.code - 验证码
 * @returns {Promise}
 */
export function verifyResetCode(data) {
  return request({
    url: '/api/h5/auth/verify-reset-code',
    method: 'post',
    data
  })
}

/**
 * 重置密码
 * @param {Object} data - 重置密码数据
 * @param {string} data.email - 邮箱（可选）
 * @param {string} data.phone - 手机号（可选）
 * @param {string} data.code - 验证码
 * @param {string} data.newPassword - 新密码
 * @param {string} data.confirmPassword - 确认密码
 * @returns {Promise}
 */
export function resetPassword(data) {
  return request({
    url: '/api/h5/auth/reset-password',
    method: 'post',
    data
  })
}

/**
 * 发送登录验证码（短信验证码登录用）
 * @param {Object} data - 发送验证码数据
 * @param {string} data.phone - 手机号
 * @returns {Promise}
 */
export function sendLoginCode(data) {
  return request({
    url: '/api/h5/auth/send-login-code',
    method: 'post',
    data
  })
}

/**
 * 短信验证码登录
 * @param {Object} data - 登录数据
 * @param {string} data.phone - 手机号
 * @param {string} data.code - 验证码
 * @returns {Promise}
 */
export function loginBySms(data) {
  return request({
    url: '/api/h5/auth/login-sms',
    method: 'post',
    data
  })
}

/**
 * 发送邮箱登录验证码
 * @param {Object} data - 发送验证码数据
 * @param {string} data.email - 邮箱
 * @returns {Promise}
 */
export function sendEmailLoginCode(data) {
  return request({
    url: '/api/h5/auth/send-email-login-code',
    method: 'post',
    data
  })
}

/**
 * 邮箱验证码登录
 * @param {Object} data - 登录数据
 * @param {string} data.email - 邮箱
 * @param {string} data.code - 验证码
 * @returns {Promise}
 */
export function loginByEmail(data) {
  return request({
    url: '/api/h5/auth/login-email',
    method: 'post',
    data
  })
}

