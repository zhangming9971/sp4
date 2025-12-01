/**
 * 价格格式化工具函数
 */

/**
 * 格式化价格
 * @param {number|string} price - 价格
 * @param {number} decimals - 小数位数
 * @param {string} symbol - 货币符号
 * @returns {string}
 */
export function formatPrice(price, decimals = 2, symbol = '') {
  if (price === null || price === undefined || price === '') {
    return '--'
  }

  const num = typeof price === 'string' ? parseFloat(price) : price
  if (isNaN(num)) {
    return '--'
  }

  // 处理极小值
  if (num < 0.000001 && num > 0) {
    return `< ${symbol}0.000001`
  }

  // 处理极大值
  if (num >= 1000000000) {
    return `${symbol}${(num / 1000000000).toFixed(decimals)}B`
  } else if (num >= 1000000) {
    return `${symbol}${(num / 1000000).toFixed(decimals)}M`
  } else if (num >= 1000) {
    return `${symbol}${(num / 1000).toFixed(decimals)}K`
  }

  return `${symbol}${num.toFixed(decimals)}`
}

/**
 * 格式化市值
 * @param {number|string} marketCap - 市值
 * @returns {string}
 */
export function formatMarketCap(marketCap) {
  return formatPrice(marketCap, 2, '$')
}

/**
 * 格式化交易量
 * @param {number|string} volume - 交易量
 * @returns {string}
 */
export function formatVolume(volume) {
  return formatPrice(volume, 2, '$')
}

/**
 * 格式化涨跌幅
 * @param {number|string} change - 涨跌幅（百分比）
 * @param {boolean} showSign - 是否显示正负号
 * @returns {string}
 */
export function formatChange(change, showSign = true) {
  if (change === null || change === undefined || change === '') {
    return '--'
  }

  const num = typeof change === 'string' ? parseFloat(change) : change
  if (isNaN(num)) {
    return '--'
  }

  const sign = showSign && num > 0 ? '+' : ''
  return `${sign}${num.toFixed(2)}%`
}

/**
 * 获取涨跌颜色
 * @param {number|string} change - 涨跌幅
 * @returns {string} 颜色值
 */
export function getChangeColor(change) {
  if (change === null || change === undefined || change === '') {
    return '#969799'
  }

  const num = typeof change === 'string' ? parseFloat(change) : change
  if (isNaN(num)) {
    return '#969799'
  }

  if (num > 0) {
    return '#ee0a24' // 红色（涨）
  } else if (num < 0) {
    return '#07c160' // 绿色（跌）
  } else {
    return '#969799' // 灰色（平）
  }
}

/**
 * 格式化大数字（市值、交易量等）
 * @param {number|string} value - 数值
 * @param {number} decimals - 小数位数
 * @returns {string}
 */
export function formatLargeNumber(value, decimals = 2) {
  if (value === null || value === undefined || value === '') {
    return '--'
  }

  const num = typeof value === 'string' ? parseFloat(value) : value
  if (isNaN(num)) {
    return '--'
  }

  if (num >= 1000000000000) {
    return `${(num / 1000000000000).toFixed(decimals)}T`
  } else if (num >= 1000000000) {
    return `${(num / 1000000000).toFixed(decimals)}B`
  } else if (num >= 1000000) {
    return `${(num / 1000000).toFixed(decimals)}M`
  } else if (num >= 1000) {
    return `${(num / 1000).toFixed(decimals)}K`
  }

  return num.toFixed(decimals)
}

/**
 * 格式化流通量
 * @param {number|string} supply - 流通量
 * @param {string} symbol - 币种符号
 * @returns {string}
 */
export function formatSupply(supply, symbol = '') {
  if (supply === null || supply === undefined || supply === '') {
    return '--'
  }

  const num = typeof supply === 'string' ? parseFloat(supply) : supply
  if (isNaN(num)) {
    return '--'
  }

  const formatted = formatLargeNumber(num, 2)
  return symbol ? `${formatted} ${symbol}` : formatted
}

/**
 * 计算价格变化
 * @param {number} currentPrice - 当前价格
 * @param {number} previousPrice - 之前价格
 * @returns {number} 涨跌幅百分比
 */
export function calculateChange(currentPrice, previousPrice) {
  if (!currentPrice || !previousPrice || previousPrice === 0) {
    return 0
  }
  return ((currentPrice - previousPrice) / previousPrice) * 100
}

export default {
  formatPrice,
  formatMarketCap,
  formatVolume,
  formatChange,
  getChangeColor,
  formatLargeNumber,
  formatSupply,
  calculateChange
}

