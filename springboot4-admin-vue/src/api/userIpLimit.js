import request from '@/utils/request'

/**
 * 获取IP限制列表
 * @param {Object} params - 查询参数 (pageNo, pageSize, userId, username, limitType, status)
 * @returns {Promise}
 */
export function getIpLimitList(params) {
  return request({
    url: '/admin/system/user-ip-limits',
    method: 'get',
    params
  })
}

/**
 * 根据ID获取IP限制详情
 * @param {number} id - 限制ID
 * @returns {Promise}
 */
export function getIpLimitById(id) {
  return request({
    url: `/admin/system/user-ip-limits/${id}`,
    method: 'get'
  })
}

/**
 * 根据用户ID获取IP限制
 * @param {number} userId - 用户ID
 * @returns {Promise}
 */
export function getIpLimitByUserId(userId) {
  return request({
    url: `/admin/system/user-ip-limits/user/${userId}`,
    method: 'get'
  })
}

/**
 * 创建IP限制
 * @param {Object} data - IP限制数据
 * @returns {Promise}
 */
export function createIpLimit(data) {
  return request({
    url: '/admin/system/user-ip-limits',
    method: 'post',
    data
  })
}

/**
 * 更新IP限制
 * @param {number} id - 限制ID
 * @param {Object} data - IP限制数据
 * @returns {Promise}
 */
export function updateIpLimit(id, data) {
  return request({
    url: `/admin/system/user-ip-limits/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除IP限制
 * @param {number} id - 限制ID
 * @returns {Promise}
 */
export function deleteIpLimit(id) {
  return request({
    url: `/admin/system/user-ip-limits/${id}`,
    method: 'delete'
  })
}

/**
 * 批量删除IP限制
 * @param {Array<number>} ids - 限制ID列表
 * @returns {Promise}
 */
export function batchDeleteIpLimits(ids) {
  return request({
    url: '/admin/system/user-ip-limits/batch',
    method: 'delete',
    data: ids
  })
}

/**
 * 测试IP是否允许
 * @param {Object} data - 测试数据 (userId, username, ip)
 * @returns {Promise}
 */
export function testIpAllowed(data) {
  return request({
    url: '/admin/system/user-ip-limits/test',
    method: 'post',
    data
  })
}

