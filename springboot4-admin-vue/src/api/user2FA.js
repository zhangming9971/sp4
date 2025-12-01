import request from '@/utils/request'

/**
 * 生成2FA密钥和QR码（当前用户）
 * @returns {Promise}
 */
export function generateSecretKey() {
  return request({
    url: '/admin/system/user-2fa/generate',
    method: 'post'
  })
}

/**
 * 为指定用户生成2FA密钥和QR码（管理员操作）
 * @param {number} userId - 用户ID
 * @returns {Promise}
 */
export function generateSecretKeyForUser(userId) {
  return request({
    url: `/admin/system/user-2fa/generate/${userId}`,
    method: 'post'
  })
}

/**
 * 启用2FA（当前用户）
 * @param {Object} data - 启用数据 (secretKey, verificationCode)
 * @returns {Promise}
 */
export function enable2FA(data) {
  return request({
    url: '/admin/system/user-2fa/enable',
    method: 'post',
    data
  })
}

/**
 * 禁用2FA（当前用户）
 * @returns {Promise}
 */
export function disable2FA() {
  return request({
    url: '/admin/system/user-2fa/disable',
    method: 'post'
  })
}

/**
 * 禁用指定用户的2FA（管理员操作）
 * @param {number} userId - 用户ID
 * @returns {Promise}
 */
export function disable2FAForUser(userId) {
  return request({
    url: `/admin/system/user-2fa/disable/${userId}`,
    method: 'post'
  })
}

/**
 * 获取2FA信息（当前用户）
 * @returns {Promise}
 */
export function get2FAInfo() {
  return request({
    url: '/admin/system/user-2fa/info',
    method: 'get'
  })
}

/**
 * 检查是否已启用2FA（当前用户）
 * @returns {Promise}
 */
export function is2FAEnabled() {
  return request({
    url: '/admin/system/user-2fa/enabled',
    method: 'get'
  })
}

/**
 * 验证2FA验证码（用于测试）
 * @param {Object} data - 验证数据 (code)
 * @returns {Promise}
 */
export function verifyCode(data) {
  return request({
    url: '/admin/system/user-2fa/verify',
    method: 'post',
    data
  })
}

