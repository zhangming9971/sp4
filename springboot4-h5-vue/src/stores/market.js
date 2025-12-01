/**
 * 市场状态管理（Pinia Store）
 * 管理加密货币市场数据、自选币种、实时价格等
 */

import { defineStore } from 'pinia'
import {
  getMarketList,
  getCoinDetail,
  getPriceHistory,
  getMarketOverview,
  getTrendingCoins,
  getRealTimePrices,
  addFavoriteCoin,
  removeFavoriteCoin,
  getFavoriteCoins
} from '@/api/market'
import wsManager from '@/utils/websocket'
import { cache } from '@/utils/cache'
import { CACHE_CONFIG } from '@/config'
import logger from '@/utils/logger'

export const useMarketStore = defineStore('market', {
  state: () => ({
    // 市场列表
    marketList: [],
    // 市场概览数据
    marketOverview: null,
    // 热门币种
    trendingCoins: [],
    // 自选币种列表
    favoriteCoins: [],
    // 实时价格数据 { symbol: { price, change, ... } }
    realTimePrices: {},
    // 币种详情缓存 { symbol: coinDetail }
    coinDetails: {},
    // 加载状态
    loading: false,
    // 错误信息
    error: null,
    // WebSocket连接状态
    wsConnected: false,
    // 当前排序方式
    currentSort: 'market_cap_desc',
    // 当前搜索关键词
    currentSearch: '',
    // 分页信息
    pagination: {
      page: 1,
      size: 50,
      total: 0
    }
  }),

  getters: {
    // 是否有市场数据
    hasMarketData: (state) => state.marketList.length > 0,
    // 是否有自选币种
    hasFavorites: (state) => state.favoriteCoins.length > 0,
    // 获取币种实时价格
    getCoinPrice: (state) => (symbol) => {
      return state.realTimePrices[symbol] || null
    },
    // 是否已收藏
    isFavorite: (state) => (symbol) => {
      return state.favoriteCoins.some(coin => coin.symbol === symbol)
    }
  },

  actions: {
    /**
     * 获取市场列表
     * @param {Object} params - 查询参数
     * @param {boolean} forceRefresh - 是否强制刷新
     */
    async fetchMarketList(params = {}, forceRefresh = false) {
      this.loading = true
      this.error = null

      try {
        const queryParams = {
          page: params.page || this.pagination.page,
          size: params.size || this.pagination.size,
          sort: params.sort || this.currentSort,
          search: params.search || this.currentSearch
        }

        // 检查缓存
        if (!forceRefresh) {
          const cacheKey = `market_list_${JSON.stringify(queryParams)}`
          const cached = cache.get(cacheKey, null, true)
          if (cached) {
            this.marketList = cached.list || []
            this.pagination = cached.pagination || this.pagination
            this.loading = false
            return Promise.resolve(cached)
          }
        }

        const res = await getMarketList(queryParams)
        
        if (res) {
          const list = Array.isArray(res) ? res : (res.list || [])
          const pagination = res.pagination || {
            page: queryParams.page,
            size: queryParams.size,
            total: res.total || list.length
          }

          // 如果是加载更多（页码大于1），追加数据；否则替换数据
          if (queryParams.page > 1 && this.marketList.length > 0) {
            this.marketList = [...this.marketList, ...list]
          } else {
            this.marketList = list
          }
          
          this.pagination = pagination
          this.currentSort = queryParams.sort
          this.currentSearch = queryParams.search

          // 缓存数据
          if (CACHE_CONFIG.enabled) {
            const cacheKey = `market_list_${JSON.stringify(queryParams)}`
            cache.set(cacheKey, { list, pagination }, {
              expire: 60, // 1分钟缓存
              persist: false
            })
          }

          // 订阅实时价格更新
          if (list.length > 0) {
            const symbols = list.map(coin => coin.symbol).filter(Boolean)
            this.subscribePrices(symbols)
          }
        }

        this.loading = false
        return Promise.resolve(res)
      } catch (error) {
        logger.error('获取市场列表失败:', error)
        this.error = error.message || '获取市场列表失败'
        this.loading = false
        return Promise.reject(error)
      }
    },

    /**
     * 获取市场概览
     */
    async fetchMarketOverview(forceRefresh = false) {
      try {
        if (!forceRefresh) {
          const cached = cache.get('market_overview', null, true)
          if (cached) {
            this.marketOverview = cached
            return Promise.resolve(cached)
          }
        }

        const res = await getMarketOverview()
        if (res) {
          this.marketOverview = res
          if (CACHE_CONFIG.enabled) {
            cache.set('market_overview', res, {
              expire: 60,
              persist: false
            })
          }
        }
        return Promise.resolve(res)
      } catch (error) {
        logger.error('获取市场概览失败:', error)
        return Promise.reject(error)
      }
    },

    /**
     * 获取热门币种
     */
    async fetchTrendingCoins(limit = 10, forceRefresh = false) {
      try {
        if (!forceRefresh) {
          const cached = cache.get('trending_coins', null, true)
          if (cached) {
            this.trendingCoins = cached
            return Promise.resolve(cached)
          }
        }

        const res = await getTrendingCoins(limit)
        if (res) {
          const list = Array.isArray(res) ? res : (res.list || [])
          this.trendingCoins = list
          if (CACHE_CONFIG.enabled) {
            cache.set('trending_coins', list, {
              expire: 300, // 5分钟缓存
              persist: false
            })
          }
        }
        return Promise.resolve(res)
      } catch (error) {
        logger.error('获取热门币种失败:', error)
        return Promise.reject(error)
      }
    },

    /**
     * 获取币种详情
     */
    async fetchCoinDetail(symbol, forceRefresh = false) {
      try {
        if (!forceRefresh && this.coinDetails[symbol]) {
          return Promise.resolve(this.coinDetails[symbol])
        }

        const res = await getCoinDetail(symbol)
        if (res) {
          this.coinDetails[symbol] = res
        }
        return Promise.resolve(res)
      } catch (error) {
        logger.error('获取币种详情失败:', error)
        return Promise.reject(error)
      }
    },

    /**
     * 获取价格历史（K线数据）
     */
    async fetchPriceHistory(symbol, interval = '1d', limit = 100) {
      try {
        const res = await getPriceHistory(symbol, interval, limit)
        return Promise.resolve(res)
      } catch (error) {
        logger.error('获取价格历史失败:', error)
        return Promise.reject(error)
      }
    },

    /**
     * 获取自选币种列表
     */
    async fetchFavoriteCoins(forceRefresh = false) {
      try {
        if (!forceRefresh && this.favoriteCoins.length > 0) {
          return Promise.resolve(this.favoriteCoins)
        }

        const res = await getFavoriteCoins()
        if (res) {
          const list = Array.isArray(res) ? res : (res.list || [])
          this.favoriteCoins = list

          // 订阅自选币种价格更新
          if (list.length > 0) {
            const symbols = list.map(coin => coin.symbol).filter(Boolean)
            this.subscribePrices(symbols)
          }
        }
        return Promise.resolve(res)
      } catch (error) {
        logger.error('获取自选币种失败:', error)
        return Promise.reject(error)
      }
    },

    /**
     * 添加自选币种
     */
    async addFavorite(symbol) {
      try {
        await addFavoriteCoin(symbol)
        await this.fetchFavoriteCoins(true)
        return Promise.resolve()
      } catch (error) {
        logger.error('添加自选失败:', error)
        return Promise.reject(error)
      }
    },

    /**
     * 移除自选币种
     */
    async removeFavorite(symbol) {
      try {
        await removeFavoriteCoin(symbol)
        this.favoriteCoins = this.favoriteCoins.filter(coin => coin.symbol !== symbol)
        this.unsubscribePrices([symbol])
        return Promise.resolve()
      } catch (error) {
        logger.error('移除自选失败:', error)
        return Promise.reject(error)
      }
    },

    /**
     * 连接WebSocket
     */
    connectWebSocket(url) {
      if (wsManager.isConnected()) {
        logger.info('WebSocket已连接')
        return
      }

      wsManager.connect(url, {
        maxReconnectCount: 5,
        reconnectDelay: 3000,
        heartbeatInterval: 30000
      })

      // 监听连接状态
      wsManager.on('open', () => {
        this.wsConnected = true
        logger.info('WebSocket连接成功')
      })

      wsManager.on('close', () => {
        this.wsConnected = false
        logger.warn('WebSocket连接关闭')
      })

      wsManager.on('error', (error) => {
        logger.error('WebSocket错误:', error)
      })

      // 订阅价格更新
      wsManager.subscribe('price_update', (data) => {
        this.updateRealTimePrices(data)
      })
    },

    /**
     * 断开WebSocket
     */
    disconnectWebSocket() {
      wsManager.close()
      this.wsConnected = false
    },

    /**
     * 订阅币种价格
     */
    subscribePrices(symbols) {
      if (wsManager.isConnected()) {
        wsManager.subscribePrices(symbols)
      }
    },

    /**
     * 取消订阅币种价格
     */
    unsubscribePrices(symbols) {
      if (wsManager.isConnected()) {
        wsManager.unsubscribePrices(symbols)
      }
    },

    /**
     * 更新实时价格
     */
    updateRealTimePrices(data) {
      if (Array.isArray(data)) {
        data.forEach(item => {
          if (item.symbol) {
            this.realTimePrices[item.symbol] = {
              ...this.realTimePrices[item.symbol],
              ...item
            }
          }
        })
      } else if (data.symbol) {
        this.realTimePrices[data.symbol] = {
          ...this.realTimePrices[data.symbol],
          ...data
        }
      }

      // 更新市场列表中的价格
      this.marketList.forEach(coin => {
        if (this.realTimePrices[coin.symbol]) {
          Object.assign(coin, this.realTimePrices[coin.symbol])
        }
      })
    },

    /**
     * 清除缓存
     */
    clearCache() {
      this.marketList = []
      this.marketOverview = null
      this.trendingCoins = []
      this.coinDetails = {}
      this.realTimePrices = {}
    }
  }
})

