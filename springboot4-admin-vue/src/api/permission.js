import request from '@/utils/request'

/**
 * 获取权限列表
 * @param {Object} params - 查询参数
 * @returns {Promise}
 */
export function getPermissionList(params) {
  return request({
    url: '/admin/system/permissions',
    method: 'get',
    params
  })
}

/**
 * 获取权限树
 * @returns {Promise}
 */
export function getPermissionTree() {
  return request({
    url: '/admin/system/permissions/tree',
    method: 'get'
  })
}

/**
 * 获取权限详情
 * @param {number} id - 权限ID
 * @returns {Promise}
 */
export function getPermissionById(id) {
  return request({
    url: `/admin/system/permissions/${id}`,
    method: 'get'
  })
}

/**
 * 创建权限
 * @param {Object} data - 权限数据
 * @returns {Promise}
 */
export function createPermission(data) {
  return request({
    url: '/admin/system/permissions',
    method: 'post',
    data
  })
}

/**
 * 更新权限
 * @param {number} id - 权限ID
 * @param {Object} data - 权限数据
 * @returns {Promise}
 */
export function updatePermission(id, data) {
  return request({
    url: `/admin/system/permissions/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除权限
 * @param {number} id - 权限ID
 * @returns {Promise}
 */
export function deletePermission(id) {
  return request({
    url: `/admin/system/permissions/${id}`,
    method: 'delete'
  })
}


