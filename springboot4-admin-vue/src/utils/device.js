/**
 * 设备检测工具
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
 * 检测是否为 iOS 设备
 * @returns {boolean}
 */
export function isIOS() {
  return /iPad|iPhone|iPod/.test(navigator.userAgent) && !window.MSStream
}

/**
 * 检测是否为 Android 设备
 * @returns {boolean}
 */
export function isAndroid() {
  return /Android/.test(navigator.userAgent)
}

/**
 * 检测是否为 Windows 设备
 * @returns {boolean}
 */
export function isWindows() {
  return /Windows/.test(navigator.userAgent)
}

/**
 * 检测是否为 Mac 设备
 * @returns {boolean}
 */
export function isMac() {
  return /Macintosh|Mac OS X/.test(navigator.userAgent)
}

/**
 * 检测是否为 Linux 设备
 * @returns {boolean}
 */
export function isLinux() {
  return /Linux/.test(navigator.userAgent) && !isAndroid()
}

/**
 * 检测浏览器类型
 * @returns {string} 'Chrome' | 'Firefox' | 'Safari' | 'Edge' | 'IE' | 'Opera' | 'Unknown'
 */
export function getBrowser() {
  const ua = navigator.userAgent
  
  if (ua.indexOf('Chrome') > -1 && ua.indexOf('Edg') === -1) {
    return 'Chrome'
  }
  if (ua.indexOf('Firefox') > -1) {
    return 'Firefox'
  }
  if (ua.indexOf('Safari') > -1 && ua.indexOf('Chrome') === -1) {
    return 'Safari'
  }
  if (ua.indexOf('Edg') > -1) {
    return 'Edge'
  }
  if (ua.indexOf('MSIE') > -1 || ua.indexOf('Trident') > -1) {
    return 'IE'
  }
  if (ua.indexOf('Opera') > -1 || ua.indexOf('OPR') > -1) {
    return 'Opera'
  }
  
  return 'Unknown'
}

/**
 * 检测浏览器版本
 * @returns {string}
 */
export function getBrowserVersion() {
  const ua = navigator.userAgent
  const browser = getBrowser()
  
  let version = 'Unknown'
  
  switch (browser) {
    case 'Chrome':
      version = ua.match(/Chrome\/(\d+)/)?.[1] || 'Unknown'
      break
    case 'Firefox':
      version = ua.match(/Firefox\/(\d+)/)?.[1] || 'Unknown'
      break
    case 'Safari':
      version = ua.match(/Version\/(\d+)/)?.[1] || 'Unknown'
      break
    case 'Edge':
      version = ua.match(/Edg\/(\d+)/)?.[1] || 'Unknown'
      break
    case 'IE':
      version = ua.match(/(?:MSIE |rv:)(\d+)/)?.[1] || 'Unknown'
      break
    case 'Opera':
      version = ua.match(/(?:Opera|OPR)\/(\d+)/)?.[1] || 'Unknown'
      break
  }
  
  return version
}

/**
 * 检测操作系统
 * @returns {string} 'iOS' | 'Android' | 'Windows' | 'Mac' | 'Linux' | 'Unknown'
 */
export function getOS() {
  if (isIOS()) return 'iOS'
  if (isAndroid()) return 'Android'
  if (isWindows()) return 'Windows'
  if (isMac()) return 'Mac'
  if (isLinux()) return 'Linux'
  return 'Unknown'
}

/**
 * 检测是否为触摸设备
 * @returns {boolean}
 */
export function isTouchDevice() {
  return (
    'ontouchstart' in window ||
    navigator.maxTouchPoints > 0 ||
    navigator.msMaxTouchPoints > 0
  )
}

/**
 * 获取屏幕宽度
 * @returns {number}
 */
export function getScreenWidth() {
  return window.innerWidth || document.documentElement.clientWidth || document.body.clientWidth
}

/**
 * 获取屏幕高度
 * @returns {number}
 */
export function getScreenHeight() {
  return window.innerHeight || document.documentElement.clientHeight || document.body.clientHeight
}

/**
 * 检测是否为小屏幕（移动设备）
 * @param {number} breakpoint - 断点（默认 768px）
 * @returns {boolean}
 */
export function isSmallScreen(breakpoint = 768) {
  return getScreenWidth() < breakpoint
}


