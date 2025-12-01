import request from '@/utils/request'

/**
 * 获取登录日志列表
 * @param {Object} params - 查询参数 (pageNo, pageSize, userId, username, account, loginIp, status, riskLevel)
 * @returns {Promise}
 */
export function getLoginLogList(params) {
  return request({
    url: '/admin/system/user-login-logs',
    method: 'get',
    params
  })
}

/**
 * 根据ID获取登录日志详情
 * @param {number} id - 日志ID
 * @returns {Promise}
 */
export function getLoginLogById(id) {
  return request({
    url: `/admin/system/user-login-logs/${id}`,
    method: 'get'
  })
}

/**
 * 删除登录日志
 * @param {number} id - 日志ID
 * @returns {Promise}
 */
export function deleteLoginLog(id) {
  return request({
    url: `/admin/system/user-login-logs/${id}`,
    method: 'delete'
  })
}

/**
 * 批量删除登录日志
 * @param {Array<number>} ids - 日志ID列表
 * @returns {Promise}
 */
export function batchDeleteLoginLogs(ids) {
  return request({
    url: '/admin/system/user-login-logs/batch',
    method: 'delete',
    data: ids
  })
}

/**
 * 清理指定天数之前的日志
 * @param {number} days - 天数
 * @returns {Promise}
 */
export function cleanLoginLogs(days) {
  return request({
    url: '/admin/system/user-login-logs/clean',
    method: 'delete',
    params: { days }
  })
}

