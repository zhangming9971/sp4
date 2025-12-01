/**
 * 认证相关的组合式函数
 */

import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useUserStore } from '@/stores/user'
import toast from '@/utils/toast'
import logger from '@/utils/logger'

export function useAuth() {
  const router = useRouter()
  const authStore = useAuthStore()
  const userStore = useUserStore()

  /**
   * 是否已登录
   */
  const isLoggedIn = computed(() => authStore.isLoggedIn)

  /**
   * 登录
   * @param {Object} loginForm - 登录表单
   * @returns {Promise}
   */
  const login = async (loginForm) => {
    const res = await authStore.login(loginForm)
    
    if (res && res.code === 200) {
      // 登录成功，获取用户信息
      try {
        await userStore.fetchUserInfo()
        if (res.data && res.data.userInfo) {
          userStore.setUserInfo(res.data.userInfo)
        }
      } catch (error) {
        logger.warn('获取用户信息失败:', error)
      }

      toast.success('登录成功')

      return Promise.resolve(res)
    } else {
      const error = new Error(res?.message || '登录失败')
      toast.fail(error.message || '登录失败，请检查账号和密码')
      return Promise.reject(error)
    }
  }

  /**
   * 登出
   */
  const logout = async () => {
    try {
      await authStore.logout()
      userStore.clearUserInfo()
      router.push('/auth/login')
    } catch (error) {
      logger.error('登出错误:', error)
    }
  }

  /**
   * 检查登录状态，未登录则跳转到登录页
   * @param {string} redirect - 登录后跳转的路径
   * @returns {boolean} 是否已登录
   */
  const checkLogin = (redirect) => {
    if (!isLoggedIn.value) {
      router.push({
        path: '/auth/login',
        query: redirect ? { redirect } : {}
      })
      return false
    }
    return true
  }

  return {
    isLoggedIn,
    login,
    logout,
    checkLogin
  }
}

