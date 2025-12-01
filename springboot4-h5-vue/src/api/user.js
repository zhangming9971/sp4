/**
 * H5用户API
 * 接口路径：/api/h5/user
 */

import request from '@/utils/request'

/**
 * 用户注册
 * @param {Object} data - 注册数据
 * @param {string} data.username - 用户名
 * @param {string} data.password - 密码
 * @param {string} data.confirmPassword - 确认密码
 * @param {string} data.email - 邮箱（可选）
 * @param {string} data.phone - 手机号（可选）
 * @param {string} data.agentInviteCode - 代理邀请码（可选）
 * @returns {Promise}
 */
export function register(data) {
  return request({
    url: '/api/h5/user/register',
    method: 'post',
    data
  })
}

/**
 * 用户登录（与auth/login相同，但使用user接口）
 * @param {Object} data - 登录数据
 * @param {string} data.account - 账号（用户名/邮箱/手机号）
 * @param {string} data.password - 密码
 * @returns {Promise}
 */
export function login(data) {
  return request({
    url: '/api/h5/user/login',
    method: 'post',
    data
  })
}

/**
 * 获取当前登录用户信息
 * @returns {Promise}
 */
export function getCurrentUser() {
  return request({
    url: '/api/h5/user/me',
    method: 'get'
  })
}

/**
 * 更新用户信息
 * @param {Object} data - 用户信息
 * @returns {Promise}
 */
export function updateUserInfo(data) {
  return request({
    url: '/api/h5/user/me',
    method: 'put',
    data
  })
}

/**
 * 修改密码
 * @param {Object} data - 密码数据
 * @param {string} data.oldPassword - 旧密码
 * @param {string} data.newPassword - 新密码
 * @returns {Promise}
 */
export function changePassword(data) {
  return request({
    url: '/api/h5/user/password',
    method: 'put',
    data
  })
}

/**
 * 更新实名信息
 * @param {Object} data - 实名信息
 * @param {string} data.realName - 真实姓名
 * @param {string} data.idCard - 身份证号
 * @returns {Promise}
 */
export function updateRealName(data) {
  return request({
    url: '/api/h5/user/real-name',
    method: 'put',
    data
  })
}

/**
 * 更新紧急联系人
 * @param {Object} data - 紧急联系人信息
 * @param {string} data.contactName - 联系人姓名
 * @param {string} data.contactPhone - 联系人电话
 * @param {string} data.contactRelation - 联系人关系
 * @returns {Promise}
 */
export function updateEmergencyContact(data) {
  return request({
    url: '/api/h5/user/emergency-contact',
    method: 'put',
    data
  })
}

/**
 * 检查用户名是否可用
 * @param {string} username - 用户名
 * @returns {Promise}
 */
export function checkUsername(username) {
  return request({
    url: '/api/h5/user/check-username',
    method: 'get',
    params: { username }
  })
}

/**
 * 检查邮箱是否可用
 * @param {string} email - 邮箱
 * @returns {Promise}
 */
export function checkEmail(email) {
  return request({
    url: '/api/h5/user/check-email',
    method: 'get',
    params: { email }
  })
}

/**
 * 检查手机号是否可用
 * @param {string} phone - 手机号
 * @returns {Promise}
 */
export function checkPhone(phone) {
  return request({
    url: '/api/h5/user/check-phone',
    method: 'get',
    params: { phone }
  })
}

/**
 * 发送注册验证码
 * @param {Object} data - 发送验证码数据
 * @param {string} data.email - 邮箱（可选）
 * @param {string} data.phone - 手机号（可选）
 * @param {string} data.type - 验证码类型（email/sms）
 * @returns {Promise}
 */
export function sendRegisterCode(data) {
  return request({
    url: '/api/h5/user/send-register-code',
    method: 'post',
    data
  })
}

