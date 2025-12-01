/**
 * 字符串工具函数
 */

/**
 * 首字母大写
 * @param {string} str - 字符串
 * @returns {string}
 */
export function capitalize(str) {
  if (!str) return ''
  return str.charAt(0).toUpperCase() + str.slice(1).toLowerCase()
}

/**
 * 驼峰转下划线
 * @param {string} str - 驼峰字符串
 * @returns {string}
 */
export function camelToSnake(str) {
  if (!str) return ''
  return str.replace(/([A-Z])/g, '_$1').toLowerCase()
}

/**
 * 下划线转驼峰
 * @param {string} str - 下划线字符串
 * @returns {string}
 */
export function snakeToCamel(str) {
  if (!str) return ''
  return str.replace(/_([a-z])/g, (_, letter) => letter.toUpperCase())
}

/**
 * 驼峰转短横线
 * @param {string} str - 驼峰字符串
 * @returns {string}
 */
export function camelToKebab(str) {
  if (!str) return ''
  return str.replace(/([A-Z])/g, '-$1').toLowerCase()
}

/**
 * 短横线转驼峰
 * @param {string} str - 短横线字符串
 * @returns {string}
 */
export function kebabToCamel(str) {
  if (!str) return ''
  return str.replace(/-([a-z])/g, (_, letter) => letter.toUpperCase())
}

/**
 * 截断字符串
 * @param {string} str - 字符串
 * @param {number} length - 最大长度
 * @param {string} suffix - 后缀
 * @returns {string}
 */
export function truncate(str, length = 50, suffix = '...') {
  if (!str) return ''
  if (str.length <= length) return str
  return str.substring(0, length) + suffix
}

/**
 * 去除字符串两端空白
 * @param {string} str - 字符串
 * @returns {string}
 */
export function trim(str) {
  if (!str) return ''
  return str.trim()
}

/**
 * 去除字符串所有空白
 * @param {string} str - 字符串
 * @returns {string}
 */
export function removeWhitespace(str) {
  if (!str) return ''
  return str.replace(/\s+/g, '')
}

/**
 * 转义 HTML
 * @param {string} str - 字符串
 * @returns {string}
 */
export function escapeHtml(str) {
  if (!str) return ''
  const map = {
    '&': '&amp;',
    '<': '&lt;',
    '>': '&gt;',
    '"': '&quot;',
    "'": '&#039;'
  }
  return str.replace(/[&<>"']/g, m => map[m])
}

/**
 * 反转义 HTML
 * @param {string} str - 字符串
 * @returns {string}
 */
export function unescapeHtml(str) {
  if (!str) return ''
  const map = {
    '&amp;': '&',
    '&lt;': '<',
    '&gt;': '>',
    '&quot;': '"',
    '&#039;': "'"
  }
  return str.replace(/&amp;|&lt;|&gt;|&quot;|&#039;/g, m => map[m])
}

/**
 * 字符串填充
 * @param {string} str - 字符串
 * @param {number} length - 目标长度
 * @param {string} padString - 填充字符
 * @param {string} position - 填充位置 'start' | 'end'
 * @returns {string}
 */
export function pad(str, length, padString = ' ', position = 'end') {
  if (!str) str = ''
  const strLength = str.length
  if (strLength >= length) return str
  
  const padLength = length - strLength
  const padStr = padString.repeat(Math.ceil(padLength / padString.length)).substring(0, padLength)
  
  return position === 'start' ? padStr + str : str + padStr
}

/**
 * 字符串重复
 * @param {string} str - 字符串
 * @param {number} count - 重复次数
 * @returns {string}
 */
export function repeat(str, count) {
  if (!str || count <= 0) return ''
  return str.repeat(count)
}

/**
 * 字符串替换（支持正则）
 * @param {string} str - 字符串
 * @param {string|RegExp} search - 搜索字符串或正则
 * @param {string} replace - 替换字符串
 * @returns {string}
 */
export function replace(str, search, replace) {
  if (!str) return ''
  return str.replace(search, replace)
}

/**
 * 字符串替换所有
 * @param {string} str - 字符串
 * @param {string} search - 搜索字符串
 * @param {string} replace - 替换字符串
 * @returns {string}
 */
export function replaceAll(str, search, replace) {
  if (!str) return ''
  return str.split(search).join(replace)
}

/**
 * 字符串是否包含
 * @param {string} str - 字符串
 * @param {string} search - 搜索字符串
 * @param {boolean} caseSensitive - 是否区分大小写
 * @returns {boolean}
 */
export function includes(str, search, caseSensitive = true) {
  if (!str || !search) return false
  if (!caseSensitive) {
    return str.toLowerCase().includes(search.toLowerCase())
  }
  return str.includes(search)
}

/**
 * 字符串是否以指定字符串开头
 * @param {string} str - 字符串
 * @param {string} prefix - 前缀
 * @returns {boolean}
 */
export function startsWith(str, prefix) {
  if (!str || !prefix) return false
  return str.startsWith(prefix)
}

/**
 * 字符串是否以指定字符串结尾
 * @param {string} str - 字符串
 * @param {string} suffix - 后缀
 * @returns {boolean}
 */
export function endsWith(str, suffix) {
  if (!str || !suffix) return false
  return str.endsWith(suffix)
}

/**
 * 生成随机字符串
 * @param {number} length - 长度
 * @param {string} chars - 字符集
 * @returns {string}
 */
export function randomString(length = 8, chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789') {
  let result = ''
  for (let i = 0; i < length; i++) {
    result += chars.charAt(Math.floor(Math.random() * chars.length))
  }
  return result
}

/**
 * 字符串转数字
 * @param {string} str - 字符串
 * @param {number} defaultValue - 默认值
 * @returns {number}
 */
export function toNumber(str, defaultValue = 0) {
  if (!str) return defaultValue
  const num = Number(str)
  return isNaN(num) ? defaultValue : num
}

/**
 * 字符串转布尔值
 * @param {string} str - 字符串
 * @returns {boolean}
 */
export function toBoolean(str) {
  if (!str) return false
  return str.toLowerCase() === 'true' || str === '1'
}


