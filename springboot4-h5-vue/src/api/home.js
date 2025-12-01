/**
 * 首页相关API
 */

import request from '@/utils/request'

/**
 * 获取首页统计数据
 * @returns {Promise}
 */
export function getHomeStats() {
  return request({
    url: '/api/h5/home/stats',
    method: 'get'
  }).then(res => {
    if (res.code === 200) {
      return res.data
    }
    throw new Error(res.message || '获取统计数据失败')
  })
}

/**
 * 获取首页公告列表
 * @param {Object} params - 查询参数
 * @param {number} params.page - 页码
 * @param {number} params.size - 每页数量
 * @returns {Promise}
 */
export function getHomeNotices(params = {}) {
  return request({
    url: '/api/h5/home/notices',
    method: 'get',
    params
  }).then(res => {
    if (res.code === 200) {
      return res.data
    }
    throw new Error(res.message || '获取公告列表失败')
  })
}

/**
 * 获取弹窗公告列表
 * @returns {Promise}
 */
export function getPopupNotices() {
  return request({
    url: '/api/h5/home/popup-notices',
    method: 'get'
  }).then(res => {
    if (res.code === 200) {
      return res.data
    }
    throw new Error(res.message || '获取弹窗公告失败')
  })
}

/**
 * 获取推荐内容列表
 * @param {Object} params - 查询参数
 * @param {number} params.page - 页码
 * @param {number} params.size - 每页数量
 * @returns {Promise}
 */
export function getRecommendations(params = {}) {
  return request({
    url: '/api/h5/home/recommendations',
    method: 'get',
    params
  }).then(res => {
    if (res.code === 200) {
      return res.data
    }
    throw new Error(res.message || '获取推荐内容失败')
  })
}

/**
 * 标记公告为已读
 * @param {number} noticeId - 公告ID
 * @returns {Promise}
 */
export function markNoticeRead(noticeId) {
  return request({
    url: `/api/h5/home/notices/${noticeId}/read`,
    method: 'post'
  }).then(res => {
    if (res.code === 200) {
      return res.data
    }
    throw new Error(res.message || '标记公告已读失败')
  })
}

