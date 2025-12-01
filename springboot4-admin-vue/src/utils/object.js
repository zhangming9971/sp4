/**
 * 对象工具函数
 */

/**
 * 深拷贝对象
 * @param {*} obj - 要拷贝的对象
 * @returns {*}
 */
export function deepClone(obj) {
  if (obj === null || typeof obj !== 'object') return obj
  if (obj instanceof Date) return new Date(obj.getTime())
  if (obj instanceof Array) return obj.map(item => deepClone(item))
  if (typeof obj === 'object') {
    const clonedObj = {}
    for (const key in obj) {
      if (obj.hasOwnProperty(key)) {
        clonedObj[key] = deepClone(obj[key])
      }
    }
    return clonedObj
  }
}

/**
 * 对象合并
 * @param {Object} target - 目标对象
 * @param {...Object} sources - 源对象
 * @returns {Object}
 */
export function merge(target, ...sources) {
  if (!target) target = {}
  sources.forEach(source => {
    if (source) {
      Object.keys(source).forEach(key => {
        if (typeof source[key] === 'object' && !Array.isArray(source[key]) && source[key] !== null) {
          target[key] = merge(target[key] || {}, source[key])
        } else {
          target[key] = source[key]
        }
      })
    }
  })
  return target
}

/**
 * 对象属性选择
 * @param {Object} obj - 对象
 * @param {string[]} keys - 要选择的键
 * @returns {Object}
 */
export function pick(obj, keys) {
  if (!obj || !keys || !Array.isArray(keys)) return {}
  const result = {}
  keys.forEach(key => {
    if (key in obj) {
      result[key] = obj[key]
    }
  })
  return result
}

/**
 * 对象属性排除
 * @param {Object} obj - 对象
 * @param {string[]} keys - 要排除的键
 * @returns {Object}
 */
export function omit(obj, keys) {
  if (!obj) return {}
  if (!keys || !Array.isArray(keys)) return { ...obj }
  const result = {}
  Object.keys(obj).forEach(key => {
    if (!keys.includes(key)) {
      result[key] = obj[key]
    }
  })
  return result
}

/**
 * 对象是否为空
 * @param {Object} obj - 对象
 * @returns {boolean}
 */
export function isEmpty(obj) {
  if (obj === null || obj === undefined) return true
  if (Array.isArray(obj) || typeof obj === 'string') return obj.length === 0
  return Object.keys(obj).length === 0
}

/**
 * 对象是否相等（浅比较）
 * @param {Object} obj1 - 对象1
 * @param {Object} obj2 - 对象2
 * @returns {boolean}
 */
export function isEqual(obj1, obj2) {
  if (obj1 === obj2) return true
  if (obj1 == null || obj2 == null) return false
  if (typeof obj1 !== 'object' || typeof obj2 !== 'object') return false
  
  const keys1 = Object.keys(obj1)
  const keys2 = Object.keys(obj2)
  
  if (keys1.length !== keys2.length) return false
  
  for (const key of keys1) {
    if (!keys2.includes(key)) return false
    if (obj1[key] !== obj2[key]) return false
  }
  
  return true
}

/**
 * 对象转查询字符串
 * @param {Object} obj - 对象
 * @returns {string}
 */
export function toQueryString(obj) {
  if (!obj) return ''
  return Object.keys(obj)
    .filter(key => obj[key] != null && obj[key] !== '')
    .map(key => `${encodeURIComponent(key)}=${encodeURIComponent(obj[key])}`)
    .join('&')
}

/**
 * 查询字符串转对象
 * @param {string} queryString - 查询字符串
 * @returns {Object}
 */
export function fromQueryString(queryString) {
  if (!queryString) return {}
  const params = {}
  queryString.replace(/^\?/, '').split('&').forEach(param => {
    const [key, value] = param.split('=')
    if (key) {
      params[decodeURIComponent(key)] = value ? decodeURIComponent(value) : ''
    }
  })
  return params
}

/**
 * 对象扁平化
 * @param {Object} obj - 对象
 * @param {string} prefix - 前缀
 * @returns {Object}
 */
export function flatten(obj, prefix = '') {
  const result = {}
  for (const key in obj) {
    if (obj.hasOwnProperty(key)) {
      const newKey = prefix ? `${prefix}.${key}` : key
      if (typeof obj[key] === 'object' && obj[key] !== null && !Array.isArray(obj[key])) {
        Object.assign(result, flatten(obj[key], newKey))
      } else {
        result[newKey] = obj[key]
      }
    }
  }
  return result
}

/**
 * 扁平对象转嵌套对象
 * @param {Object} obj - 扁平对象
 * @returns {Object}
 */
export function unflatten(obj) {
  const result = {}
  for (const key in obj) {
    if (obj.hasOwnProperty(key)) {
      const keys = key.split('.')
      let current = result
      for (let i = 0; i < keys.length - 1; i++) {
        const k = keys[i]
        if (!(k in current)) {
          current[k] = {}
        }
        current = current[k]
      }
      current[keys[keys.length - 1]] = obj[key]
    }
  }
  return result
}

/**
 * 获取对象属性值（支持路径）
 * @param {Object} obj - 对象
 * @param {string} path - 路径（如：'user.name'）
 * @param {*} defaultValue - 默认值
 * @returns {*}
 */
export function get(obj, path, defaultValue) {
  if (!obj || !path) return defaultValue
  const keys = path.split('.')
  let result = obj
  for (const key of keys) {
    if (result == null) return defaultValue
    result = result[key]
  }
  return result !== undefined ? result : defaultValue
}

/**
 * 设置对象属性值（支持路径）
 * @param {Object} obj - 对象
 * @param {string} path - 路径（如：'user.name'）
 * @param {*} value - 值
 * @returns {Object}
 */
export function set(obj, path, value) {
  if (!obj || !path) return obj
  const keys = path.split('.')
  const lastKey = keys.pop()
  let current = obj
  for (const key of keys) {
    if (!(key in current) || typeof current[key] !== 'object' || current[key] === null) {
      current[key] = {}
    }
    current = current[key]
  }
  current[lastKey] = value
  return obj
}

/**
 * 删除对象属性（支持路径）
 * @param {Object} obj - 对象
 * @param {string} path - 路径（如：'user.name'）
 * @returns {boolean}
 */
export function unset(obj, path) {
  if (!obj || !path) return false
  const keys = path.split('.')
  const lastKey = keys.pop()
  let current = obj
  for (const key of keys) {
    if (!(key in current) || typeof current[key] !== 'object' || current[key] === null) {
      return false
    }
    current = current[key]
  }
  return delete current[lastKey]
}


