import request from '@/utils/request'

/**
 * 获取风险配置列表
 * @param {Object} params - 查询参数 (pageNo, pageSize, configKey, configType, status)
 * @returns {Promise}
 */
export function getRiskConfigList(params) {
  return request({
    url: '/admin/system/login-risk-configs',
    method: 'get',
    params
  })
}

/**
 * 根据ID获取风险配置详情
 * @param {number} id - 配置ID
 * @returns {Promise}
 */
export function getRiskConfigById(id) {
  return request({
    url: `/admin/system/login-risk-configs/${id}`,
    method: 'get'
  })
}

/**
 * 根据配置键获取风险配置
 * @param {string} configKey - 配置键
 * @returns {Promise}
 */
export function getRiskConfigByKey(configKey) {
  return request({
    url: `/admin/system/login-risk-configs/key/${configKey}`,
    method: 'get'
  })
}

/**
 * 创建风险配置
 * @param {Object} data - 配置数据
 * @returns {Promise}
 */
export function createRiskConfig(data) {
  return request({
    url: '/admin/system/login-risk-configs',
    method: 'post',
    data
  })
}

/**
 * 更新风险配置
 * @param {number} id - 配置ID
 * @param {Object} data - 配置数据
 * @returns {Promise}
 */
export function updateRiskConfig(id, data) {
  return request({
    url: `/admin/system/login-risk-configs/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除风险配置
 * @param {number} id - 配置ID
 * @returns {Promise}
 */
export function deleteRiskConfig(id) {
  return request({
    url: `/admin/system/login-risk-configs/${id}`,
    method: 'delete'
  })
}

/**
 * 批量删除风险配置
 * @param {Array<number>} ids - 配置ID列表
 * @returns {Promise}
 */
export function batchDeleteRiskConfigs(ids) {
  return request({
    url: '/admin/system/login-risk-configs/batch',
    method: 'delete',
    data: ids
  })
}

