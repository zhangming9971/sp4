/**
 * 日志工具类
 * 统一管理日志输出，支持开发/生产环境区分
 */

import { APP_CONFIG } from '@/config'

/**
 * 日志级别
 */
const LogLevel = {
  DEBUG: 0,
  INFO: 1,
  WARN: 2,
  ERROR: 3,
  NONE: 4
}

/**
 * 当前日志级别（从环境变量读取）
 */
const getLogLevel = () => {
  if (!APP_CONFIG.enableConsole) {
    return LogLevel.NONE
  }
  
  const level = import.meta.env.VITE_LOG_LEVEL || 'INFO'
  switch (level.toUpperCase()) {
    case 'DEBUG':
      return LogLevel.DEBUG
    case 'INFO':
      return LogLevel.INFO
    case 'WARN':
      return LogLevel.WARN
    case 'ERROR':
      return LogLevel.ERROR
    default:
      return LogLevel.INFO
  }
}

const currentLogLevel = getLogLevel()

/**
 * 格式化日志消息
 */
const formatMessage = (level, message, ...args) => {
  const timestamp = new Date().toISOString()
  const prefix = `[${timestamp}] [${level}]`
  
  if (args.length > 0) {
    return [prefix, message, ...args]
  }
  return [prefix, message]
}

/**
 * Debug 日志
 */
export const debug = (...args) => {
  if (currentLogLevel <= LogLevel.DEBUG) {
    console.debug(...formatMessage('DEBUG', ...args))
  }
}

/**
 * Info 日志
 */
export const info = (...args) => {
  if (currentLogLevel <= LogLevel.INFO) {
    console.info(...formatMessage('INFO', ...args))
  }
}

/**
 * Warn 日志
 */
export const warn = (...args) => {
  if (currentLogLevel <= LogLevel.WARN) {
    console.warn(...formatMessage('WARN', ...args))
  }
}

/**
 * Error 日志
 */
export const error = (...args) => {
  if (currentLogLevel <= LogLevel.ERROR) {
    console.error(...formatMessage('ERROR', ...args))
  }
}

/**
 * 日志工具对象
 */
export const logger = {
  debug,
  info,
  warn,
  error
}

export default logger

