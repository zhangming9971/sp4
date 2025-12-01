/**
 * 日期工具函数
 */

/**
 * 格式化日期
 * @param {Date|string|number} date - 日期
 * @param {string} format - 格式，默认 'YYYY-MM-DD HH:mm:ss'
 * @returns {string}
 */
export function formatDate(date, format = 'YYYY-MM-DD HH:mm:ss') {
  if (!date) return ''
  
  const d = new Date(date)
  if (isNaN(d.getTime())) return ''
  
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const hours = String(d.getHours()).padStart(2, '0')
  const minutes = String(d.getMinutes()).padStart(2, '0')
  const seconds = String(d.getSeconds()).padStart(2, '0')
  const milliseconds = String(d.getMilliseconds()).padStart(3, '0')
  
  return format
    .replace('YYYY', year)
    .replace('MM', month)
    .replace('DD', day)
    .replace('HH', hours)
    .replace('mm', minutes)
    .replace('ss', seconds)
    .replace('SSS', milliseconds)
}

/**
 * 获取相对时间
 * @param {Date|string|number} date - 日期
 * @returns {string}
 */
export function getRelativeTime(date) {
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
 * 获取日期范围
 * @param {string} type - 类型：'today' | 'yesterday' | 'week' | 'month' | 'year'
 * @returns {Object} { start, end }
 */
export function getDateRange(type) {
  const now = new Date()
  const today = new Date(now.getFullYear(), now.getMonth(), now.getDate())
  
  let start, end
  
  switch (type) {
    case 'today':
      start = new Date(today)
      end = new Date(today.getTime() + 24 * 60 * 60 * 1000 - 1)
      break
    case 'yesterday':
      start = new Date(today.getTime() - 24 * 60 * 60 * 1000)
      end = new Date(today.getTime() - 1)
      break
    case 'week':
      const dayOfWeek = now.getDay()
      start = new Date(today.getTime() - (dayOfWeek === 0 ? 6 : dayOfWeek - 1) * 24 * 60 * 60 * 1000)
      end = new Date(start.getTime() + 7 * 24 * 60 * 60 * 1000 - 1)
      break
    case 'month':
      start = new Date(now.getFullYear(), now.getMonth(), 1)
      end = new Date(now.getFullYear(), now.getMonth() + 1, 0, 23, 59, 59, 999)
      break
    case 'year':
      start = new Date(now.getFullYear(), 0, 1)
      end = new Date(now.getFullYear(), 11, 31, 23, 59, 59, 999)
      break
    default:
      start = today
      end = new Date(today.getTime() + 24 * 60 * 60 * 1000 - 1)
  }
  
  return { start, end }
}

/**
 * 日期加减
 * @param {Date|string|number} date - 日期
 * @param {number} amount - 数量
 * @param {string} unit - 单位：'day' | 'week' | 'month' | 'year'
 * @returns {Date}
 */
export function addDate(date, amount, unit = 'day') {
  const d = new Date(date)
  if (isNaN(d.getTime())) return new Date()
  
  switch (unit) {
    case 'day':
      d.setDate(d.getDate() + amount)
      break
    case 'week':
      d.setDate(d.getDate() + amount * 7)
      break
    case 'month':
      d.setMonth(d.getMonth() + amount)
      break
    case 'year':
      d.setFullYear(d.getFullYear() + amount)
      break
  }
  
  return d
}

/**
 * 计算两个日期之间的差值
 * @param {Date|string|number} date1 - 日期1
 * @param {Date|string|number} date2 - 日期2
 * @param {string} unit - 单位：'day' | 'hour' | 'minute' | 'second'
 * @returns {number}
 */
export function diffDate(date1, date2, unit = 'day') {
  const d1 = new Date(date1)
  const d2 = new Date(date2)
  
  if (isNaN(d1.getTime()) || isNaN(d2.getTime())) return 0
  
  const diff = Math.abs(d1.getTime() - d2.getTime())
  
  switch (unit) {
    case 'second':
      return Math.floor(diff / 1000)
    case 'minute':
      return Math.floor(diff / (1000 * 60))
    case 'hour':
      return Math.floor(diff / (1000 * 60 * 60))
    case 'day':
    default:
      return Math.floor(diff / (1000 * 60 * 60 * 24))
  }
}

/**
 * 判断是否为今天
 * @param {Date|string|number} date - 日期
 * @returns {boolean}
 */
export function isToday(date) {
  if (!date) return false
  const d = new Date(date)
  if (isNaN(d.getTime())) return false
  
  const today = new Date()
  return d.getDate() === today.getDate() &&
         d.getMonth() === today.getMonth() &&
         d.getFullYear() === today.getFullYear()
}

/**
 * 判断是否为昨天
 * @param {Date|string|number} date - 日期
 * @returns {boolean}
 */
export function isYesterday(date) {
  if (!date) return false
  const d = new Date(date)
  if (isNaN(d.getTime())) return false
  
  const yesterday = new Date()
  yesterday.setDate(yesterday.getDate() - 1)
  
  return d.getDate() === yesterday.getDate() &&
         d.getMonth() === yesterday.getMonth() &&
         d.getFullYear() === yesterday.getFullYear()
}

/**
 * 判断是否为本周
 * @param {Date|string|number} date - 日期
 * @returns {boolean}
 */
export function isThisWeek(date) {
  if (!date) return false
  const d = new Date(date)
  if (isNaN(d.getTime())) return false
  
  const now = new Date()
  const weekStart = getDateRange('week').start
  
  return d >= weekStart && d <= now
}

/**
 * 判断是否为本月
 * @param {Date|string|number} date - 日期
 * @returns {boolean}
 */
export function isThisMonth(date) {
  if (!date) return false
  const d = new Date(date)
  if (isNaN(d.getTime())) return false
  
  const now = new Date()
  return d.getMonth() === now.getMonth() &&
         d.getFullYear() === now.getFullYear()
}

/**
 * 判断是否为今年
 * @param {Date|string|number} date - 日期
 * @returns {boolean}
 */
export function isThisYear(date) {
  if (!date) return false
  const d = new Date(date)
  if (isNaN(d.getTime())) return false
  
  const now = new Date()
  return d.getFullYear() === now.getFullYear()
}

/**
 * 获取月份的第一天
 * @param {Date|string|number} date - 日期
 * @returns {Date}
 */
export function getMonthStart(date) {
  const d = new Date(date)
  if (isNaN(d.getTime())) return new Date()
  return new Date(d.getFullYear(), d.getMonth(), 1)
}

/**
 * 获取月份的最后一天
 * @param {Date|string|number} date - 日期
 * @returns {Date}
 */
export function getMonthEnd(date) {
  const d = new Date(date)
  if (isNaN(d.getTime())) return new Date()
  return new Date(d.getFullYear(), d.getMonth() + 1, 0)
}

/**
 * 获取年份的第一天
 * @param {Date|string|number} date - 日期
 * @returns {Date}
 */
export function getYearStart(date) {
  const d = new Date(date)
  if (isNaN(d.getTime())) return new Date()
  return new Date(d.getFullYear(), 0, 1)
}

/**
 * 获取年份的最后一天
 * @param {Date|string|number} date - 日期
 * @returns {Date}
 */
export function getYearEnd(date) {
  const d = new Date(date)
  if (isNaN(d.getTime())) return new Date()
  return new Date(d.getFullYear(), 11, 31)
}


