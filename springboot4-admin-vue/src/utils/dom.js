/**
 * DOM 操作工具函数
 */

/**
 * 滚动到指定元素
 * @param {string|HTMLElement} element - 元素选择器或元素对象
 * @param {Object} options - 滚动选项
 */
export function scrollToElement(element, options = {}) {
  const {
    behavior = 'smooth',
    block = 'start',
    inline = 'nearest'
  } = options
  
  const el = typeof element === 'string' 
    ? document.querySelector(element) 
    : element
    
  if (el) {
    el.scrollIntoView({ behavior, block, inline })
  }
}

/**
 * 滚动到顶部
 * @param {Object} options - 滚动选项
 */
export function scrollToTop(options = {}) {
  window.scrollTo({
    top: 0,
    behavior: options.behavior || 'smooth'
  })
}

/**
 * 获取元素在页面中的位置
 * @param {HTMLElement} element - 元素对象
 * @returns {Object} { top, left, width, height }
 */
export function getElementPosition(element) {
  if (!element) return null
  
  const rect = element.getBoundingClientRect()
  return {
    top: rect.top + window.scrollY,
    left: rect.left + window.scrollX,
    width: rect.width,
    height: rect.height
  }
}

/**
 * 检查元素是否在视口中
 * @param {HTMLElement} element - 元素对象
 * @returns {boolean}
 */
export function isElementInViewport(element) {
  if (!element) return false
  
  const rect = element.getBoundingClientRect()
  return (
    rect.top >= 0 &&
    rect.left >= 0 &&
    rect.bottom <= (window.innerHeight || document.documentElement.clientHeight) &&
    rect.right <= (window.innerWidth || document.documentElement.clientWidth)
  )
}

/**
 * 获取滚动位置
 * @returns {Object} { x, y }
 */
export function getScrollPosition() {
  return {
    x: window.pageXOffset || document.documentElement.scrollLeft,
    y: window.pageYOffset || document.documentElement.scrollTop
  }
}

/**
 * 设置滚动位置
 * @param {number} x - 水平位置
 * @param {number} y - 垂直位置
 */
export function setScrollPosition(x, y) {
  window.scrollTo(x, y)
}

/**
 * 监听元素进入视口
 * @param {HTMLElement} element - 元素对象
 * @param {Function} callback - 回调函数
 * @returns {IntersectionObserver}
 */
export function observeElementInViewport(element, callback) {
  if (!element || typeof callback !== 'function') return null
  
  const observer = new IntersectionObserver((entries) => {
    entries.forEach(entry => {
      if (entry.isIntersecting) {
        callback(entry)
      }
    })
  })
  
  observer.observe(element)
  return observer
}


