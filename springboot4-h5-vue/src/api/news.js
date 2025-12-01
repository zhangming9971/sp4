/**
 * 新闻相关API
 */

import request from '@/utils/request'

/**
 * 获取新闻列表（分页）
 * @param {Object} params - 查询参数
 * @param {number} params.page - 页码（从1开始）
 * @param {number} params.size - 每页数量
 * @param {number} [params.categoryId] - 分类ID（可选）
 * @param {string} [params.keyword] - 关键词（可选）
 * @param {number} [params.isTop] - 是否置顶（可选，0-否，1-是）
 * @param {number} [params.isRecommend] - 是否推荐（可选，0-否，1-是）
 * @param {number} [params.isHot] - 是否热门（可选，0-否，1-是）
 * @returns {Promise}
 */
export function getNewsList(params = {}) {
  return request({
    url: '/api/h5/news/list',
    method: 'get',
    params: {
      page: params.page || 1,
      size: params.size || 10,
      categoryId: params.categoryId,
      keyword: params.keyword,
      isTop: params.isTop,
      isRecommend: params.isRecommend,
      isHot: params.isHot
    }
  })
}

/**
 * 获取新闻详情
 * @param {number} id - 新闻ID
 * @returns {Promise}
 */
export function getNewsDetail(id) {
  return request({
    url: `/api/h5/news/${id}`,
    method: 'get'
  })
}

/**
 * 获取热门新闻列表
 * @param {number} limit - 数量限制（默认10条）
 * @returns {Promise}
 */
export function getHotNewsList(limit = 10) {
  return request({
    url: '/api/h5/news/hot',
    method: 'get',
    params: { limit }
  })
}

/**
 * 获取推荐新闻列表
 * @param {number} limit - 数量限制（默认10条）
 * @returns {Promise}
 */
export function getRecommendNewsList(limit = 10) {
  return request({
    url: '/api/h5/news/recommend',
    method: 'get',
    params: { limit }
  })
}

/**
 * 获取置顶新闻列表
 * @param {number} limit - 数量限制（默认5条）
 * @returns {Promise}
 */
export function getTopNewsList(limit = 5) {
  return request({
    url: '/api/h5/news/top',
    method: 'get',
    params: { limit }
  })
}

/**
 * 获取相关新闻列表
 * @param {number} id - 当前新闻ID
 * @param {number} limit - 数量限制（默认5条）
 * @returns {Promise}
 */
export function getRelatedNewsList(id, limit = 5) {
  return request({
    url: `/api/h5/news/${id}/related`,
    method: 'get',
    params: { limit }
  })
}

/**
 * 点赞新闻
 * @param {number} id - 新闻ID
 * @returns {Promise}
 */
export function likeNews(id) {
  return request({
    url: `/api/h5/news/${id}/like`,
    method: 'post'
  })
}

/**
 * 搜索新闻
 * @param {Object} params - 搜索参数
 * @param {string} params.keyword - 关键词
 * @param {number} [params.page] - 页码（从1开始）
 * @param {number} [params.size] - 每页数量
 * @returns {Promise}
 */
export function searchNews(params) {
  return request({
    url: '/api/h5/news/search',
    method: 'get',
    params: {
      keyword: params.keyword,
      page: params.page || 1,
      size: params.size || 10
    }
  })
}

