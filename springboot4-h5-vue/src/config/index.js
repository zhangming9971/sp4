/**
 * H5项目配置文件
 * 从环境变量读取配置，提供默认值作为后备
 */

// API 配置（从环境变量读取，提供默认值）
export const API_CONFIG = {
  // 获取当前环境的 API 地址（优先使用环境变量）
  getBaseURL: () => {
    const mode = import.meta.env.MODE
    
    // 开发环境：使用相对路径，通过 Vite 代理解决跨域问题
    if (mode === 'development') {
      // 开发环境使用相对路径，Vite 会自动代理到后端
      return ''
    }
    
    // 生产环境：使用环境变量或默认值
    if (import.meta.env.VITE_API_BASE_URL) {
      return import.meta.env.VITE_API_BASE_URL
    }
    // 生产环境默认地址
    return 'http://localhost:8080'
  },
  // 获取超时时间（从环境变量读取，默认 30 秒）
  getTimeout: () => {
    const timeout = import.meta.env.VITE_API_TIMEOUT
    return timeout ? parseInt(timeout, 10) : 30000
  },
  // 获取重试次数（从环境变量读取，默认 0）
  getRetryCount: () => {
    const count = import.meta.env.VITE_API_RETRY_COUNT
    return count ? parseInt(count, 10) : 0
  },
  // 获取重试延迟（从环境变量读取，默认 1000 毫秒）
  getRetryDelay: () => {
    const delay = import.meta.env.VITE_API_RETRY_DELAY
    return delay ? parseInt(delay, 10) : 1000
  }
}

// 路由配置
export const ROUTER_CONFIG = {
  // 路由模式：hash 或 history（H5推荐使用hash）
  mode: 'hash',
  // 基础路径
  base: '/',
  // 默认跳转路径
  defaultPath: '/home',
  // 登录页路径
  loginPath: '/auth/login',
  // 404 页面路径
  notFoundPath: '/404'
}

// 存储配置
export const STORAGE_CONFIG = {
  // Token 存储键名
  tokenKey: 'h5_token',
  // 刷新 Token 存储键名
  refreshTokenKey: 'h5_refreshToken',
  // 用户信息存储键名
  userInfoKey: 'h5_userInfo',
  // 配置信息存储键名
  configKey: 'h5_config',
  // 配置过期时间（秒）
  configExpire: 3600, // 1小时
  // 存储前缀
  prefix: 'h5_',
  // 存储类型：localStorage 或 sessionStorage
  type: 'localStorage'
}

// 应用配置（从环境变量读取）
export const APP_CONFIG = {
  // 应用标题
  title: import.meta.env.VITE_APP_TITLE || 'H5应用',
  // 应用版本
  version: import.meta.env.VITE_APP_VERSION || '1.0.0',
  // 应用描述
  description: import.meta.env.VITE_APP_DESCRIPTION || '基于Vue3的H5应用',
  // 应用Logo URL
  logo: import.meta.env.VITE_APP_LOGO || '',
  // 是否启用Mock数据
  enableMock: import.meta.env.VITE_ENABLE_MOCK === 'true',
  // 是否启用调试模式
  debug: import.meta.env.VITE_ENABLE_DEBUG === 'true' || import.meta.env.MODE === 'development',
  // 是否启用控制台日志
  enableConsole: import.meta.env.VITE_ENABLE_CONSOLE === 'true' || import.meta.env.MODE === 'development',
  // 是否启用数据分析
  enableAnalytics: import.meta.env.VITE_ENABLE_ANALYTICS === 'true'
}

// 缓存配置（从环境变量读取）
export const CACHE_CONFIG = {
  // 是否启用缓存
  enabled: import.meta.env.VITE_CACHE_ENABLED !== 'false',
  // 缓存过期时间（秒）
  expire: import.meta.env.VITE_CACHE_EXPIRE ? parseInt(import.meta.env.VITE_CACHE_EXPIRE, 10) : 3600,
  // 缓存最大大小（MB）
  maxSize: import.meta.env.VITE_CACHE_MAX_SIZE ? parseInt(import.meta.env.VITE_CACHE_MAX_SIZE, 10) : 10
}

// 国际化配置（从环境变量读取）
export const I18N_CONFIG = {
  // 默认语言
  defaultLocale: import.meta.env.VITE_DEFAULT_LOCALE || 'zh-CN',
  // 支持的语言列表
  supportedLocales: (import.meta.env.VITE_SUPPORTED_LOCALES || 'zh-CN,en-US').split(',')
}

// 导出所有配置
export default {
  api: API_CONFIG,
  router: ROUTER_CONFIG,
  storage: STORAGE_CONFIG,
  app: APP_CONFIG,
  cache: CACHE_CONFIG,
  i18n: I18N_CONFIG
}

