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
  return /^[a-zA-Z0-9_]{3,20}$/.test(username)
}

/**
 * 验证邮箱
 * @param {string} email - 邮箱
 * @returns {boolean}
 */
export function validateEmail(email) {
  if (!email) return false
  return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)
}

/**
 * 验证手机号（中国大陆）
 * @param {string} phone - 手机号
 * @returns {boolean}
 */
export function validatePhone(phone) {
  if (!phone) return false
  return /^1[3-9]\d{9}$/.test(phone)
}

/**
 * 验证密码强度
 * @param {string} password - 密码
 * @returns {Object} { valid: boolean, strength: string, message: string }
 */
export function validatePassword(password) {
  if (!password) {
    return {
      valid: false,
      strength: 'weak',
      message: '密码不能为空'
    }
  }

  if (password.length < 6) {
    return {
      valid: false,
      strength: 'weak',
      message: '密码长度至少6位'
    }
  }

  if (password.length > 20) {
    return {
      valid: false,
      strength: 'weak',
      message: '密码长度不能超过20位'
    }
  }

  // 检查密码强度
  let strength = 'weak'
  let hasNumber = /\d/.test(password)
  let hasLetter = /[a-zA-Z]/.test(password)
  let hasSpecial = /[!@#$%^&*(),.?":{}|<>]/.test(password)

  if (hasNumber && hasLetter && hasSpecial && password.length >= 8) {
    strength = 'strong'
  } else if ((hasNumber && hasLetter) || (hasLetter && hasSpecial) || (hasNumber && hasSpecial)) {
    strength = 'medium'
  }

  return {
    valid: true,
    strength,
    message: strength === 'strong' ? '密码强度：强' : strength === 'medium' ? '密码强度：中' : '密码强度：弱'
  }
}

/**
 * 验证身份证号（中国大陆）
 * @param {string} idCard - 身份证号
 * @returns {boolean}
 */
export function validateIdCard(idCard) {
  if (!idCard) return false
  // 15位或18位身份证号
  return /^(\d{15}|\d{17}[\dXx])$/.test(idCard)
}

/**
 * 验证URL
 * @param {string} url - URL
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

