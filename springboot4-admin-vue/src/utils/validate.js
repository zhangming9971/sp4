/**
 * 表单验证工具函数
 */

/**
 * 验证用户名
 * @param {string} username - 用户名
 * @returns {boolean}
 */
export function validateUsername(username) {
  if (!username) return false
  // 用户名：3-20个字符，只能包含字母、数字、下划线
  const re = /^[a-zA-Z0-9_]{3,20}$/
  return re.test(username)
}

/**
 * 验证密码强度
 * @param {string} password - 密码
 * @returns {object} { valid: boolean, strength: string, message: string }
 */
export function validatePasswordStrength(password) {
  if (!password) {
    return { valid: false, strength: 'weak', message: '密码不能为空' }
  }

  if (password.length < 6) {
    return { valid: false, strength: 'weak', message: '密码长度不能少于6位' }
  }

  let strength = 0
  let message = ''

  // 检查长度
  if (password.length >= 8) strength++
  if (password.length >= 12) strength++

  // 检查是否包含小写字母
  if (/[a-z]/.test(password)) strength++

  // 检查是否包含大写字母
  if (/[A-Z]/.test(password)) strength++

  // 检查是否包含数字
  if (/[0-9]/.test(password)) strength++

  // 检查是否包含特殊字符
  if (/[^a-zA-Z0-9]/.test(password)) strength++

  if (strength <= 2) {
    return { valid: true, strength: 'weak', message: '密码强度：弱' }
  } else if (strength <= 4) {
    return { valid: true, strength: 'medium', message: '密码强度：中' }
  } else {
    return { valid: true, strength: 'strong', message: '密码强度：强' }
  }
}

/**
 * 验证身份证号
 * @param {string} idCard - 身份证号
 * @returns {boolean}
 */
export function validateIdCard(idCard) {
  if (!idCard) return false
  // 18位身份证号
  const re = /^[1-9]\d{5}(18|19|20)\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])\d{3}[\dXx]$/
  return re.test(idCard)
}

/**
 * 验证URL
 * @param {string} url - URL地址
 * @returns {boolean}
 */
export function validateUrl(url) {
  if (!url) return false
  try {
    new URL(url)
    return true
  } catch {
    return false
  }
}

/**
 * 验证IP地址
 * @param {string} ip - IP地址
 * @returns {boolean}
 */
export function validateIp(ip) {
  if (!ip) return false
  const re = /^((25[0-5]|2[0-4]\d|[01]?\d\d?)\.){3}(25[0-5]|2[0-4]\d|[01]?\d\d?)$/
  return re.test(ip)
}

/**
 * 验证端口号
 * @param {number|string} port - 端口号
 * @returns {boolean}
 */
export function validatePort(port) {
  const num = typeof port === 'string' ? parseInt(port, 10) : port
  return !isNaN(num) && num >= 1 && num <= 65535
}

/**
 * 验证中文
 * @param {string} text - 文本
 * @returns {boolean}
 */
export function validateChinese(text) {
  if (!text) return false
  const re = /^[\u4e00-\u9fa5]+$/
  return re.test(text)
}

/**
 * 验证数字（整数或小数）
 * @param {string|number} num - 数字
 * @returns {boolean}
 */
export function validateNumber(num) {
  if (num === null || num === undefined || num === '') return false
  return !isNaN(Number(num))
}

/**
 * 验证整数
 * @param {string|number} num - 数字
 * @returns {boolean}
 */
export function validateInteger(num) {
  if (num === null || num === undefined || num === '') return false
  return Number.isInteger(Number(num))
}

/**
 * 验证正整数
 * @param {string|number} num - 数字
 * @returns {boolean}
 */
export function validatePositiveInteger(num) {
  if (!validateInteger(num)) return false
  return Number(num) > 0
}

/**
 * 验证非负整数
 * @param {string|number} num - 数字
 * @returns {boolean}
 */
export function validateNonNegativeInteger(num) {
  if (!validateInteger(num)) return false
  return Number(num) >= 0
}


