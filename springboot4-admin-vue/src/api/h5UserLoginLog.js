import request from '@/utils/request'

/**
 * H5用户登录日志管理API
 */

/**
 * 获取H5用户登录日志列表（分页）
 */
export function getH5UserLoginLogList(params) {
  return request({
    url: '/admin/h5/user/login-log/list',
    method: 'get',
    params
  })
}

/**
 * 根据ID获取H5用户登录日志详情
 */
export function getH5UserLoginLogById(id) {
  return request({
    url: `/admin/h5/user/login-log/${id}`,
    method: 'get'
  })
}

/**
 * 删除H5用户登录日志
 */
export function deleteH5UserLoginLog(id) {
  return request({
    url: `/admin/h5/user/login-log/${id}`,
    method: 'delete'
  })
}

/**
 * 批量删除H5用户登录日志
 */
export function batchDeleteH5UserLoginLogs(ids) {
  return request({
    url: '/admin/h5/user/login-log/batch',
    method: 'delete',
    data: ids
  })
}

/**
 * 清理指定天数之前的H5用户登录日志
 */
export function cleanH5UserLoginLogs(days) {
  return request({
    url: '/admin/h5/user/login-log/clean',
    method: 'delete',
    params: { days }
  })
}

