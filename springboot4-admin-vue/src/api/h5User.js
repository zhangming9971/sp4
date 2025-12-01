import request from '@/utils/request'

/**
 * H5用户管理API
 */

/**
 * 获取H5用户列表（分页）
 */
export function getH5UserList(params) {
  return request({
    url: '/admin/h5/users/list',
    method: 'get',
    params
  })
}

/**
 * 根据ID获取H5用户详情
 */
export function getH5UserById(id) {
  return request({
    url: `/admin/h5/users/${id}`,
    method: 'get'
  })
}

/**
 * 创建H5用户
 */
export function createH5User(data) {
  return request({
    url: '/admin/h5/users',
    method: 'post',
    data
  })
}

/**
 * 更新H5用户
 */
export function updateH5User(id, data) {
  return request({
    url: `/admin/h5/users/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除H5用户
 */
export function deleteH5User(id) {
  return request({
    url: `/admin/h5/users/${id}`,
    method: 'delete'
  })
}

/**
 * 批量删除H5用户
 */
export function batchDeleteH5Users(ids) {
  return request({
    url: '/admin/h5/users/batch',
    method: 'delete',
    data: ids
  })
}

/**
 * 修改H5用户状态
 */
export function updateH5UserStatus(id, status) {
  return request({
    url: `/admin/h5/users/${id}/status`,
    method: 'put',
    params: { status }
  })
}

/**
 * 重置H5用户密码
 */
export function resetH5UserPassword(id, newPassword) {
  return request({
    url: `/admin/h5/users/${id}/password`,
    method: 'put',
    params: { newPassword }
  })
}

/**
 * 更新H5用户扩展信息
 */
export function updateH5UserProfile(id, data) {
  return request({
    url: `/admin/h5/users/${id}/profile`,
    method: 'put',
    data
  })
}

