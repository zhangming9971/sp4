/**
 * 本地存储工具类
 * 支持localStorage和sessionStorage，支持过期时间
 */

import { STORAGE_CONFIG } from '@/config'
import logger from '@/utils/logger'

/**
 * 获取存储键名（添加前缀）
 */
function getKey(key) {
  return `${STORAGE_CONFIG.prefix}${key}`
}

/**
 * localStorage封装
 */
export const localStorage = {
  /**
   * 设置存储
   * @param {string} key - 键
   * @param {*} value - 值
   * @param {number} expire - 过期时间（秒），可选
   */
  set(key, value, expire) {
    try {
      const data = {
        value,
        expire: expire ? Date.now() + expire * 1000 : null
      }
      window.localStorage.setItem(getKey(key), JSON.stringify(data))
    } catch (error) {
      logger.error('设置localStorage失败:', error)
    }
  },

  /**
   * 获取存储
   * @param {string} key - 键
   * @param {*} defaultValue - 默认值
   * @returns {*}
   */
  get(key, defaultValue = null) {
    try {
      const item = window.localStorage.getItem(getKey(key))
      if (!item) return defaultValue

      const data = JSON.parse(item)
      
      // 检查是否过期
      if (data.expire && Date.now() > data.expire) {
        this.remove(key)
        return defaultValue
      }

      return data.value
    } catch (error) {
      logger.error('获取localStorage失败:', error)
      return defaultValue
    }
  },

  /**
   * 移除存储
   * @param {string} key - 键
   */
  remove(key) {
    try {
      window.localStorage.removeItem(getKey(key))
    } catch (error) {
      logger.error('移除localStorage失败:', error)
    }
  },

  /**
   * 清空所有存储（仅清空带前缀的）
   */
  clear() {
    try {
      const keys = Object.keys(window.localStorage)
      keys.forEach(key => {
        if (key.startsWith(STORAGE_CONFIG.prefix)) {
          window.localStorage.removeItem(key)
        }
      })
    } catch (error) {
      logger.error('清空localStorage失败:', error)
    }
  },

  /**
   * 获取所有键（仅返回带前缀的）
   * @returns {string[]}
   */
  keys() {
    try {
      const keys = Object.keys(window.localStorage)
      return keys
        .filter(key => key.startsWith(STORAGE_CONFIG.prefix))
        .map(key => key.replace(STORAGE_CONFIG.prefix, ''))
    } catch (error) {
      logger.error('获取localStorage键失败:', error)
      return []
    }
  }
}

/**
 * sessionStorage封装
 */
export const sessionStorage = {
  /**
   * 设置存储
   * @param {string} key - 键
   * @param {*} value - 值
   * @param {number} expire - 过期时间（秒），可选
   */
  set(key, value, expire) {
    try {
      const data = {
        value,
        expire: expire ? Date.now() + expire * 1000 : null
      }
      window.sessionStorage.setItem(getKey(key), JSON.stringify(data))
    } catch (error) {
      logger.error('设置sessionStorage失败:', error)
    }
  },

  /**
   * 获取存储
   * @param {string} key - 键
   * @param {*} defaultValue - 默认值
   * @returns {*}
   */
  get(key, defaultValue = null) {
    try {
      const item = window.sessionStorage.getItem(getKey(key))
      if (!item) return defaultValue

      const data = JSON.parse(item)
      
      // 检查是否过期
      if (data.expire && Date.now() > data.expire) {
        this.remove(key)
        return defaultValue
      }

      return data.value
    } catch (error) {
      logger.error('获取sessionStorage失败:', error)
      return defaultValue
    }
  },

  /**
   * 移除存储
   * @param {string} key - 键
   */
  remove(key) {
    try {
      window.sessionStorage.removeItem(getKey(key))
    } catch (error) {
      logger.error('移除sessionStorage失败:', error)
    }
  },

  /**
   * 清空所有存储（仅清空带前缀的）
   */
  clear() {
    try {
      const keys = Object.keys(window.sessionStorage)
      keys.forEach(key => {
        if (key.startsWith(STORAGE_CONFIG.prefix)) {
          window.sessionStorage.removeItem(key)
        }
      })
    } catch (error) {
      logger.error('清空sessionStorage失败:', error)
    }
  },

  /**
   * 获取所有键（仅返回带前缀的）
   * @returns {string[]}
   */
  keys() {
    try {
      const keys = Object.keys(window.sessionStorage)
      return keys
        .filter(key => key.startsWith(STORAGE_CONFIG.prefix))
        .map(key => key.replace(STORAGE_CONFIG.prefix, ''))
    } catch (error) {
      logger.error('获取sessionStorage键失败:', error)
      return []
    }
  }
}

/**
 * 便捷方法：Token相关
 */
export const tokenStorage = {
  setToken(token, expire = null, key = 'token') {
    const storageKey = key === 'token' ? STORAGE_CONFIG.tokenKey : STORAGE_CONFIG.refreshTokenKey
    localStorage.set(storageKey, token, expire)
  },
  getToken(key = 'token') {
    const storageKey = key === 'token' ? STORAGE_CONFIG.tokenKey : STORAGE_CONFIG.refreshTokenKey
    return localStorage.get(storageKey, '')
  },
  removeToken(key = 'token') {
    const storageKey = key === 'token' ? STORAGE_CONFIG.tokenKey : STORAGE_CONFIG.refreshTokenKey
    localStorage.remove(storageKey)
  }
}

/**
 * 便捷方法：用户信息相关
 */
export const userStorage = {
  setUser(userInfo, expire = null) {
    localStorage.set(STORAGE_CONFIG.userInfoKey, userInfo, expire)
  },
  getUser() {
    return localStorage.get(STORAGE_CONFIG.userInfoKey, null)
  },
  removeUser() {
    localStorage.remove(STORAGE_CONFIG.userInfoKey)
  }
}

/**
 * 便捷方法：配置相关
 */
export const configStorage = {
  setConfig(config, expire = null) {
    localStorage.set(STORAGE_CONFIG.configKey, config, expire)
  },
  getConfig() {
    return localStorage.get(STORAGE_CONFIG.configKey, null)
  },
  removeConfig() {
    localStorage.remove(STORAGE_CONFIG.configKey)
  }
}

// 默认导出localStorage（向后兼容）
export default localStorage

