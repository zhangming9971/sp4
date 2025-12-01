/**
 * URL处理工具函数
 */

import logger from './logger'

/**
 * 解析URL参数
 * @param {string} url - URL字符串（可选，默认使用当前页面URL）
 * @returns {Object} 参数对象
 */
export function parseUrlParams(url = window.location.href) {
  const params = {}
  const urlObj = new URL(url)
  
  urlObj.searchParams.forEach((value, key) => {
    params[key] = value
  })
  
  return params
}

/**
 * 构建URL参数字符串
 * @param {Object} params - 参数对象
 * @returns {string} URL参数字符串
 */
export function buildUrlParams(params) {
  const searchParams = new URLSearchParams()
  
  Object.keys(params).forEach((key) => {
    if (params[key] !== null && params[key] !== undefined) {
      searchParams.append(key, String(params[key]))
    }
  })
  
  return searchParams.toString()
}

/**
 * 获取URL参数值
 * @param {string} name - 参数名
 * @param {string} url - URL字符串（可选，默认使用当前页面URL）
 * @returns {string|null} 参数值
 */
export function getUrlParam(name, url = window.location.href) {
  const params = parseUrlParams(url)
  return params[name] || null
}

/**
 * URL编码
 * @param {string} str - 要编码的字符串
 * @returns {string} 编码后的字符串
 */
export function encodeUrl(str) {
  return encodeURIComponent(str)
}

/**
 * URL解码
 * @param {string} str - 要解码的字符串
 * @returns {string} 解码后的字符串
 */
export function decodeUrl(str) {
  try {
    return decodeURIComponent(str)
  } catch (error) {
    logger.error('URL解码失败:', error)
    return str
  }
}

/**
 * 合并URL和参数
 * @param {string} baseUrl - 基础URL
 * @param {Object} params - 参数对象
 * @returns {string} 完整的URL
 */
export function mergeUrl(baseUrl, params = {}) {
  const url = new URL(baseUrl)
  Object.keys(params).forEach((key) => {
    if (params[key] !== null && params[key] !== undefined) {
      url.searchParams.set(key, String(params[key]))
    }
  })
  return url.toString()
}

