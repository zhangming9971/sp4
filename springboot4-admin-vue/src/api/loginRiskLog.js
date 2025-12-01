import request from '@/utils/request'

/**
 * 获取风险记录列表
 * @param {Object} params - 查询参数 (pageNo, pageSize, userId, username, userType, riskType, riskLevel, handleStatus)
 * @returns {Promise}
 */
export function getRiskLogList(params) {
  return request({
    url: '/admin/system/login-risk-logs',
    method: 'get',
    params
  })
}

/**
 * 根据ID获取风险记录详情
 * @param {number} id - 记录ID
 * @returns {Promise}
 */
export function getRiskLogById(id) {
  return request({
    url: `/admin/system/login-risk-logs/${id}`,
    method: 'get'
  })
}

/**
 * 处理风险记录
 * @param {number} id - 记录ID
 * @param {Object} data - 处理信息 (handleRemark)
 * @returns {Promise}
 */
export function handleRiskLog(id, data) {
  return request({
    url: `/admin/system/login-risk-logs/${id}/handle`,
    method: 'put',
    data
  })
}

/**
 * 删除风险记录
 * @param {number} id - 记录ID
 * @returns {Promise}
 */
export function deleteRiskLog(id) {
  return request({
    url: `/admin/system/login-risk-logs/${id}`,
    method: 'delete'
  })
}

/**
 * 批量删除风险记录
 * @param {Array<number>} ids - 记录ID列表
 * @returns {Promise}
 */
export function batchDeleteRiskLogs(ids) {
  return request({
    url: '/admin/system/login-risk-logs/batch',
    method: 'delete',
    data: ids
  })
}

