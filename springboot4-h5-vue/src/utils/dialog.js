/**
 * Dialog 工具类
 * 封装 Vant 的 showDialog 方法，支持从后端配置获取样式
 * 提供统一的 API：dialog.alert(), dialog.confirm(), dialog.show()
 */

import { showDialog as vantShowDialog, showConfirmDialog as vantShowConfirmDialog } from 'vant'
import { getActivePinia } from 'pinia'
import { useConfigStore } from '@/stores/config'
import i18n from '@/i18n'

/**
 * 获取 Dialog 配置
 * @returns {Object} Dialog配置对象
 */
function getDialogConfig() {
  // 默认配置
  const defaultConfig = {
    title: '提示',
    message: '',
    theme: 'round-button', // 主题：round-button, default
    width: '320px',
    className: '',
    showConfirmButton: true,
    showCancelButton: false,
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    confirmButtonColor: '#1989fa',
    cancelButtonColor: '#000',
    allowHtml: false,
    lockScroll: true,
    closeOnPopstate: true,
    closeOnClickOverlay: false,
    // 样式配置
    style: {
      borderRadius: '8px'
    }
  }

  try {
    const pinia = getActivePinia()
    if (pinia) {
      const configStore = useConfigStore()
      const dialogConfig = configStore.dialogConfig
      
      // 合并配置
      if (dialogConfig) {
        return {
          ...defaultConfig,
          ...dialogConfig,
          style: {
            ...defaultConfig.style,
            ...(dialogConfig.style || {})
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
 * 翻译文本（如果是国际化key）
 * @param {string} text - 文本或国际化key
 * @returns {string} 翻译后的文本
 */
function translateText(text) {
  if (typeof text === 'string' && text.startsWith('$t:')) {
    const key = text.replace('$t:', '')
    return i18n.global.t(key)
  }
  return text
}

/**
 * 显示 Dialog
 * @param {Object} options - Dialog配置选项
 * @returns {Promise} Promise对象，resolve表示确认，reject表示取消
 */
function showDialog(options = {}) {
  const config = getDialogConfig()
  
  const dialogOptions = {
    ...config,
    ...options,
    title: translateText(options.title || config.title),
    message: translateText(options.message || config.message),
    confirmButtonText: translateText(options.confirmButtonText || config.confirmButtonText),
    cancelButtonText: translateText(options.cancelButtonText || config.cancelButtonText),
    style: {
      ...config.style,
      ...(options.style || {})
    }
  }
  
  return vantShowDialog(dialogOptions)
}

/**
 * 显示确认对话框
 * @param {Object} options - Dialog配置选项
 * @returns {Promise} Promise对象，resolve表示确认，reject表示取消
 */
function showConfirmDialog(options = {}) {
  const config = getDialogConfig()
  
  const dialogOptions = {
    ...config,
    ...options,
    showCancelButton: true,
    title: translateText(options.title || config.title),
    message: translateText(options.message || config.message),
    confirmButtonText: translateText(options.confirmButtonText || config.confirmButtonText),
    cancelButtonText: translateText(options.cancelButtonText || config.cancelButtonText),
    style: {
      ...config.style,
      ...(options.style || {})
    }
  }
  
  return vantShowConfirmDialog(dialogOptions)
}

/**
 * Dialog 工具对象
 */
const dialog = {
  /**
   * 显示提示对话框（只有确认按钮）
   * @param {string|Object} message - 消息内容或配置对象
   * @param {string} title - 标题（可选）
   * @param {Object} options - 额外配置选项
   * @returns {Promise} Promise对象，resolve表示确认
   */
  alert(message, title = '提示', options = {}) {
    if (typeof message === 'object') {
      return showDialog({
        ...message,
        showCancelButton: false
      })
    }
    
    return showDialog({
      title: translateText(title),
      message: translateText(message),
      showCancelButton: false,
      ...options
    })
  },
  
  /**
   * 显示确认对话框（有确认和取消按钮）
   * @param {string|Object} message - 消息内容或配置对象
   * @param {string} title - 标题（可选）
   * @param {Object} options - 额外配置选项
   * @returns {Promise} Promise对象，resolve表示确认，reject表示取消
   */
  confirm(message, title = '提示', options = {}) {
    if (typeof message === 'object') {
      return showConfirmDialog(message)
    }
    
    return showConfirmDialog({
      title: translateText(title),
      message: translateText(message),
      ...options
    })
  },
  
  /**
   * 显示对话框（通用方法）
   * @param {Object} options - Dialog配置选项
   * @returns {Promise} Promise对象，resolve表示确认，reject表示取消
   */
  show(options) {
    return showDialog(options)
  }
}

export default dialog

