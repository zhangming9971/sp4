/**
 * 设备检测工具函数
 */

/**
 * 检测是否为移动设备
 * @returns {boolean}
 */
export function isMobile() {
  return /Android|webOS|iPhone|iPad|iPod|BlackBerry|IEMobile|Opera Mini/i.test(
    navigator.userAgent
  )
}

/**
 * 检测是否为iOS设备
 * @returns {boolean}
 */
export function isIOS() {
  return /iPad|iPhone|iPod/.test(navigator.userAgent) && !window.MSStream
}

/**
 * 检测是否为Android设备
 * @returns {boolean}
 */
export function isAndroid() {
  return /Android/.test(navigator.userAgent)
}

/**
 * 检测是否为微信浏览器
 * @returns {boolean}
 */
export function isWeChat() {
  return /MicroMessenger/i.test(navigator.userAgent)
}

/**
 * 检测是否为支付宝浏览器
 * @returns {boolean}
 */
export function isAlipay() {
  return /AlipayClient/i.test(navigator.userAgent)
}

/**
 * 检测浏览器类型
 * @returns {string} 'chrome' | 'firefox' | 'safari' | 'edge' | 'unknown'
 */
export function getBrowser() {
  const ua = navigator.userAgent.toLowerCase()
  
  if (ua.includes('chrome') && !ua.includes('edge')) {
    return 'chrome'
  }
  if (ua.includes('firefox')) {
    return 'firefox'
  }
  if (ua.includes('safari') && !ua.includes('chrome')) {
    return 'safari'
  }
  if (ua.includes('edge')) {
    return 'edge'
  }
  
  return 'unknown'
}

/**
 * 获取设备信息
 * @returns {Object} 设备信息对象
 */
export function getDeviceInfo() {
  return {
    isMobile: isMobile(),
    isIOS: isIOS(),
    isAndroid: isAndroid(),
    isWeChat: isWeChat(),
    isAlipay: isAlipay(),
    browser: getBrowser(),
    userAgent: navigator.userAgent,
    platform: navigator.platform,
    language: navigator.language,
    screenWidth: window.screen.width,
    screenHeight: window.screen.height,
    windowWidth: window.innerWidth,
    windowHeight: window.innerHeight
  }
}

/**
 * 检测是否支持触摸
 * @returns {boolean}
 */
export function isTouchDevice() {
  return (
    'ontouchstart' in window ||
    navigator.maxTouchPoints > 0 ||
    navigator.msMaxTouchPoints > 0
  )
}

