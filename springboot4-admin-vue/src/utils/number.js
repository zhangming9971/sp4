/**
 * 数字工具函数
 */

/**
 * 数字格式化（千分位）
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
 * 数字补零
 * @param {number|string} num - 数字
 * @param {number} length - 目标长度
 * @returns {string}
 */
export function padZero(num, length = 2) {
  const str = String(num)
  if (str.length >= length) return str
  return '0'.repeat(length - str.length) + str
}

/**
 * 数字范围限制
 * @param {number} num - 数字
 * @param {number} min - 最小值
 * @param {number} max - 最大值
 * @returns {number}
 */
export function clamp(num, min, max) {
  if (num < min) return min
  if (num > max) return max
  return num
}

/**
 * 数字是否在范围内
 * @param {number} num - 数字
 * @param {number} min - 最小值
 * @param {number} max - 最大值
 * @returns {boolean}
 */
export function inRange(num, min, max) {
  return num >= min && num <= max
}

/**
 * 生成随机整数
 * @param {number} min - 最小值
 * @param {number} max - 最大值
 * @returns {number}
 */
export function randomInt(min, max) {
  return Math.floor(Math.random() * (max - min + 1)) + min
}

/**
 * 生成随机浮点数
 * @param {number} min - 最小值
 * @param {number} max - 最大值
 * @param {number} decimals - 小数位数
 * @returns {number}
 */
export function randomFloat(min, max, decimals = 2) {
  const num = Math.random() * (max - min) + min
  return Number(num.toFixed(decimals))
}

/**
 * 数字转中文
 * @param {number} num - 数字
 * @returns {string}
 */
export function numberToChinese(num) {
  if (num === 0) return '零'
  
  const digits = ['', '一', '二', '三', '四', '五', '六', '七', '八', '九']
  const units = ['', '十', '百', '千', '万']
  
  if (num < 10) return digits[num]
  if (num < 20) return num === 10 ? '十' : '十' + digits[num % 10]
  if (num < 100) {
    const tens = Math.floor(num / 10)
    const ones = num % 10
    return digits[tens] + '十' + (ones > 0 ? digits[ones] : '')
  }
  
  // 简化版本，仅支持到万
  let result = ''
  let temp = num
  let unitIndex = 0
  
  while (temp > 0 && unitIndex < units.length) {
    const digit = temp % 10
    if (digit > 0) {
      result = digits[digit] + units[unitIndex] + result
    }
    temp = Math.floor(temp / 10)
    unitIndex++
  }
  
  return result
}

/**
 * 数字转罗马数字
 * @param {number} num - 数字（1-3999）
 * @returns {string}
 */
export function numberToRoman(num) {
  if (num < 1 || num > 3999) return ''
  
  const values = [1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1]
  const numerals = ['M', 'CM', 'D', 'CD', 'C', 'XC', 'L', 'XL', 'X', 'IX', 'V', 'IV', 'I']
  
  let result = ''
  for (let i = 0; i < values.length; i++) {
    while (num >= values[i]) {
      result += numerals[i]
      num -= values[i]
    }
  }
  return result
}

/**
 * 数字转科学计数法
 * @param {number} num - 数字
 * @param {number} decimals - 小数位数
 * @returns {string}
 */
export function toScientificNotation(num, decimals = 2) {
  if (num === 0) return '0'
  const exp = Math.floor(Math.log10(Math.abs(num)))
  const coeff = num / Math.pow(10, exp)
  return `${coeff.toFixed(decimals)}e${exp}`
}

/**
 * 数字转百分比
 * @param {number} num - 数字
 * @param {number} decimals - 小数位数
 * @returns {string}
 */
export function toPercent(num, decimals = 2) {
  if (num === null || num === undefined || isNaN(num)) return ''
  return `${(num * 100).toFixed(decimals)}%`
}

/**
 * 数字转文件大小
 * @param {number} bytes - 字节数
 * @param {number} decimals - 小数位数
 * @returns {string}
 */
export function toFileSize(bytes, decimals = 2) {
  if (bytes === 0) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB', 'TB', 'PB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return `${parseFloat((bytes / Math.pow(k, i)).toFixed(decimals))} ${sizes[i]}`
}

/**
 * 数字转中文金额
 * @param {number} amount - 金额
 * @returns {string}
 */
export function toChineseAmount(amount) {
  if (amount === 0) return '零元整'
  
  const digits = ['零', '壹', '贰', '叁', '肆', '伍', '陆', '柒', '捌', '玖']
  const units = ['', '拾', '佰', '仟']
  const bigUnits = ['', '万', '亿']
  
  // 简化版本
  let result = ''
  let temp = Math.floor(amount)
  let unitIndex = 0
  let bigUnitIndex = 0
  
  while (temp > 0) {
    const digit = temp % 10
    if (digit > 0) {
      result = digits[digit] + units[unitIndex % 4] + result
    }
    temp = Math.floor(temp / 10)
    unitIndex++
    if (unitIndex % 4 === 0) {
      result = bigUnits[bigUnitIndex] + result
      bigUnitIndex++
    }
  }
  
  // 处理小数部分
  const decimal = Math.round((amount % 1) * 100)
  if (decimal > 0) {
    const jiao = Math.floor(decimal / 10)
    const fen = decimal % 10
    result += '元'
    if (jiao > 0) result += digits[jiao] + '角'
    if (fen > 0) result += digits[fen] + '分'
  } else {
    result += '元整'
  }
  
  return result
}


