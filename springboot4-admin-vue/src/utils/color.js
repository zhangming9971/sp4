/**
 * 颜色工具函数
 */

/**
 * 十六进制转 RGB
 * @param {string} hex - 十六进制颜色值（如：#FF0000 或 FF0000）
 * @returns {Object} { r, g, b }
 */
export function hexToRgb(hex) {
  const result = /^#?([a-f\d]{2})([a-f\d]{2})([a-f\d]{2})$/i.exec(hex)
  return result ? {
    r: parseInt(result[1], 16),
    g: parseInt(result[2], 16),
    b: parseInt(result[3], 16)
  } : null
}

/**
 * RGB 转十六进制
 * @param {number} r - 红色值 (0-255)
 * @param {number} g - 绿色值 (0-255)
 * @param {number} b - 蓝色值 (0-255)
 * @returns {string} 十六进制颜色值
 */
export function rgbToHex(r, g, b) {
  return '#' + [r, g, b].map(x => {
    const hex = x.toString(16)
    return hex.length === 1 ? '0' + hex : hex
  }).join('')
}

/**
 * RGB 转 HSL
 * @param {number} r - 红色值 (0-255)
 * @param {number} g - 绿色值 (0-255)
 * @param {number} b - 蓝色值 (0-255)
 * @returns {Object} { h, s, l }
 */
export function rgbToHsl(r, g, b) {
  r /= 255
  g /= 255
  b /= 255
  
  const max = Math.max(r, g, b)
  const min = Math.min(r, g, b)
  let h, s, l = (max + min) / 2
  
  if (max === min) {
    h = s = 0
  } else {
    const d = max - min
    s = l > 0.5 ? d / (2 - max - min) : d / (max + min)
    
    switch (max) {
      case r:
        h = ((g - b) / d + (g < b ? 6 : 0)) / 6
        break
      case g:
        h = ((b - r) / d + 2) / 6
        break
      case b:
        h = ((r - g) / d + 4) / 6
        break
    }
  }
  
  return {
    h: Math.round(h * 360),
    s: Math.round(s * 100),
    l: Math.round(l * 100)
  }
}

/**
 * 生成随机颜色
 * @returns {string} 十六进制颜色值
 */
export function randomColor() {
  return '#' + Math.floor(Math.random() * 16777215).toString(16).padStart(6, '0')
}

/**
 * 颜色变亮
 * @param {string} hex - 十六进制颜色值
 * @param {number} percent - 变亮百分比 (0-100)
 * @returns {string} 十六进制颜色值
 */
export function lightenColor(hex, percent) {
  const rgb = hexToRgb(hex)
  if (!rgb) return hex
  
  const r = Math.min(255, Math.round(rgb.r + (255 - rgb.r) * percent / 100))
  const g = Math.min(255, Math.round(rgb.g + (255 - rgb.g) * percent / 100))
  const b = Math.min(255, Math.round(rgb.b + (255 - rgb.b) * percent / 100))
  
  return rgbToHex(r, g, b)
}

/**
 * 颜色变暗
 * @param {string} hex - 十六进制颜色值
 * @param {number} percent - 变暗百分比 (0-100)
 * @returns {string} 十六进制颜色值
 */
export function darkenColor(hex, percent) {
  const rgb = hexToRgb(hex)
  if (!rgb) return hex
  
  const r = Math.max(0, Math.round(rgb.r * (1 - percent / 100)))
  const g = Math.max(0, Math.round(rgb.g * (1 - percent / 100)))
  const b = Math.max(0, Math.round(rgb.b * (1 - percent / 100)))
  
  return rgbToHex(r, g, b)
}

/**
 * 判断颜色是否为深色
 * @param {string} hex - 十六进制颜色值
 * @returns {boolean}
 */
export function isDarkColor(hex) {
  const rgb = hexToRgb(hex)
  if (!rgb) return false
  
  // 计算亮度
  const brightness = (rgb.r * 299 + rgb.g * 587 + rgb.b * 114) / 1000
  return brightness < 128
}

/**
 * 获取颜色的对比色（黑色或白色）
 * @param {string} hex - 十六进制颜色值
 * @returns {string} '#000000' 或 '#FFFFFF'
 */
export function getContrastColor(hex) {
  return isDarkColor(hex) ? '#FFFFFF' : '#000000'
}


