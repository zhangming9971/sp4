/**
 * 错误处理工具函数
 */

import logger from './logger'

/**
 * 错误码映射
 */
export const ERROR_CODES = {
  // 网络错误
  NETWORK_ERROR: 'NETWORK_ERROR',
  TIMEOUT: 'TIMEOUT',
  // HTTP错误
  BAD_REQUEST: 400,
  UNAUTHORIZED: 401,
  FORBIDDEN: 403,
  NOT_FOUND: 404,
  INTERNAL_SERVER_ERROR: 500,
  BAD_GATEWAY: 502,
  SERVICE_UNAVAILABLE: 503,
  GATEWAY_TIMEOUT: 504
}

/**
 * 错误信息映射
 */
export const ERROR_MESSAGES = {
  [ERROR_CODES.NETWORK_ERROR]: '网络连接失败，请检查您的网络设置',
  [ERROR_CODES.TIMEOUT]: '请求超时，请稍后重试',
  [ERROR_CODES.BAD_REQUEST]: '请求参数错误',
  [ERROR_CODES.UNAUTHORIZED]: '未授权，请重新登录',
  [ERROR_CODES.FORBIDDEN]: '没有权限访问',
  [ERROR_CODES.NOT_FOUND]: '请求的资源不存在',
  [ERROR_CODES.INTERNAL_SERVER_ERROR]: '服务器内部错误',
  [ERROR_CODES.BAD_GATEWAY]: '网关错误',
  [ERROR_CODES.SERVICE_UNAVAILABLE]: '服务暂不可用',
  [ERROR_CODES.GATEWAY_TIMEOUT]: '网关超时'
}

/**
 * 获取错误信息
 * @param {Error|number|string} error - 错误对象、错误码或错误消息
 * @returns {string} 错误信息
 */
export function getErrorMessage(error) {
  if (!error) {
    return '未知错误'
  }

  // 如果是字符串，直接返回
  if (typeof error === 'string') {
    return error
  }

  // 如果是数字（HTTP状态码）
  if (typeof error === 'number') {
    return ERROR_MESSAGES[error] || `错误码: ${error}`
  }

  // 如果是Error对象
  if (error instanceof Error) {
    // 优先使用error.message
    if (error.message) {
      return error.message
    }
    
    // 检查是否有response
    if (error.response) {
      const status = error.response.status
      const message = error.response.data?.message || ERROR_MESSAGES[status]
      return message || `HTTP错误: ${status}`
    }

    // 检查是否是网络错误
    if (error.code === 'ECONNABORTED' || error.message?.includes('timeout')) {
      return ERROR_MESSAGES[ERROR_CODES.TIMEOUT]
    }

    if (error.message?.includes('Network Error') || error.message?.includes('网络')) {
      return ERROR_MESSAGES[ERROR_CODES.NETWORK_ERROR]
    }
  }

  // 默认错误信息
  return '操作失败，请稍后重试'
}

/**
 * 获取错误码
 * @param {Error} error - 错误对象
 * @returns {string|number} 错误码
 */
export function getErrorCode(error) {
  if (!error) {
    return 'UNKNOWN_ERROR'
  }

  if (error.response) {
    return error.response.status
  }

  if (error.code === 'ECONNABORTED' || error.message?.includes('timeout')) {
    return ERROR_CODES.TIMEOUT
  }

  if (error.message?.includes('Network Error') || error.message?.includes('网络')) {
    return ERROR_CODES.NETWORK_ERROR
  }

  return 'UNKNOWN_ERROR'
}

/**
 * 判断是否是网络错误
 * @param {Error} error - 错误对象
 * @returns {boolean}
 */
export function isNetworkError(error) {
  const code = getErrorCode(error)
  return code === ERROR_CODES.NETWORK_ERROR || code === ERROR_CODES.TIMEOUT
}

/**
 * 判断是否是服务器错误
 * @param {Error} error - 错误对象
 * @returns {boolean}
 */
export function isServerError(error) {
  const code = getErrorCode(error)
  return code >= 500 && code < 600
}

/**
 * 判断是否是客户端错误
 * @param {Error} error - 错误对象
 * @returns {boolean}
 */
export function isClientError(error) {
  const code = getErrorCode(error)
  return code >= 400 && code < 500
}

/**
 * 错误上报（可选）
 * @param {Error} error - 错误对象
 * @param {Object} context - 错误上下文
 */
export function reportError(error, context = {}) {
  // 这里可以集成错误上报服务，如Sentry、Bugsnag等
  const errorInfo = {
    error,
    context,
    message: getErrorMessage(error),
    code: getErrorCode(error),
    timestamp: new Date().toISOString()
  }
  
  logger.error('Error reported:', errorInfo)
  
  // 生产环境可以上报到错误监控服务
  if (import.meta.env.MODE === 'production' && import.meta.env.VITE_ENABLE_ANALYTICS === 'true') {
    // 集成错误上报服务（如Sentry）
    // 使用示例：
    // import * as Sentry from '@sentry/vue'
    // Sentry.captureException(error, { extra: context })
    // 
    // 或者使用其他错误监控服务：
    // - LogRocket
    // - Bugsnag
    // - Rollbar
    // 根据项目需要选择合适的服务并集成
  }
}

