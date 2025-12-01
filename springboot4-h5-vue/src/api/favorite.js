/**
 * 收藏相关API
 * 接口路径：/api/h5/favorite
 */

import request from '@/utils/request'

/**
 * 获取收藏列表
 * @param {Object} params - 查询参数
 * @param {string} params.type - 收藏类型
 * @param {number} params.page - 页码
 * @param {number} params.size - 每页数量
 * @returns {Promise}
 */
export function getFavoriteList(params) {
  return request({
    url: '/api/h5/favorite',
    method: 'get',
    params
  })
}

/**
 * 添加收藏
 * @param {Object} data - 收藏数据
 * @param {string} data.type - 收藏类型
 * @param {number} data.targetId - 目标ID
 * @returns {Promise}
 */
export function addFavorite(data) {
  return request({
    url: '/api/h5/favorite',
    method: 'post',
    data
  })
}

/**
 * 取消收藏
 * @param {number} id - 收藏ID
 * @returns {Promise}
 */
export function removeFavorite(id) {
  return request({
    url: `/api/h5/favorite/${id}`,
    method: 'delete'
  })
}

/**
 * 批量取消收藏
 * @param {Array} ids - 收藏ID数组
 * @returns {Promise}
 */
export function batchRemoveFavorite(ids) {
  return request({
    url: '/api/h5/favorite/batch',
    method: 'delete',
    data: { ids }
  })
}

/**
 * 检查是否已收藏
 * @param {string} type - 收藏类型
 * @param {number} targetId - 目标ID
 * @returns {Promise}
 */
export function checkFavorite(type, targetId) {
  return request({
    url: '/api/h5/favorite/check',
    method: 'get',
    params: { type, targetId }
  })
}

