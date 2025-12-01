/**
 * 统一的缓存管理工具
 * 支持内存缓存 + 持久化缓存
 */

import { localStorage } from './storage'

// 内存缓存
const memoryCache = new Map()

// 缓存配置
const CACHE_CONFIG = {
  maxSize: 10 * 1024 * 1024, // 10MB
  defaultExpire: 3600, // 默认1小时
  enableCompression: false // 是否启用压缩
}

/**
 * 计算数据大小（字节）
 */
function getDataSize(data) {
  try {
    return new Blob([JSON.stringify(data)]).size
  } catch {
    return 0
  }
}

/**
 * 清理过期缓存
 */
function cleanExpiredCache() {
  const now = Date.now()
  for (const [key, value] of memoryCache.entries()) {
    if (value.expire && now > value.expire) {
      memoryCache.delete(key)
    }
  }
}

/**
 * 缓存管理器
 */
export const cache = {
  /**
   * 设置缓存
   * @param {string} key - 缓存键
   * @param {*} value - 缓存值
   * @param {Object} options - 选项
   * @param {number} options.expire - 过期时间（秒）
   * @param {boolean} options.persist - 是否持久化
   */
  set(key, value, options = {}) {
    const { expire = CACHE_CONFIG.defaultExpire, persist = false } = options
    
    const cacheData = {
      value,
      expire: expire ? Date.now() + expire * 1000 : null,
      timestamp: Date.now()
    }

    // 内存缓存
    memoryCache.set(key, cacheData)

    // 持久化缓存
    if (persist) {
      localStorage.set(key, value, expire)
    }

    // 定期清理过期缓存
    if (memoryCache.size % 100 === 0) {
      cleanExpiredCache()
    }
  },

  /**
   * 获取缓存
   * @param {string} key - 缓存键
   * @param {*} defaultValue - 默认值
   * @param {boolean} fromPersist - 是否从持久化缓存读取
   * @returns {*}
   */
  get(key, defaultValue = null, fromPersist = false) {
    // 先尝试从内存缓存读取
    const memoryData = memoryCache.get(key)
    if (memoryData) {
      if (memoryData.expire && Date.now() > memoryData.expire) {
        memoryCache.delete(key)
      } else {
        return memoryData.value
      }
    }

    // 从持久化缓存读取
    if (fromPersist) {
      return localStorage.get(key, defaultValue)
    }

    return defaultValue
  },

  /**
   * 删除缓存
   * @param {string} key - 缓存键
   */
  remove(key) {
    memoryCache.delete(key)
    localStorage.remove(key)
  },

  /**
   * 清空所有缓存
   */
  clear() {
    memoryCache.clear()
    localStorage.clear()
  },

  /**
   * 获取缓存信息
   * @returns {Object} 缓存统计信息
   */
  getInfo() {
    let totalSize = 0
    let count = 0
    
    for (const [key, value] of memoryCache.entries()) {
      totalSize += getDataSize(value)
      count++
    }

    return {
      count,
      size: totalSize,
      sizeFormatted: `${(totalSize / 1024 / 1024).toFixed(2)}MB`
    }
  }
}

/**
 * 缓存预热
 * @param {Array} items - 预热项 [{key, value, options}]
 */
export function warmupCache(items) {
  items.forEach(item => {
    cache.set(item.key, item.value, item.options || {})
  })
}

export default cache

