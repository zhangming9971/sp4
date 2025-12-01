/**
 * 配置状态管理（Pinia Store）
 * 管理H5配置信息，从后端获取配置并缓存
 */

import { defineStore } from 'pinia'
import { getFullConfig, getLoginConfig, getRegisterConfig, getVerificationConfig, getToastConfig, getDialogConfig, clearConfigCache } from '@/api/config'
import { localStorage } from '@/utils/storage'
import { cache } from '@/utils/cache'
import { STORAGE_CONFIG, CACHE_CONFIG } from '@/config'
import logger from '@/utils/logger'

export const useConfigStore = defineStore('config', {
  state: () => ({
    config: null,
    loginConfig: null,
    registerConfig: null,
    verificationConfig: null,
    toastConfig: null,
    dialogConfig: null,
    loading: false,
    error: null
  }),

  getters: {
    // 基础配置
    baseConfig: (state) => state.config?.baseConfig || null,
    // Logo配置
    logoConfig: (state) => state.config?.logoConfig || null,
    // Banner配置
    bannerConfig: (state) => state.config?.bannerConfig || null,
    // 首页金刚区配置
    homeGridConfig: (state) => state.config?.homeGridConfig || null,
    // 个人中心金刚区配置
    profileGridConfig: (state) => state.config?.profileGridConfig || null,
    // Tab配置
    tabConfig: (state) => state.config?.tabConfig || null,
    // 个人中心配置
    profileConfig: (state) => state.config?.profileConfig || null,
    // 系统设置菜单配置
    systemMenuConfig: (state) => state.config?.systemMenuConfig || null,
    // 主题配置
    themeConfig: (state) => state.config?.themeConfig || null,
    // 是否有配置
    hasConfig: (state) => !!state.config,
    // 登录配置
    loginConfigData: (state) => state.loginConfig,
    // 注册配置
    registerConfigData: (state) => state.registerConfig,
    // 验证方式配置
    verificationConfigData: (state) => state.verificationConfig,
    // Toast配置
    toastConfig: (state) => state.toastConfig || state.config?.toastConfig || null,
    // Dialog配置
    dialogConfig: (state) => state.dialogConfig || state.config?.dialogConfig || null,
    // Search配置
    searchConfig: (state) => state.config?.searchConfig || null,
    // Button配置
    buttonConfig: (state) => state.config?.buttonConfig || null,
    // Cell配置
    cellConfig: (state) => state.config?.cellConfig || null,
    // CellGroup配置
    cellGroupConfig: (state) => state.config?.cellGroupConfig || null,
    // Badge配置
    badgeConfig: (state) => state.config?.badgeConfig || null,
    // Tag配置
    tagConfig: (state) => state.config?.tagConfig || null,
    // NoticeBar配置
    noticeBarConfig: (state) => state.config?.noticeBarConfig || null,
    // PullRefresh配置
    pullRefreshConfig: (state) => state.config?.pullRefreshConfig || null
  },

  actions: {
    /**
     * 获取完整配置
     * @param {boolean} forceRefresh - 是否强制刷新（忽略缓存）
     * @returns {Promise}
     */
    async fetchConfig(forceRefresh = false) {
      this.loading = true
      this.error = null

      try {
        const config = await getFullConfig(forceRefresh)
        this.config = config
        this.loading = false
        return Promise.resolve(config)
      } catch (error) {
        logger.error('获取配置失败:', error)
        this.error = error.message || '获取配置失败'
        this.loading = false
        
        // 如果获取失败，尝试从缓存读取
        if (!forceRefresh) {
          const cached = localStorage.get(STORAGE_CONFIG.configKey)
          if (cached) {
            this.config = cached
            return Promise.resolve(cached)
          }
        }
        
        return Promise.reject(error)
      }
    },

    /**
     * 初始化配置（从缓存恢复或从后端获取）
     * @returns {Promise}
     */
    async initConfig() {
      // 先尝试从缓存恢复
      const cached = localStorage.get(STORAGE_CONFIG.configKey)
      if (cached) {
        this.config = cached
        // 后台刷新配置（不阻塞）
        this.fetchConfig(false).catch(() => {
          // 静默失败，使用缓存
        })
        return Promise.resolve(cached)
      }
      
      // 没有缓存，从后端获取
      return this.fetchConfig(false)
    },

    /**
     * 刷新配置（强制从后端获取）
     * @returns {Promise}
     */
    async refreshConfig() {
      return this.fetchConfig(true)
    },

    /**
     * 清除配置缓存
     */
    clearCache() {
      clearConfigCache()
      this.config = null
    },

    /**
     * 设置配置（用于外部设置）
     * @param {Object} config - 配置对象
     */
    setConfig(config) {
      this.config = config
    },

    /**
     * 获取登录配置
     * @param {boolean} forceRefresh - 是否强制刷新
     * @returns {Promise}
     */
    async fetchLoginConfig(forceRefresh = false) {
      try {
        if (!forceRefresh) {
          const cached = cache.get('loginConfig', null, true)
          if (cached) {
            this.loginConfig = cached
            return Promise.resolve(cached)
          }
        }

        const config = await getLoginConfig()
        this.loginConfig = config

        if (CACHE_CONFIG.enabled) {
          cache.set('loginConfig', config, {
            expire: CACHE_CONFIG.expire,
            persist: true
          })
        }

        return Promise.resolve(config)
      } catch (error) {
        logger.error('获取登录配置失败:', error)
        return Promise.reject(error)
      }
    },

    /**
     * 获取注册配置
     * @param {boolean} forceRefresh - 是否强制刷新
     * @returns {Promise}
     */
    async fetchRegisterConfig(forceRefresh = false) {
      try {
        if (!forceRefresh) {
          const cached = cache.get('registerConfig', null, true)
          if (cached) {
            this.registerConfig = cached
            return Promise.resolve(cached)
          }
        }

        const config = await getRegisterConfig()
        this.registerConfig = config

        if (CACHE_CONFIG.enabled) {
          cache.set('registerConfig', config, {
            expire: CACHE_CONFIG.expire,
            persist: true
          })
        }

        return Promise.resolve(config)
      } catch (error) {
        logger.error('获取注册配置失败:', error)
        return Promise.reject(error)
      }
    },

    /**
     * 获取验证方式配置
     * @param {boolean} forceRefresh - 是否强制刷新
     * @returns {Promise}
     */
    async fetchVerificationConfig(forceRefresh = false) {
      try {
        if (!forceRefresh) {
          const cached = cache.get('verificationConfig', null, true)
          if (cached) {
            this.verificationConfig = cached
            return Promise.resolve(cached)
          }
        }

        const config = await getVerificationConfig()
        this.verificationConfig = config

        if (CACHE_CONFIG.enabled) {
          cache.set('verificationConfig', config, {
            expire: CACHE_CONFIG.expire,
            persist: true
          })
        }

        return Promise.resolve(config)
      } catch (error) {
        logger.error('获取验证方式配置失败:', error)
        return Promise.reject(error)
      }
    },

    /**
     * 获取Toast配置
     * @param {boolean} forceRefresh - 是否强制刷新
     * @returns {Promise}
     */
    async fetchToastConfig(forceRefresh = false) {
      try {
        if (!forceRefresh) {
          const cached = cache.get('toastConfig', null, true)
          if (cached) {
            this.toastConfig = cached
            return Promise.resolve(cached)
          }
        }

        const config = await getToastConfig()
        this.toastConfig = config

        if (CACHE_CONFIG.enabled) {
          cache.set('toastConfig', config, {
            expire: CACHE_CONFIG.expire,
            persist: true
          })
        }

        return Promise.resolve(config)
      } catch (error) {
        logger.error('获取Toast配置失败:', error)
        // 如果获取失败，返回null，使用默认配置
        return Promise.resolve(null)
      }
    },

    /**
     * 获取Dialog配置
     * @param {boolean} forceRefresh - 是否强制刷新
     * @returns {Promise}
     */
    async fetchDialogConfig(forceRefresh = false) {
      try {
        if (!forceRefresh) {
          const cached = cache.get('dialogConfig', null, true)
          if (cached) {
            this.dialogConfig = cached
            return Promise.resolve(cached)
          }
        }

        const config = await getDialogConfig()
        this.dialogConfig = config

        if (CACHE_CONFIG.enabled) {
          cache.set('dialogConfig', config, {
            expire: CACHE_CONFIG.expire,
            persist: true
          })
        }

        return Promise.resolve(config)
      } catch (error) {
        logger.error('获取Dialog配置失败:', error)
        // 如果获取失败，返回null，使用默认配置
        return Promise.resolve(null)
      }
    }
  }
})

