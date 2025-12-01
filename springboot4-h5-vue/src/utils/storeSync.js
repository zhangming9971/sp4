/**
 * Store和Storage自动同步工具
 * 自动同步Store状态到Storage
 */

import { watch } from 'vue'
import { localStorage } from './storage'
import logger from './logger'

/**
 * 创建Store同步器
 * @param {Object} store - Pinia Store实例
 * @param {Object} config - 同步配置
 * @param {Array} config.fields - 需要同步的字段列表
 * @param {Object} config.fieldMap - 字段映射 {storeField: storageKey}
 * @param {number} config.debounce - 防抖延迟（毫秒），0表示立即同步
 * @returns {Function} 取消同步的函数
 */
export function createStoreSync(store, config = {}) {
  const {
    fields = [],
    fieldMap = {},
    debounce = 300
  } = config

  if (fields.length === 0) {
    logger.warn('Store同步：未指定需要同步的字段')
    return () => {}
  }

  let debounceTimer = null

  /**
   * 同步函数
   */
  const sync = () => {
    if (debounce > 0) {
      clearTimeout(debounceTimer)
      debounceTimer = setTimeout(() => {
        doSync()
      }, debounce)
    } else {
      doSync()
    }
  }

  /**
   * 执行同步
   */
  const doSync = () => {
    fields.forEach(field => {
      const storageKey = fieldMap[field] || field
      const value = store[field]
      
      if (value !== null && value !== undefined) {
        localStorage.set(storageKey, value)
      }
    })
  }

  // 监听字段变化
  const unwatchList = fields.map(field => {
    return watch(
      () => store[field],
      () => {
        sync()
      },
      { deep: true }
    )
  })

  // 初始化同步
  sync()

  // 返回取消同步的函数
  return () => {
    unwatchList.forEach(unwatch => unwatch())
    if (debounceTimer) {
      clearTimeout(debounceTimer)
    }
  }
}

/**
 * 从Storage恢复Store状态
 * @param {Object} store - Pinia Store实例
 * @param {Object} config - 恢复配置
 * @param {Array} config.fields - 需要恢复的字段列表
 * @param {Object} config.fieldMap - 字段映射 {storeField: storageKey}
 */
export function restoreStoreFromStorage(store, config = {}) {
  const {
    fields = [],
    fieldMap = {}
  } = config

  fields.forEach(field => {
    const storageKey = fieldMap[field] || field
    const value = localStorage.get(storageKey)
    
    if (value !== null && value !== undefined) {
      store[field] = value
    }
  })
}

