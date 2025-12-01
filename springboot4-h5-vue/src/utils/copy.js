/**
 * 剪贴板操作工具函数
 */

import logger from './logger'

/**
 * 复制文本到剪贴板
 * @param {string} text - 要复制的文本
 * @returns {Promise<boolean>} 是否复制成功
 */
export async function copyToClipboard(text) {
  if (!text) {
    return false
  }

  try {
    // 优先使用 Clipboard API
    if (navigator.clipboard && navigator.clipboard.writeText) {
      await navigator.clipboard.writeText(text)
      return true
    }

    // 降级方案：使用 document.execCommand
    const textArea = document.createElement('textarea')
    textArea.value = text
    textArea.style.position = 'fixed'
    textArea.style.left = '-999999px'
    textArea.style.top = '-999999px'
    document.body.appendChild(textArea)
    textArea.focus()
    textArea.select()

    try {
      const successful = document.execCommand('copy')
      document.body.removeChild(textArea)
      return successful
    } catch (err) {
      document.body.removeChild(textArea)
      return false
    }
  } catch (error) {
    logger.error('复制失败:', error)
    return false
  }
}

/**
 * 从剪贴板读取文本
 * @returns {Promise<string>} 剪贴板文本
 */
export async function readFromClipboard() {
  try {
    // 优先使用 Clipboard API
    if (navigator.clipboard && navigator.clipboard.readText) {
      return await navigator.clipboard.readText()
    }

    // 降级方案：使用 document.execCommand
    const textArea = document.createElement('textarea')
    textArea.style.position = 'fixed'
    textArea.style.left = '-999999px'
    textArea.style.top = '-999999px'
    document.body.appendChild(textArea)
    textArea.focus()

    try {
      const successful = document.execCommand('paste')
      const text = textArea.value
      document.body.removeChild(textArea)
      return successful ? text : ''
    } catch (err) {
      document.body.removeChild(textArea)
      return ''
    }
  } catch (error) {
    logger.error('读取剪贴板失败:', error)
    return ''
  }
}

