import request from '@/utils/request'

/**
 * 缓存管理API
 */

/**
 * 获取所有缓存名称列表
 */
export function getAllCacheNames() {
  return request({
    url: '/admin/system/cache/names',
    method: 'get'
  })
}

/**
 * 获取缓存统计信息
 * @param {string} cacheName - 缓存名称
 */
export function getCacheStats(cacheName) {
  return request({
    url: `/admin/system/cache/${cacheName}/stats`,
    method: 'get'
  })
}

/**
 * 获取缓存键列表（分页）
 * @param {string} cacheName - 缓存名称
 * @param {Object} params - 查询参数（pageNo, pageSize, keyword）
 */
export function getCacheKeys(cacheName, params) {
  return request({
    url: `/admin/system/cache/${cacheName}/keys`,
    method: 'get',
    params
  })
}

/**
 * 获取缓存值
 * @param {string} cacheName - 缓存名称
 * @param {string} key - 缓存键
 */
export function getCacheValue(cacheName, key) {
  return request({
    url: `/admin/system/cache/${cacheName}/value`,
    method: 'get',
    params: { key }
  })
}

/**
 * 删除缓存键
 * @param {string} cacheName - 缓存名称
 * @param {string} key - 缓存键
 */
export function removeCacheKey(cacheName, key) {
  return request({
    url: `/admin/system/cache/${cacheName}/key`,
    method: 'delete',
    params: { key }
  })
}

/**
 * 批量删除缓存键
 * @param {string} cacheName - 缓存名称
 * @param {Array<string>} keys - 缓存键列表
 */
export function removeCacheKeys(cacheName, keys) {
  return request({
    url: `/admin/system/cache/${cacheName}/keys`,
    method: 'delete',
    data: keys
  })
}

/**
 * 清空指定缓存
 * @param {string} cacheName - 缓存名称
 */
export function clearCache(cacheName) {
  return request({
    url: `/admin/system/cache/${cacheName}/clear`,
    method: 'delete'
  })
}

/**
 * 清空所有缓存
 */
export function clearAllCache() {
  return request({
    url: '/admin/system/cache/clear-all',
    method: 'delete'
  })
}

