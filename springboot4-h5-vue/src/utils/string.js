/**
 * 字符串处理工具函数
 */

/**
 * 字符串截断
 * @param {string} str - 字符串
 * @param {number} length - 最大长度
 * @param {string} suffix - 后缀（默认：'...'）
 * @returns {string}
 */
export function truncate(str, length, suffix = '...') {
  if (!str || str.length <= length) {
    return str
  }
  return str.substring(0, length) + suffix
}

/**
 * 字符串脱敏
 * @param {string} str - 字符串
 * @param {number} start - 开始位置（保留的字符数）
 * @param {number} end - 结束位置（保留的字符数）
 * @param {string} mask - 脱敏字符（默认：'*'）
 * @returns {string}
 */
export function maskString(str, start = 3, end = 4, mask = '*') {
  if (!str || str.length <= start + end) {
    return str
  }
  
  const startStr = str.substring(0, start)
  const endStr = str.substring(str.length - end)
  const maskStr = mask.repeat(str.length - start - end)
  
  return startStr + maskStr + endStr
}

/**
 * 手机号脱敏
 * @param {string} phone - 手机号
 * @returns {string}
 */
export function maskPhone(phone) {
  if (!phone || phone.length !== 11) {
    return phone
  }
  return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}

/**
 * 邮箱脱敏
 * @param {string} email - 邮箱
 * @returns {string}
 */
export function maskEmail(email) {
  if (!email || !email.includes('@')) {
    return email
  }
  
  const [local, domain] = email.split('@')
  const maskedLocal = local.length > 2 
    ? local.substring(0, 2) + '*'.repeat(local.length - 2)
    : local
  
  return `${maskedLocal}@${domain}`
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
 * 驼峰命名转短横线命名
 * @param {string} str - 驼峰命名字符串
 * @returns {string}
 */
export function camelToKebab(str) {
  return str.replace(/([A-Z])/g, '-$1').toLowerCase()
}

/**
 * 短横线命名转驼峰命名
 * @param {string} str - 短横线命名字符串
 * @returns {string}
 */
export function kebabToCamel(str) {
  return str.replace(/-([a-z])/g, (g) => g[1].toUpperCase())
}

/**
 * 去除HTML标签
 * @param {string} html - HTML字符串
 * @returns {string}
 */
export function stripHtml(html) {
  if (!html) return ''
  const tmp = document.createElement('div')
  tmp.innerHTML = html
  return tmp.textContent || tmp.innerText || ''
}

/**
 * 转义HTML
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
  return str.replace(/[&<>"']/g, (m) => map[m])
}

