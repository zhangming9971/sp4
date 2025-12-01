/**
 * 数组工具函数
 */

/**
 * 数组去重
 * @param {Array} arr - 数组
 * @param {string} key - 去重的键（对象数组时使用）
 * @returns {Array}
 */
export function uniqueArray(arr, key) {
  if (!Array.isArray(arr)) return []
  
  if (key) {
    const seen = new Set()
    return arr.filter(item => {
      const value = item[key]
      if (seen.has(value)) {
        return false
      }
      seen.add(value)
      return true
    })
  }
  
  return [...new Set(arr)]
}

/**
 * 数组分组
 * @param {Array} arr - 数组
 * @param {string|Function} key - 分组的键或函数
 * @returns {Object}
 */
export function groupBy(arr, key) {
  if (!Array.isArray(arr)) return {}
  
  return arr.reduce((result, item) => {
    const groupKey = typeof key === 'function' ? key(item) : item[key]
    if (!result[groupKey]) {
      result[groupKey] = []
    }
    result[groupKey].push(item)
    return result
  }, {})
}

/**
 * 数组扁平化
 * @param {Array} arr - 数组
 * @param {number} depth - 深度
 * @returns {Array}
 */
export function flattenArray(arr, depth = Infinity) {
  if (!Array.isArray(arr)) return []
  return arr.flat(depth)
}

/**
 * 数组分块
 * @param {Array} arr - 数组
 * @param {number} size - 每块大小
 * @returns {Array}
 */
export function chunkArray(arr, size) {
  if (!Array.isArray(arr) || size <= 0) return []
  
  const chunks = []
  for (let i = 0; i < arr.length; i += size) {
    chunks.push(arr.slice(i, i + size))
  }
  return chunks
}

/**
 * 数组交集
 * @param {Array} arr1 - 数组1
 * @param {Array} arr2 - 数组2
 * @returns {Array}
 */
export function intersectArray(arr1, arr2) {
  if (!Array.isArray(arr1) || !Array.isArray(arr2)) return []
  return arr1.filter(item => arr2.includes(item))
}

/**
 * 数组差集
 * @param {Array} arr1 - 数组1
 * @param {Array} arr2 - 数组2
 * @returns {Array}
 */
export function differenceArray(arr1, arr2) {
  if (!Array.isArray(arr1) || !Array.isArray(arr2)) return []
  return arr1.filter(item => !arr2.includes(item))
}

/**
 * 数组并集
 * @param {Array} arr1 - 数组1
 * @param {Array} arr2 - 数组2
 * @returns {Array}
 */
export function unionArray(arr1, arr2) {
  if (!Array.isArray(arr1) || !Array.isArray(arr2)) return []
  return uniqueArray([...arr1, ...arr2])
}

/**
 * 数组随机排序
 * @param {Array} arr - 数组
 * @returns {Array}
 */
export function shuffleArray(arr) {
  if (!Array.isArray(arr)) return []
  
  const result = [...arr]
  for (let i = result.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1));
    [result[i], result[j]] = [result[j], result[i]]
  }
  return result
}

/**
 * 数组求和
 * @param {Array} arr - 数组
 * @param {string|Function} key - 求和的键或函数
 * @returns {number}
 */
export function sumArray(arr, key) {
  if (!Array.isArray(arr)) return 0
  
  if (key) {
    return arr.reduce((sum, item) => {
      const value = typeof key === 'function' ? key(item) : item[key]
      return sum + (Number(value) || 0)
    }, 0)
  }
  
  return arr.reduce((sum, item) => sum + (Number(item) || 0), 0)
}

/**
 * 数组平均值
 * @param {Array} arr - 数组
 * @param {string|Function} key - 求平均值的键或函数
 * @returns {number}
 */
export function averageArray(arr, key) {
  if (!Array.isArray(arr) || arr.length === 0) return 0
  return sumArray(arr, key) / arr.length
}

/**
 * 数组最大值
 * @param {Array} arr - 数组
 * @param {string|Function} key - 比较的键或函数
 * @returns {*}
 */
export function maxArray(arr, key) {
  if (!Array.isArray(arr) || arr.length === 0) return null
  
  if (key) {
    return arr.reduce((max, item) => {
      const value = typeof key === 'function' ? key(item) : item[key]
      const maxValue = typeof key === 'function' ? key(max) : max[key]
      return (value > maxValue) ? item : max
    })
  }
  
  return Math.max(...arr)
}

/**
 * 数组最小值
 * @param {Array} arr - 数组
 * @param {string|Function} key - 比较的键或函数
 * @returns {*}
 */
export function minArray(arr, key) {
  if (!Array.isArray(arr) || arr.length === 0) return null
  
  if (key) {
    return arr.reduce((min, item) => {
      const value = typeof key === 'function' ? key(item) : item[key]
      const minValue = typeof key === 'function' ? key(min) : min[key]
      return (value < minValue) ? item : min
    })
  }
  
  return Math.min(...arr)
}


