/**
 * Toast 工具类
 * 封装 Vant 的 showToast 方法，支持从后端配置获取样式
 * 提供统一的 API：toast.success(), toast.fail(), toast.loading(), toast.text()
 */

import { showToast as vantShowToast, closeToast } from 'vant'
import { getActivePinia } from 'pinia'
import { useConfigStore } from '@/stores/config'
import i18n from '@/i18n'

/**
 * 获取 Toast 配置
 * @returns {Object} Toast配置对象
 */
function getToastConfig() {
  // 默认配置
  const defaultConfig = {
    position: 'middle', // 位置：top, middle, bottom
    duration: 2000, // 持续时间（毫秒）
    overlay: false, // 是否显示遮罩层
    forbidClick: false, // 是否禁止背景点击
    closeOnClick: false, // 是否点击后关闭
    closeOnClickOverlay: false, // 是否点击遮罩层后关闭
    className: '', // 自定义类名
    // 样式配置
    style: {
      backgroundColor: 'rgba(0, 0, 0, 0.8)',
      color: '#fff',
      fontSize: '14px',
      borderRadius: '4px',
    padding: '12px 16px'
  },
  // 不同类型Toast的样式
  typeStyles: {
    success: {
      icon: 'success',
      backgroundColor: 'rgba(0, 0, 0, 0.8)',
      color: '#fff'
    },
    fail: {
      icon: 'fail',
      backgroundColor: 'rgba(0, 0, 0, 0.8)',
      color: '#fff'
    },
    loading: {
      icon: 'loading',
      backgroundColor: 'rgba(0, 0, 0, 0.8)',
      color: '#fff'
    },
    text: {
      backgroundColor: 'rgba(0, 0, 0, 0.8)',
      color: '#fff'
    }
  }
}

  try {
    const pinia = getActivePinia()
    if (pinia) {
      const configStore = useConfigStore()
      const toastConfig = configStore.toastConfig
      
      // 合并配置
      if (toastConfig) {
        return {
          ...defaultConfig,
          ...toastConfig,
          style: {
            ...defaultConfig.style,
            ...(toastConfig.style || {})
          },
          typeStyles: {
            ...defaultConfig.typeStyles,
            ...(toastConfig.typeStyles || {})
          }
        }
      }
    }
  } catch (error) {
    // 静默失败，使用默认配置
  }
  
  return defaultConfig
}

/**
 * 显示 Toast
 * @param {string|Object} message - 消息内容或配置对象
 * @param {string} type - Toast类型：success, fail, loading, text
 * @param {Object} options - 额外配置选项
 * @returns {Function} 关闭Toast的函数
 */
function showToast(message, type = 'text', options = {}) {
  const config = getToastConfig()
  
  // 如果message是对象，直接使用
  if (typeof message === 'object') {
    const toastOptions = {
      ...config,
      ...message,
      style: {
        ...config.style,
        ...(config.typeStyles[message.type || type] || {}),
        ...(message.style || {})
      }
    }
    
    // 如果message是国际化key，尝试翻译
    if (toastOptions.message && typeof toastOptions.message === 'string' && toastOptions.message.startsWith('$t:')) {
      const key = toastOptions.message.replace('$t:', '')
      toastOptions.message = i18n.global.t(key)
    }
    
    return vantShowToast(toastOptions)
  }
  
  // 如果message是字符串，构建配置对象
  let toastMessage = message
  
  // 如果是国际化key，尝试翻译
  if (typeof message === 'string' && message.startsWith('$t:')) {
    const key = message.replace('$t:', '')
    toastMessage = i18n.global.t(key)
  }
  
  const typeStyle = config.typeStyles[type] || {}
  const toastOptions = {
    message: toastMessage,
    type: type === 'text' ? undefined : type,
    position: options.position || config.position,
    duration: options.duration || config.duration,
    overlay: options.overlay !== undefined ? options.overlay : config.overlay,
    forbidClick: options.forbidClick !== undefined ? options.forbidClick : config.forbidClick,
    closeOnClick: options.closeOnClick !== undefined ? options.closeOnClick : config.closeOnClick,
    closeOnClickOverlay: options.closeOnClickOverlay !== undefined ? options.closeOnClickOverlay : config.closeOnClickOverlay,
    className: options.className || config.className,
    style: {
      ...config.style,
      ...typeStyle,
      ...(options.style || {})
    },
    ...options
  }
  
  return vantShowToast(toastOptions)
}

/**
 * Toast 工具对象
 */
const toast = {
  /**
   * 显示成功提示
   * @param {string|Object} message - 消息内容或配置对象
   * @param {Object} options - 额外配置选项
   * @returns {Function} 关闭Toast的函数
   */
  success(message, options = {}) {
    if (typeof message === 'object') {
      return showToast({ ...message, type: 'success' }, 'success', options)
    }
    return showToast(message, 'success', options)
  },
  
  /**
   * 显示失败提示
   * @param {string|Object} message - 消息内容或配置对象
   * @param {Object} options - 额外配置选项
   * @returns {Function} 关闭Toast的函数
   */
  fail(message, options = {}) {
    if (typeof message === 'object') {
      return showToast({ ...message, type: 'fail' }, 'fail', options)
    }
    return showToast(message, 'fail', options)
  },
  
  /**
   * 显示加载提示
   * @param {string|Object} message - 消息内容或配置对象
   * @param {Object} options - 额外配置选项
   * @returns {Function} 关闭Toast的函数
   */
  loading(message = '加载中...', options = {}) {
    if (typeof message === 'object') {
      return showToast({ ...message, type: 'loading' }, 'loading', { duration: 0, ...options })
    }
    return showToast(message, 'loading', { duration: 0, ...options })
  },
  
  /**
   * 显示文本提示
   * @param {string|Object} message - 消息内容或配置对象
   * @param {Object} options - 额外配置选项
   * @returns {Function} 关闭Toast的函数
   */
  text(message, options = {}) {
    if (typeof message === 'object') {
      return showToast({ ...message, type: 'text' }, 'text', options)
    }
    return showToast(message, 'text', options)
  },
  
  /**
   * 显示Toast（通用方法）
   * @param {string|Object} message - 消息内容或配置对象
   * @param {string} type - Toast类型
   * @param {Object} options - 额外配置选项
   * @returns {Function} 关闭Toast的函数
   */
  show(message, type = 'text', options = {}) {
    return showToast(message, type, options)
  },
  
  /**
   * 关闭Toast
   */
  close() {
    closeToast()
  },
  
  /**
   * 关闭所有Toast
   */
  closeAll() {
    closeToast(true)
  }
}

export default toast

