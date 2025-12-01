/**
 * 认证状态管理（Pinia Store）
 * 管理Token、登录状态、自动刷新等
 */

import { defineStore } from 'pinia'
import { login, logout, refreshToken as refreshTokenApi } from '@/api/auth'
import { tokenStorage } from '@/utils/storage'
import { STORAGE_CONFIG } from '@/config'
import router from '@/router'
import logger from '@/utils/logger'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: tokenStorage.getToken() || '',
    refreshToken: tokenStorage.getToken('refreshToken') || '',
    isLoggedIn: false
  }),

  getters: {
    hasToken: (state) => !!state.token
  },

  actions: {
    /**
     * 登录
     * @param {Object} loginForm - 登录表单数据
     * @param {string} loginForm.account - 账号（用户名/邮箱/手机号）
     * @param {string} loginForm.password - 密码
     * @returns {Promise}
     */
    async login(loginForm) {
      try {
        const res = await login(loginForm)
        
        if (res && res.code === 200 && res.data) {
          this.token = res.data.token
          this.refreshToken = res.data.refreshToken
          this.isLoggedIn = true
          
          // 保存到 localStorage（使用便捷方法）
          tokenStorage.setToken(this.token)
          if (this.refreshToken) {
            tokenStorage.setToken(this.refreshToken, null, 'refreshToken')
          }
          
          return Promise.resolve(res)
        } else {
          const errorMsg = res?.message || '登录失败，请检查账号和密码'
          return Promise.reject(new Error(errorMsg))
        }
      } catch (error) {
        logger.error('登录错误:', error)
        return Promise.reject(error)
      }
    },

    /**
     * 登出
     */
    async logout() {
      try {
        // 如果有token，调用后端登出接口
        if (this.token) {
          await logout()
        }
      } catch (error) {
        logger.error('登出失败:', error)
      } finally {
        // 清除状态
        this.token = ''
        this.refreshToken = ''
        this.isLoggedIn = false
        
        // 清除 localStorage（使用便捷方法）
        tokenStorage.removeToken('token')
        tokenStorage.removeToken('refreshToken')
        
        // 跳转到登录页
        router.push('/auth/login')
      }
    },

    /**
     * 刷新Token
     * @returns {Promise}
     */
    async refreshToken() {
      try {
        if (!this.refreshToken) {
          throw new Error('没有刷新Token')
        }

        const res = await refreshTokenApi({
          refreshToken: this.refreshToken
        })

        if (res && res.code === 200 && res.data) {
          this.token = res.data.token
          this.refreshToken = res.data.refreshToken || this.refreshToken
          
          // 更新 localStorage（使用便捷方法）
          tokenStorage.setToken(this.token, null, 'token')
          if (res.data.refreshToken) {
            tokenStorage.setToken(this.refreshToken, null, 'refreshToken')
          }
          
          return Promise.resolve(res)
        } else {
          throw new Error(res?.message || '刷新Token失败')
        }
      } catch (error) {
        logger.error('刷新Token错误:', error)
        // 刷新失败，清除登录状态
        await this.logout()
        return Promise.reject(error)
      }
    },

    /**
     * 初始化认证状态（从localStorage恢复）
     */
    initAuth() {
      const token = tokenStorage.getToken()
      const refreshToken = tokenStorage.getToken('refreshToken')
      
      if (token) {
        this.token = token
        this.refreshToken = refreshToken || ''
        this.isLoggedIn = true
      }
    },

    /**
     * 设置Token（用于外部设置，如注册后自动登录）
     * @param {string} token - Token
     * @param {string} refreshToken - 刷新Token
     */
    setToken(token, refreshToken) {
      this.token = token
      this.refreshToken = refreshToken || ''
      this.isLoggedIn = !!token
      
      tokenStorage.setToken(this.token, null, 'token')
      if (refreshToken) {
        tokenStorage.setToken(this.refreshToken, null, 'refreshToken')
      }
    }
  }
})

