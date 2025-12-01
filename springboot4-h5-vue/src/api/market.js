/**
 * 加密货币市场相关API
 */

import request from '@/utils/request'

/**
 * 获取市场列表
 * @param {Object} params - 查询参数
 * @param {number} params.page - 页码
 * @param {number} params.size - 每页数量
 * @param {string} params.sort - 排序方式：market_cap_desc, price_asc, price_desc, volume_desc, change_24h_asc, change_24h_desc
 * @param {string} params.search - 搜索关键词
 * @returns {Promise}
 */
export function getMarketList(params = {}) {
  return request({
    url: '/api/h5/market/list',
    method: 'get',
    params: {
      page: params.page || 1,
      size: params.size || 50,
      sort: params.sort || 'market_cap_desc',
      search: params.search || ''
    }
  }).then(res => {
    if (res.code === 200) {
      return res.data
    }
    throw new Error(res.message || '获取市场列表失败')
  })
}

/**
 * 获取单个币种详情
 * @param {string} symbol - 币种符号（如：BTC, ETH）
 * @returns {Promise}
 */
export function getCoinDetail(symbol) {
  return request({
    url: `/api/h5/market/coin/${symbol}`,
    method: 'get'
  }).then(res => {
    if (res.code === 200) {
      return res.data
    }
    throw new Error(res.message || '获取币种详情失败')
  })
}

/**
 * 获取币种价格历史（K线数据）
 * @param {string} symbol - 币种符号
 * @param {string} interval - 时间间隔：1m, 5m, 15m, 30m, 1h, 4h, 1d, 1w
 * @param {number} limit - 数据条数
 * @returns {Promise}
 */
export function getPriceHistory(symbol, interval = '1d', limit = 100) {
  return request({
    url: `/api/h5/market/coin/${symbol}/history`,
    method: 'get',
    params: {
      interval,
      limit
    }
  }).then(res => {
    if (res.code === 200) {
      return res.data
    }
    throw new Error(res.message || '获取价格历史失败')
  })
}

/**
 * 获取市场概览数据
 * @returns {Promise}
 */
export function getMarketOverview() {
  return request({
    url: '/api/h5/market/overview',
    method: 'get'
  }).then(res => {
    if (res.code === 200) {
      return res.data
    }
    throw new Error(res.message || '获取市场概览失败')
  })
}

/**
 * 获取热门币种列表
 * @param {number} limit - 数量限制
 * @returns {Promise}
 */
export function getTrendingCoins(limit = 10) {
  return request({
    url: '/api/h5/market/trending',
    method: 'get',
    params: { limit }
  }).then(res => {
    if (res.code === 200) {
      return res.data
    }
    throw new Error(res.message || '获取热门币种失败')
  })
}

/**
 * 获取币种实时价格（WebSocket或轮询）
 * @param {Array<string>} symbols - 币种符号数组
 * @returns {Promise}
 */
export function getRealTimePrices(symbols = []) {
  return request({
    url: '/api/h5/market/prices',
    method: 'post',
    data: { symbols }
  }).then(res => {
    if (res.code === 200) {
      return res.data
    }
    throw new Error(res.message || '获取实时价格失败')
  })
}

/**
 * 添加自选币种
 * @param {string} symbol - 币种符号
 * @returns {Promise}
 */
export function addFavoriteCoin(symbol) {
  return request({
    url: '/api/h5/market/favorite',
    method: 'post',
    data: { symbol }
  }).then(res => {
    if (res.code === 200) {
      return res.data
    }
    throw new Error(res.message || '添加自选失败')
  })
}

/**
 * 移除自选币种
 * @param {string} symbol - 币种符号
 * @returns {Promise}
 */
export function removeFavoriteCoin(symbol) {
  return request({
    url: `/api/h5/market/favorite/${symbol}`,
    method: 'delete'
  }).then(res => {
    if (res.code === 200) {
      return res.data
    }
    throw new Error(res.message || '移除自选失败')
  })
}

/**
 * 获取自选币种列表
 * @returns {Promise}
 */
export function getFavoriteCoins() {
  return request({
    url: '/api/h5/market/favorites',
    method: 'get'
  }).then(res => {
    if (res.code === 200) {
      return res.data
    }
    throw new Error(res.message || '获取自选列表失败')
  })
}

