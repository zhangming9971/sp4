import request from '@/utils/request'

/**
 * H5用户详情管理API
 */

/**
 * 获取H5用户详情列表（分页）
 */
export function getH5UserProfileList(params) {
  return request({
    url: '/admin/h5/user-profiles',
    method: 'get',
    params
  })
}

/**
 * 根据ID获取H5用户详情
 */
export function getH5UserProfileById(id) {
  return request({
    url: `/admin/h5/user-profiles/${id}`,
    method: 'get'
  })
}

/**
 * 根据用户ID获取H5用户详情
 */
export function getH5UserProfileByUserId(userId) {
  return request({
    url: `/admin/h5/user-profiles/user/${userId}`,
    method: 'get'
  })
}

/**
 * 创建H5用户详情
 */
export function createH5UserProfile(data) {
  return request({
    url: '/admin/h5/user-profiles',
    method: 'post',
    data
  })
}

/**
 * 更新H5用户详情
 */
export function updateH5UserProfile(id, data) {
  return request({
    url: `/admin/h5/user-profiles/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除H5用户详情
 */
export function deleteH5UserProfile(id) {
  return request({
    url: `/admin/h5/user-profiles/${id}`,
    method: 'delete'
  })
}

