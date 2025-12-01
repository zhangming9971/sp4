/**
 * 系统配置状态管理（Pinia Store）
 * 管理系统配置、功能开关等
 */

import { defineStore } from 'pinia'
import { getSystemConfig } from '@/api/config'
import { cache } from '@/utils/cache'
import { CACHE_CONFIG } from '@/config'
import logger from '@/utils/logger'

export const useSystemStore = defineStore('system', {
  state: () => ({
    systemConfig: null,
    loading: false,
    error: null
  }),

  getters: {
    // 功能开关
    features: (state) => state.systemConfig?.features || {},
    // 系统设置
    settings: (state) => state.systemConfig?.settings || {},
    // 是否有系统配置
    hasSystemConfig: (state) => !!state.systemConfig
  },

  actions: {
    /**
     * 获取系统配置
     * @param {boolean} forceRefresh - 是否强制刷新
     * @returns {Promise}
     */
    async fetchSystemConfig(forceRefresh = false) {
      this.loading = true
      this.error = null

      try {
        // 如果不是强制刷新，先检查缓存
        if (!forceRefresh) {
          const cached = cache.get('systemConfig', null, true)
          if (cached) {
            this.systemConfig = cached
            this.loading = false
            return Promise.resolve(cached)
          }
        }

        const config = await getSystemConfig()
        this.systemConfig = config
        this.loading = false

        // 缓存配置
        if (CACHE_CONFIG.enabled) {
          cache.set('systemConfig', config, {
            expire: CACHE_CONFIG.expire,
            persist: true
          })
        }

        return Promise.resolve(config)
      } catch (error) {
        logger.error('获取系统配置失败:', error)
        this.error = error.message || '获取系统配置失败'
        this.loading = false
        return Promise.reject(error)
      }
    },

    /**
     * 初始化系统配置
     * @returns {Promise}
     */
    async initSystemConfig() {
      // 先尝试从缓存恢复
      const cached = cache.get('systemConfig', null, true)
      if (cached) {
        this.systemConfig = cached
        // 后台刷新配置（不阻塞）
        this.fetchSystemConfig(false).catch(() => {
          // 静默失败，使用缓存
        })
        return Promise.resolve(cached)
      }

      // 没有缓存，从后端获取
      return this.fetchSystemConfig(false)
    },

    /**
     * 刷新系统配置
     * @returns {Promise}
     */
    async refreshSystemConfig() {
      return this.fetchSystemConfig(true)
    }
  }
})

