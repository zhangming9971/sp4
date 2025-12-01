import request from '@/utils/request'

/**
 * 获取租户列表
 * @param {Object} params - 查询参数
 * @returns {Promise}
 */
export function getTenantList(params) {
  return request({
    url: '/admin/system/tenants',
    method: 'get',
    params
  })
}

/**
 * 获取租户详情
 * @param {number} id - 租户ID
 * @returns {Promise}
 */
export function getTenantById(id) {
  return request({
    url: `/admin/system/tenants/${id}`,
    method: 'get'
  })
}

/**
 * 创建租户
 * @param {Object} data - 租户数据
 * @returns {Promise}
 */
export function createTenant(data) {
  return request({
    url: '/admin/system/tenants',
    method: 'post',
    data
  })
}

/**
 * 更新租户
 * @param {number} id - 租户ID
 * @param {Object} data - 租户数据
 * @returns {Promise}
 */
export function updateTenant(id, data) {
  return request({
    url: `/admin/system/tenants/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除租户
 * @param {number} id - 租户ID
 * @returns {Promise}
 */
export function deleteTenant(id) {
  return request({
    url: `/admin/system/tenants/${id}`,
    method: 'delete'
  })
}

