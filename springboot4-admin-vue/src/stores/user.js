import { defineStore } from 'pinia'
import { login, logout, getCurrentUser, getUserPermissions } from '@/api/auth'
import router from '@/router'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    refreshToken: localStorage.getItem('refreshToken') || '',
    userInfo: null
  }),

  getters: {
    isLoggedIn: (state) => !!state.token,
    username: (state) => state.userInfo?.username || '',
    userId: (state) => state.userInfo?.userId || null
  },

  actions: {
    // 登录
    async login(loginForm) {
      try {
        const res = await login(loginForm)
        console.log('登录响应:', res)
        
        if (res && res.code === 200 && res.data) {
          this.token = res.data.token
          this.refreshToken = res.data.refreshToken
          this.userInfo = {
            userId: res.data.userId,
            username: res.data.username,
            nickname: res.data.nickname,
            avatar: res.data.avatar,
            roles: [],
            permissions: [],
            menus: []
          }
          
          // 保存到 localStorage
          localStorage.setItem('token', this.token)
          localStorage.setItem('refreshToken', this.refreshToken)
          localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
          
          // 登录成功后，获取用户角色和权限
          try {
            await this.fetchUserPermissions()
          } catch (error) {
            console.warn('获取用户权限失败:', error)
            // 权限获取失败不影响登录，使用空数组
          }
          
          return Promise.resolve(res)
        } else {
          // 登录失败，但没有抛出异常
          const errorMsg = res?.message || '登录失败，请检查用户名和密码'
          return Promise.reject(new Error(errorMsg))
        }
      } catch (error) {
        console.error('登录错误:', error)
        return Promise.reject(error)
      }
    },
    
    // 获取用户角色和权限
    async fetchUserPermissions() {
      try {
        const res = await getUserPermissions()
        if (res && res.code === 200 && res.data) {
          if (this.userInfo) {
            this.userInfo.roles = res.data.roles || []
            this.userInfo.permissions = res.data.permissions || []
            this.userInfo.menus = res.data.menus || []
            localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
            
            // 触发菜单更新事件，通知路由系统更新动态路由
            window.dispatchEvent(new CustomEvent('menus-updated', { 
              detail: { menus: this.userInfo.menus } 
            }))
          }
          return Promise.resolve(res)
        }
      } catch (error) {
        console.error('获取用户权限错误:', error)
        return Promise.reject(error)
      }
    },

    // 登出
    async logout() {
      try {
        await logout()
      } catch (error) {
        console.error('登出失败:', error)
      } finally {
        // 清除状态
        this.token = ''
        this.refreshToken = ''
        this.userInfo = null
        
        // 清除 localStorage
        localStorage.removeItem('token')
        localStorage.removeItem('refreshToken')
        localStorage.removeItem('userInfo')
        
        // 跳转到登录页
        router.push('/login')
      }
    },

    // 获取用户信息
    async fetchUserInfo() {
      try {
        const res = await getCurrentUser()
        if (res.code === 200 && res.data) {
          this.userInfo = {
            userId: res.data.userId,
            username: res.data.username,
            roles: [],
            permissions: [],
            menus: []
          }
          localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
          return Promise.resolve(res)
        }
      } catch (error) {
        return Promise.reject(error)
      }
    },

    // 初始化用户信息（从 localStorage 恢复）
    initUserInfo() {
      const userInfoStr = localStorage.getItem('userInfo')
      if (userInfoStr) {
        try {
          this.userInfo = JSON.parse(userInfoStr)
        } catch (error) {
          console.error('解析用户信息失败:', error)
          this.userInfo = null
        }
      }
    },
    
    // 检查并刷新用户权限（用于页面刷新后重新获取权限）
    async checkAndRefreshPermissions() {
      // 如果已登录但没有权限信息，尝试获取
      if (this.isLoggedIn && this.userInfo && (!this.userInfo.roles || this.userInfo.roles.length === 0)) {
        try {
          await this.fetchUserPermissions()
        } catch (error) {
          console.warn('刷新用户权限失败:', error)
          // 如果获取权限失败，可能是 token 过期，清除登录状态
          if (error.response && (error.response.status === 401 || error.response.status === 403)) {
            this.logout()
          }
        }
      }
    }
  }
})

