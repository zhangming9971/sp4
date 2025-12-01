/**
 * 数据持久化组合式函数
 * 简化组件中的数据保存和读取
 */

import { ref, watch } from 'vue'
import { localStorage } from '@/utils/storage'

/**
 * 使用Storage的组合式函数
 * @param {string} key - 存储键
 * @param {*} defaultValue - 默认值
 * @param {Object} options - 选项
 * @param {number} options.expire - 过期时间（秒）
 * @param {boolean} options.sync - 是否自动同步到Storage
 * @returns {Object} { value, setValue, remove }
 */
export function useStorage(key, defaultValue = null, options = {}) {
  const { expire, sync = true } = options

  // 从Storage读取初始值
  const storedValue = localStorage.get(key, defaultValue)
  const value = ref(storedValue)

  // 设置值
  const setValue = (newValue) => {
    value.value = newValue
    if (sync) {
      localStorage.set(key, newValue, expire)
    }
  }

  // 删除值
  const remove = () => {
    value.value = defaultValue
    localStorage.remove(key)
  }

  // 自动同步到Storage
  if (sync) {
    watch(
      value,
      (newValue) => {
        localStorage.set(key, newValue, expire)
      },
      { deep: true }
    )
  }

  return {
    value,
    setValue,
    remove
  }
}

