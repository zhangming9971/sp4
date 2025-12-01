import request from '@/utils/request'

/**
 * 慢SQL日志管理API
 */

/**
 * 获取慢SQL日志列表（分页）
 */
export function getSlowSqlLogList(params) {
  return request({
    url: '/admin/system/slow-sql-logs',
    method: 'get',
    params
  })
}

/**
 * 根据ID获取慢SQL日志详情
 */
export function getSlowSqlLogById(id) {
  return request({
    url: `/admin/system/slow-sql-logs/${id}`,
    method: 'get'
  })
}

/**
 * 删除慢SQL日志
 */
export function deleteSlowSqlLog(id) {
  return request({
    url: `/admin/system/slow-sql-logs/${id}`,
    method: 'delete'
  })
}

/**
 * 批量删除慢SQL日志
 */
export function batchDeleteSlowSqlLogs(ids) {
  return request({
    url: '/admin/system/slow-sql-logs/batch',
    method: 'delete',
    data: ids
  })
}

/**
 * 清理指定天数之前的慢SQL日志
 */
export function cleanSlowSqlLogs(days) {
  return request({
    url: '/admin/system/slow-sql-logs/clean',
    method: 'delete',
    params: { days }
  })
}

