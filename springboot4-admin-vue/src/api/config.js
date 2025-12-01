import request from '@/utils/request'

/**
 * 获取配置列表
 * @param {Object} params - 查询参数
 * @returns {Promise}
 */
export function getConfigList(params) {
  return request({
    url: '/admin/system/configs',
    method: 'get',
    params
  })
}

/**
 * 获取配置详情
 * @param {number} id - 配置ID
 * @returns {Promise}
 */
export function getConfigById(id) {
  return request({
    url: `/admin/system/configs/${id}`,
    method: 'get'
  })
}

/**
 * 根据配置键获取配置
 * @param {string} configKey - 配置键
 * @returns {Promise}
 */
export function getConfigByKey(configKey) {
  return request({
    url: `/admin/system/configs/key/${configKey}`,
    method: 'get'
  })
}

/**
 * 根据配置键获取配置值
 * @param {string} configKey - 配置键
 * @returns {Promise}
 */
export function getConfigValue(configKey) {
  return request({
    url: `/admin/system/configs/value/${configKey}`,
    method: 'get'
  })
}

/**
 * 根据配置分组获取配置列表
 * @param {string} configGroup - 配置分组
 * @returns {Promise}
 */
export function getConfigsByGroup(configGroup) {
  return request({
    url: `/admin/system/configs/group/${configGroup}`,
    method: 'get'
  })
}

/**
 * 创建配置
 * @param {Object} data - 配置数据
 * @returns {Promise}
 */
export function createConfig(data) {
  return request({
    url: '/admin/system/configs',
    method: 'post',
    data
  })
}

/**
 * 更新配置
 * @param {number} id - 配置ID
 * @param {Object} data - 配置数据
 * @returns {Promise}
 */
export function updateConfig(id, data) {
  return request({
    url: `/admin/system/configs/${id}`,
    method: 'put',
    data
  })
}

/**
 * 根据配置键更新配置值
 * @param {string} configKey - 配置键
 * @param {string} configValue - 配置值
 * @returns {Promise}
 */
export function updateConfigValue(configKey, configValue) {
  return request({
    url: `/admin/system/configs/key/${configKey}`,
    method: 'put',
    data: { configValue }
  })
}

/**
 * 删除配置
 * @param {number} id - 配置ID
 * @returns {Promise}
 */
export function deleteConfig(id) {
  return request({
    url: `/admin/system/configs/${id}`,
    method: 'delete'
  })
}

/**
 * 批量删除配置
 * @param {Array<number>} ids - 配置ID列表
 * @returns {Promise}
 */
export function batchDeleteConfigs(ids) {
  return request({
    url: '/admin/system/configs/batch',
    method: 'delete',
    data: ids
  })
}

/**
 * 批量启用配置
 * @param {Array<number>} ids - 配置ID列表
 * @returns {Promise}
 */
export function batchEnableConfigs(ids) {
  return request({
    url: '/admin/system/configs/batch/enable',
    method: 'put',
    data: ids
  })
}

/**
 * 批量禁用配置
 * @param {Array<number>} ids - 配置ID列表
 * @returns {Promise}
 */
export function batchDisableConfigs(ids) {
  return request({
    url: '/admin/system/configs/batch/disable',
    method: 'put',
    data: ids
  })
}

