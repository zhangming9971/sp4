/**
 * 用户信息状态管理（Pinia Store）
 * 管理用户信息、用户信息更新等
 */

import { defineStore } from 'pinia'
import { getCurrentUser, updateUserInfo } from '@/api/user'
import { sessionStorage } from '@/utils/storage'
import { STORAGE_CONFIG } from '@/config'
import logger from '@/utils/logger'

export const useUserStore = defineStore('user', {
  state: () => ({
    userInfo: null
  }),

  getters: {
    userId: (state) => state.userInfo?.userId || null,
    username: (state) => state.userInfo?.username || '',
    nickname: (state) => state.userInfo?.nickname || '',
    avatar: (state) => state.userInfo?.avatar || '',
    email: (state) => state.userInfo?.email || '',
    phone: (state) => state.userInfo?.phone || '',
    hasUserInfo: (state) => !!state.userInfo
  },

  actions: {
    /**
     * 获取用户信息
     * @returns {Promise}
     */
    async fetchUserInfo() {
      try {
        const res = await getCurrentUser()
        if (res && res.code === 200 && res.data) {
          this.userInfo = res.data
          // 缓存到sessionStorage
          sessionStorage.set(STORAGE_CONFIG.userInfoKey, this.userInfo)
          return Promise.resolve(res)
        } else {
          throw new Error(res?.message || '获取用户信息失败')
        }
      } catch (error) {
        logger.error('获取用户信息错误:', error)
        return Promise.reject(error)
      }
    },

    /**
     * 更新用户信息
     * @param {Object} data - 用户信息
     * @returns {Promise}
     */
    async updateUserInfo(data) {
      try {
        const res = await updateUserInfo(data)
        if (res && res.code === 200 && res.data) {
          // 合并更新后的用户信息
          this.userInfo = {
            ...this.userInfo,
            ...res.data
          }
          // 更新缓存
          sessionStorage.set(STORAGE_CONFIG.userInfoKey, this.userInfo)
          return Promise.resolve(res)
        } else {
          throw new Error(res?.message || '更新用户信息失败')
        }
      } catch (error) {
        logger.error('更新用户信息错误:', error)
        return Promise.reject(error)
      }
    },

    /**
     * 设置用户信息（用于外部设置，如登录后设置）
     * @param {Object} userInfo - 用户信息
     */
    setUserInfo(userInfo) {
      this.userInfo = userInfo
      if (userInfo) {
        sessionStorage.set(STORAGE_CONFIG.userInfoKey, this.userInfo)
      }
    },

    /**
     * 初始化用户信息（从sessionStorage恢复）
     */
    initUserInfo() {
      const userInfo = sessionStorage.get(STORAGE_CONFIG.userInfoKey)
      if (userInfo) {
        this.userInfo = userInfo
      }
    },

    /**
     * 清除用户信息
     */
    clearUserInfo() {
      this.userInfo = null
      sessionStorage.remove(STORAGE_CONFIG.userInfoKey)
    }
  }
})

