/**
 * H5配置API
 * 所有配置都从后端获取
 */

import request from '@/utils/request'
import { localStorage } from '@/utils/storage'
import { STORAGE_CONFIG } from '@/config'

/**
 * 获取完整配置（已登录用户返回合并配置）
 * @param {boolean} forceRefresh - 是否强制刷新（忽略缓存）
 * @returns {Promise}
 */
export function getFullConfig(forceRefresh = false) {
  // 如果不是强制刷新，先检查缓存
  if (!forceRefresh) {
    const cached = localStorage.get(STORAGE_CONFIG.configKey)
    if (cached) {
      return Promise.resolve(cached)
    }
  }
  
  return request({
    url: '/api/h5/config/full',
    method: 'get'
  }).then(res => {
    if (res.code === 200 && res.data) {
      // 缓存配置（使用配置的过期时间）
      localStorage.set(
        STORAGE_CONFIG.configKey,
        res.data,
        STORAGE_CONFIG.configExpire
      )
      return res.data
    }
    throw new Error(res.message || '获取配置失败')
  })
}

/**
 * 获取默认配置
 * @returns {Promise}
 */
export function getDefaultConfig() {
  return request({
    url: '/api/h5/config/default',
    method: 'get'
  }).then(res => {
    if (res.code === 200) {
      return res.data
    }
    throw new Error(res.message || '获取默认配置失败')
  })
}

/**
 * 获取基础配置
 * @returns {Promise}
 */
export function getBaseConfig() {
  return request({
    url: '/api/h5/config/base',
    method: 'get'
  }).then(res => {
    if (res.code === 200) {
      return res.data
    }
    throw new Error(res.message || '获取基础配置失败')
  })
}

/**
 * 获取Logo配置
 * @returns {Promise}
 */
export function getLogoConfig() {
  return request({
    url: '/api/h5/config/logo',
    method: 'get'
  }).then(res => {
    if (res.code === 200) {
      return res.data
    }
    throw new Error(res.message || '获取Logo配置失败')
  })
}

/**
 * 获取Banner配置
 * @returns {Promise}
 */
export function getBannerConfig() {
  return request({
    url: '/api/h5/config/banner',
    method: 'get'
  }).then(res => {
    if (res.code === 200) {
      return res.data
    }
    throw new Error(res.message || '获取Banner配置失败')
  })
}

/**
 * 获取首页金刚区配置
 * @returns {Promise}
 */
export function getHomeGridConfig() {
  return request({
    url: '/api/h5/config/home-grid',
    method: 'get'
  }).then(res => {
    if (res.code === 200) {
      return res.data
    }
    throw new Error(res.message || '获取首页金刚区配置失败')
  })
}

/**
 * 获取个人中心金刚区配置
 * @returns {Promise}
 */
export function getProfileGridConfig() {
  return request({
    url: '/api/h5/config/profile-grid',
    method: 'get'
  }).then(res => {
    if (res.code === 200) {
      return res.data
    }
    throw new Error(res.message || '获取个人中心金刚区配置失败')
  })
}

/**
 * 获取Tab配置（底部导航栏）
 * @returns {Promise}
 */
export function getTabConfig() {
  return request({
    url: '/api/h5/config/tab',
    method: 'get'
  }).then(res => {
    if (res.code === 200) {
      return res.data
    }
    throw new Error(res.message || '获取Tab配置失败')
  })
}

/**
 * 获取个人中心配置
 * @returns {Promise}
 */
export function getProfileConfig() {
  return request({
    url: '/api/h5/config/profile',
    method: 'get'
  }).then(res => {
    if (res.code === 200) {
      return res.data
    }
    throw new Error(res.message || '获取个人中心配置失败')
  })
}

/**
 * 获取系统设置菜单配置
 * @returns {Promise}
 */
export function getSystemMenuConfig() {
  return request({
    url: '/api/h5/config/system-menu',
    method: 'get'
  }).then(res => {
    if (res.code === 200) {
      return res.data
    }
    throw new Error(res.message || '获取系统设置菜单配置失败')
  })
}

