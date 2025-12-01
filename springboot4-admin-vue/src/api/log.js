import request from '@/utils/request'

/**
 * 获取操作日志列表（分页）
 * @param {Object} params - 查询参数（包含pageNo, pageSize等）
 * @returns {Promise}
 */
export function getOperateLogList(params) {
  return request({
    url: '/admin/system/operate-logs',
    method: 'get',
    params
  })
}

/**
 * 获取操作日志详情
 * @param {number} id - 日志ID
 * @returns {Promise}
 */
export function getOperateLogById(id) {
  return request({
    url: `/admin/system/operate-logs/${id}`,
    method: 'get'
  })
}

/**
 * 删除操作日志
 * @param {number} id - 日志ID
 * @returns {Promise}
 */
export function deleteOperateLog(id) {
  return request({
    url: `/admin/system/operate-logs/${id}`,
    method: 'delete'
  })
}

/**
 * 批量删除操作日志
 * @param {Array<number>} ids - 日志ID列表
 * @returns {Promise}
 */
export function batchDeleteOperateLog(ids) {
  return request({
    url: '/admin/system/operate-logs/batch',
    method: 'delete',
    data: ids
  })
}

/**
 * 获取访问日志列表（分页）
 * @param {Object} params - 查询参数（包含pageNo, pageSize等）
 * @returns {Promise}
 */
export function getAccessLogList(params) {
  return request({
    url: '/admin/system/access-logs',
    method: 'get',
    params
  })
}

/**
 * 获取访问日志详情
 * @param {number} id - 日志ID
 * @returns {Promise}
 */
export function getAccessLogById(id) {
  return request({
    url: `/admin/system/access-logs/${id}`,
    method: 'get'
  })
}

/**
 * 删除访问日志
 * @param {number} id - 日志ID
 * @returns {Promise}
 */
export function deleteAccessLog(id) {
  return request({
    url: `/admin/system/access-logs/${id}`,
    method: 'delete'
  })
}

/**
 * 批量删除访问日志
 * @param {Array<number>} ids - 日志ID列表
 * @returns {Promise}
 */
export function batchDeleteAccessLog(ids) {
  return request({
    url: '/admin/system/access-logs/batch',
    method: 'delete',
    data: ids
  })
}

/**
 * 获取错误日志列表（分页）
 * @param {Object} params - 查询参数（包含pageNo, pageSize等）
 * @returns {Promise}
 */
export function getErrorLogList(params) {
  return request({
    url: '/admin/system/error-logs',
    method: 'get',
    params
  })
}

/**
 * 获取错误日志详情
 * @param {number} id - 日志ID
 * @returns {Promise}
 */
export function getErrorLogById(id) {
  return request({
    url: `/admin/system/error-logs/${id}`,
    method: 'get'
  })
}

/**
 * 处理错误日志
 * @param {number} id - 日志ID
 * @param {string} handleRemark - 处理备注
 * @returns {Promise}
 */
export function handleErrorLog(id, handleRemark) {
  return request({
    url: `/admin/system/error-logs/${id}/handle`,
    method: 'put',
    data: { handleRemark }
  })
}

/**
 * 删除错误日志
 * @param {number} id - 日志ID
 * @returns {Promise}
 */
export function deleteErrorLog(id) {
  return request({
    url: `/admin/system/error-logs/${id}`,
    method: 'delete'
  })
}

/**
 * 批量删除错误日志
 * @param {Array<number>} ids - 日志ID列表
 * @returns {Promise}
 */
export function batchDeleteErrorLog(ids) {
  return request({
    url: '/admin/system/error-logs/batch',
    method: 'delete',
    data: ids
  })
}

/**
 * 获取操作日志统计信息
 * @returns {Promise}
 */
export function getOperateLogStatistics() {
  return request({
    url: '/admin/system/operate-logs/statistics',
    method: 'get'
  })
}

/**
 * 清理操作日志
 * @param {number} days - 清理多少天前的日志
 * @returns {Promise}
 */
export function cleanOperateLogs(days) {
  return request({
    url: '/admin/system/operate-logs/clean',
    method: 'delete',
    params: { days }
  })
}

/**
 * 清理访问日志
 * @param {number} days - 清理多少天前的日志
 * @returns {Promise}
 */
export function cleanAccessLogs(days) {
  return request({
    url: '/admin/system/access-logs/clean',
    method: 'delete',
    params: { days }
  })
}

/**
 * 清理错误日志
 * @param {number} days - 清理多少天前的日志
 * @returns {Promise}
 */
export function cleanErrorLogs(days) {
  return request({
    url: '/admin/system/error-logs/clean',
    method: 'delete',
    params: { days }
  })
}

/**
 * 获取访问日志统计信息
 * @returns {Promise}
 */
export function getAccessLogStatistics() {
  return request({
    url: '/admin/system/access-logs/statistics',
    method: 'get'
  })
}

/**
 * 获取错误日志统计信息
 * @returns {Promise}
 */
export function getErrorLogStatistics() {
  return request({
    url: '/admin/system/error-logs/statistics',
    method: 'get'
  })
}

