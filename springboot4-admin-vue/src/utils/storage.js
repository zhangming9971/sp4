/**
 * 本地存储工具类
 */

const storage = {
  /**
   * 设置存储
   * @param {string} key - 键
   * @param {*} value - 值
   * @param {number} expire - 过期时间（秒），可选
   */
  set(key, value, expire) {
    const data = {
      value,
      expire: expire ? Date.now() + expire * 1000 : null
    }
    localStorage.setItem(key, JSON.stringify(data))
  },

  /**
   * 获取存储
   * @param {string} key - 键
   * @param {*} defaultValue - 默认值
   * @returns {*}
   */
  get(key, defaultValue = null) {
    try {
      const item = localStorage.getItem(key)
      if (!item) return defaultValue

      const data = JSON.parse(item)
      
      // 检查是否过期
      if (data.expire && Date.now() > data.expire) {
        this.remove(key)
        return defaultValue
      }

      return data.value
    } catch (error) {
      console.error('获取存储失败:', error)
      return defaultValue
    }
  },

  /**
   * 移除存储
   * @param {string} key - 键
   */
  remove(key) {
    localStorage.removeItem(key)
  },

  /**
   * 清空所有存储
   */
  clear() {
    localStorage.clear()
  },

  /**
   * 获取所有键
   * @returns {string[]}
   */
  keys() {
    return Object.keys(localStorage)
  }
}

export default storage