/**
 * 获取系统配置
 * @returns {Promise}
 */
export function getSystemConfig() {
  return request({
    url: '/api/h5/config/system',
    method: 'get'
  }).then(res => {
    if (res.code === 200) {
      return res.data
    }
    throw new Error(res.message || '获取系统配置失败')
  })
}

/**
 * 获取登录配置（登录方式、验证方式等）
 * @returns {Promise}
 */
export function getLoginConfig() {
  return request({
    url: '/api/h5/config/login',
    method: 'get'
  }).then(res => {
    if (res.code === 200) {
      return res.data
    }
    throw new Error(res.message || '获取登录配置失败')
  })
}

/**
 * 获取注册配置（注册字段、验证方式等）
 * @returns {Promise}
 */
export function getRegisterConfig() {
  return request({
    url: '/api/h5/config/register',
    method: 'get'
  }).then(res => {
    if (res.code === 200) {
      return res.data
    }
    throw new Error(res.message || '获取注册配置失败')
  })
}

/**
 * 获取验证方式配置
 * @returns {Promise}
 */
export function getVerificationConfig() {
  return request({
    url: '/api/h5/config/verification',
    method: 'get'
  }).then(res => {
    if (res.code === 200) {
      return res.data
    }
    throw new Error(res.message || '获取验证方式配置失败')
  })
}

/**
 * 获取登录页面配置
 * @returns {Promise}
 */
export function getLoginPageConfig() {
  return request({
    url: '/api/h5/config/login-page',
    method: 'get'
  }).then(res => {
    if (res.code === 200) {
      return res.data
    }
    throw new Error(res.message || '获取登录页面配置失败')
  })
}

/**
 * 获取注册页面配置
 * @returns {Promise}
 */
export function getRegisterPageConfig() {
  return request({
    url: '/api/h5/config/register-page',
    method: 'get'
  }).then(res => {
    if (res.code === 200) {
      return res.data
    }
    throw new Error(res.message || '获取注册页面配置失败')
  })
}

/**
 * 获取主题配置
 * @returns {Promise}
 */
export function getThemeConfig() {
  return request({
    url: '/api/h5/config/theme',
    method: 'get'
  }).then(res => {
    if (res.code === 200) {
      return res.data
    }
    throw new Error(res.message || '获取主题配置失败')
  })
}

/**
 * 获取Toast配置
 * @returns {Promise}
 */
export function getToastConfig() {
  return request({
    url: '/api/h5/config/toast',
    method: 'get'
  }).then(res => {
    if (res.code === 200) {
      return res.data
    }
    throw new Error(res.message || '获取Toast配置失败')
  })
}

/**
 * 获取Dialog配置
 * @returns {Promise}
 */
export function getDialogConfig() {
  return request({
    url: '/api/h5/config/dialog',
    method: 'get'
  }).then(res => {
    if (res.code === 200) {
      return res.data
    }
    throw new Error(res.message || '获取Dialog配置失败')
  })
}

/**
 * 获取Search配置
 * @returns {Promise}
 */
export function getSearchConfig() {
  return request({
    url: '/api/h5/config/search',
    method: 'get'
  }).then(res => {
    if (res.code === 200) {
      return res.data
    }
    throw new Error(res.message || '获取Search配置失败')
  })
}

/**
 * 获取Button配置
 * @returns {Promise}
 */
export function getButtonConfig() {
  return request({
    url: '/api/h5/config/button',
    method: 'get'
  }).then(res => {
    if (res.code === 200) {
      return res.data
    }
    throw new Error(res.message || '获取Button配置失败')
  })
}

/**
 * 获取协议配置
 * @returns {Promise}
 */
export function getAgreementConfig() {
  return request({
    url: '/api/h5/config/agreement',
    method: 'get'
  }).then(res => {
    if (res.code === 200) {
      return res.data
    }
    throw new Error(res.message || '获取协议配置失败')
  })
}

/**
 * 清除配置缓存
 */
export function clearConfigCache() {
  localStorage.remove(STORAGE_CONFIG.configKey)
}

