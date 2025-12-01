/**
 * 系统配置文件
 * 从环境变量读取配置，提供默认值作为后备
 * 环境变量配置请参考项目根目录的 .env.development 和 .env.production 文件
 */

// 系统基本信息（从环境变量读取，提供默认值）
export const SYSTEM_CONFIG = {
  // 系统名称
  name: import.meta.env.VITE_SYSTEM_NAME || 'SpringBoot4 后台管理系统',
  // 系统简称
  shortName: import.meta.env.VITE_SYSTEM_SHORT_NAME || 'SpringBoot4',
  // 系统版本
  version: import.meta.env.VITE_SYSTEM_VERSION || '1.0.0',
  // 系统描述
  description: import.meta.env.VITE_SYSTEM_DESCRIPTION || '基于 Spring Boot 4.0 和 Vue 3 的后台管理系统',
  // 系统关键词
  keywords: import.meta.env.VITE_SYSTEM_KEYWORDS || 'SpringBoot4,后台管理系统,Vue3,Element Plus',
  // 系统作者
  author: import.meta.env.VITE_SYSTEM_AUTHOR || 'SpringBoot4 Team',
  // 系统版权信息
  copyright: import.meta.env.VITE_SYSTEM_COPYRIGHT || '© 2024 SpringBoot4. All rights reserved.'
}

// Meta 信息配置
export const META_CONFIG = {
  // 页面标题
  title: SYSTEM_CONFIG.name,
  // 页面描述
  description: SYSTEM_CONFIG.description,
  // 页面关键词
  keywords: SYSTEM_CONFIG.keywords,
  // 作者
  author: SYSTEM_CONFIG.author,
  // 视口配置
  viewport: 'width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no',
  // 字符编码
  charset: 'UTF-8',
  // 语言
  lang: 'zh-CN',
  // 主题色（用于移动端浏览器）
  themeColor: '#409EFF',
  // 移动端状态栏样式（iOS Safari）
  appleMobileWebAppCapable: 'yes',
  appleMobileWebAppStatusBarStyle: 'black-translucent',
  // 移动端全屏模式
  mobileWebAppCapable: 'yes',
  // 搜索引擎索引
  robots: 'index,follow',
  // 页面刷新间隔（秒，0表示不刷新）
  refresh: 0
}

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
  }
}

// 路由配置
export const ROUTER_CONFIG = {
  // 路由模式：hash 或 history
  mode: 'hash',
  // 基础路径
  base: '/',
  // 默认跳转路径
  defaultPath: '/dashboard',
  // 登录页路径
  loginPath: '/login',
  // 404 页面路径
  notFoundPath: '/404'
}

// 存储配置
export const STORAGE_CONFIG = {
  // Token 存储键名
  tokenKey: 'token',
  // 刷新 Token 存储键名
  refreshTokenKey: 'refreshToken',
  // 用户信息存储键名
  userInfoKey: 'userInfo',
  // 存储前缀
  prefix: 'springboot4_',
  // 存储类型：localStorage 或 sessionStorage
  type: 'localStorage'
}

// 分页配置
export const PAGINATION_CONFIG = {
  // 默认页码
  defaultPage: 1,
  // 默认每页条数
  defaultPageSize: 10,
  // 每页条数选项
  pageSizeOptions: [10, 20, 50, 100],
  // 是否显示每页条数选择器
  showSizeChanger: true,
  // 是否显示快速跳转
  showQuickJumper: true,
  // 是否显示总数
  showTotal: true
}

// 上传配置
export const UPLOAD_CONFIG = {
  // 上传接口地址
  action: '/admin/upload',
  // 最大文件大小（字节）
  maxSize: 10 * 1024 * 1024, // 10MB
  // 允许的文件类型
  accept: '.jpg,.jpeg,.png,.gif,.pdf,.doc,.docx,.xls,.xlsx',
  // 是否支持多文件上传
  multiple: false,
  // 是否显示文件列表
  showFileList: true
}

// 导出所有配置
export default {
  system: SYSTEM_CONFIG,
  meta: META_CONFIG,
  api: API_CONFIG,
  router: ROUTER_CONFIG,
  storage: STORAGE_CONFIG,
  pagination: PAGINATION_CONFIG,
  upload: UPLOAD_CONFIG
}

