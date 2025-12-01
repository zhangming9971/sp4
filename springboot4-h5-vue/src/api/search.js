/**
 * 搜索相关API
 * 接口路径：/api/h5/search
 */

import request from '@/utils/request'

/**
 * 搜索
 * @param {Object} params - 搜索参数
 * @param {string} params.keyword - 搜索关键词
 * @param {number} params.page - 页码
 * @param {number} params.size - 每页数量
 * @returns {Promise}
 */
export function search(params) {
  return request({
    url: '/api/h5/search',
    method: 'get',
    params
  })
}

/**
 * 获取搜索建议
 * @param {string} keyword - 搜索关键词
 * @returns {Promise}
 */
export function getSearchSuggestions(keyword) {
  return request({
    url: '/api/h5/search/suggestions',
    method: 'get',
    params: { keyword }
  })
}

/**
 * 获取热门搜索
 * @returns {Promise}
 */
export function getHotSearches() {
  return request({
    url: '/api/h5/search/hot',
    method: 'get'
  })
}

/**
 * 获取搜索历史
 * @returns {Promise}
 */
export function getSearchHistory() {
  return request({
    url: '/api/h5/search/history',
    method: 'get'
  })
}

/**
 * 清除搜索历史
 * @returns {Promise}
 */
export function clearSearchHistory() {
  return request({
    url: '/api/h5/search/history',
    method: 'delete'
  })
}

