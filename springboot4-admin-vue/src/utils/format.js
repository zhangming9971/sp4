/**
 * 格式化工具函数
 */

/**
 * 格式化数字（千分位）
 * @param {number|string} num - 数字
 * @param {number} decimals - 小数位数
 * @returns {string}
 */
export function formatNumber(num, decimals = 0) {
  if (num === null || num === undefined || num === '') return ''
  
  const number = typeof num === 'string' ? parseFloat(num) : num
  if (isNaN(number)) return ''
  
  return number.toLocaleString('zh-CN', {
    minimumFractionDigits: decimals,
    maximumFractionDigits: decimals
  })
}

/**
 * 格式化金额
 * @param {number|string} amount - 金额
 * @param {string} symbol - 货币符号
 * @returns {string}
 */
export function formatCurrency(amount, symbol = '¥') {
  if (amount === null || amount === undefined || amount === '') return ''
  
  const num = typeof amount === 'string' ? parseFloat(amount) : amount
  if (isNaN(num)) return ''
  
  return `${symbol}${formatNumber(num, 2)}`
}

/**
 * 格式化百分比
 * @param {number|string} num - 数字
 * @param {number} decimals - 小数位数
 * @returns {string}
 */
export function formatPercent(num, decimals = 2) {
  if (num === null || num === undefined || num === '') return ''
  
  const number = typeof num === 'string' ? parseFloat(num) : num
  if (isNaN(number)) return ''
  
  return `${(number * 100).toFixed(decimals)}%`
}

/**
 * 格式化文件大小
 * @param {number} bytes - 字节数
 * @param {number} decimals - 小数位数
 * @returns {string}
 */
export function formatFileSize(bytes, decimals = 2) {
  if (bytes === 0) return '0 B'
  
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB', 'TB', 'PB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  
  return `${parseFloat((bytes / Math.pow(k, i)).toFixed(decimals))} ${sizes[i]}`
}

/**
 * 格式化时长（毫秒转可读格式）
 * @param {number} ms - 毫秒数
 * @returns {string}
 */
export function formatDuration(ms) {
  if (ms < 1000) return `${ms}ms`
  
  const seconds = Math.floor(ms / 1000)
  if (seconds < 60) return `${seconds}秒`
  
  const minutes = Math.floor(seconds / 60)
  if (minutes < 60) return `${minutes}分${seconds % 60}秒`
  
  const hours = Math.floor(minutes / 60)
  if (hours < 24) return `${hours}小时${minutes % 60}分`
  
  const days = Math.floor(hours / 24)
  return `${days}天${hours % 24}小时`
}

/**
 * 格式化相对时间（如：刚刚、1分钟前）
 * @param {Date|string|number} date - 日期
 * @returns {string}
 */
export function formatRelativeTime(date) {
  if (!date) return ''
  
  const d = new Date(date)
  if (isNaN(d.getTime())) return ''
  
  const now = new Date()
  const diff = now.getTime() - d.getTime()
  
  const seconds = Math.floor(diff / 1000)
  if (seconds < 60) return '刚刚'
  
  const minutes = Math.floor(seconds / 60)
  if (minutes < 60) return `${minutes}分钟前`
  
  const hours = Math.floor(minutes / 60)
  if (hours < 24) return `${hours}小时前`
  
  const days = Math.floor(hours / 24)
  if (days < 30) return `${days}天前`
  
  const months = Math.floor(days / 30)
  if (months < 12) return `${months}个月前`
  
  const years = Math.floor(months / 12)
  return `${years}年前`
}

/**
 * 截断文本
 * @param {string} text - 文本
 * @param {number} length - 最大长度
 * @param {string} suffix - 后缀
 * @returns {string}
 */
export function truncateText(text, length = 50, suffix = '...') {
  if (!text) return ''
  if (text.length <= length) return text
  return text.substring(0, length) + suffix
}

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


