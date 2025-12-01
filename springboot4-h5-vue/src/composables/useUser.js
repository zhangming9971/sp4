/**
 * 用户相关的组合式函数
 */

import { computed } from 'vue'
import { useUserStore } from '@/stores/user'
import { useAuthStore } from '@/stores/auth'
import toast from '@/utils/toast'
import logger from '@/utils/logger'

export function useUser() {
  const userStore = useUserStore()
  const authStore = useAuthStore()

  /**
   * 是否有用户信息
   */
  const hasUserInfo = computed(() => userStore.hasUserInfo)

  /**
   * 用户ID
   */
  const userId = computed(() => userStore.userId)

  /**
   * 用户名
   */
  const username = computed(() => userStore.username)

  /**
   * 昵称
   */
  const nickname = computed(() => userStore.nickname)

  /**
   * 头像
   */
  const avatar = computed(() => userStore.avatar)

  /**
   * 邮箱
   */
  const email = computed(() => userStore.email)

  /**
   * 手机号
   */
  const phone = computed(() => userStore.phone)

  /**
   * 用户信息
   */
  const userInfo = computed(() => userStore.userInfo)

  /**
   * 获取用户信息
   * @returns {Promise}
   */
  const fetchUserInfo = async () => {
    try {
      await userStore.fetchUserInfo()
      return Promise.resolve()
    } catch (error) {
      logger.error('获取用户信息失败:', error)
      return Promise.reject(error)
    }
  }

  /**
   * 更新用户信息
   * @param {Object} data - 用户信息
   * @returns {Promise}
   */
  const updateUserInfo = async (data) => {
    try {
      const res = await userStore.updateUserInfo(data)
      toast.success('更新成功')
      return Promise.resolve(res)
    } catch (error) {
      toast.fail(error.message || '更新失败')
      return Promise.reject(error)
    }
  }

  /**
   * 初始化用户信息
   * @returns {Promise}
   */
  const initUserInfo = () => {
    // 如果已登录但没有用户信息，尝试获取
    if (authStore.isLoggedIn && !hasUserInfo.value) {
      return fetchUserInfo().catch(() => {
        // 获取失败，可能是未登录或Token过期
      })
    }
    return Promise.resolve()
  }

  return {
    hasUserInfo,
    userId,
    username,
    nickname,
    avatar,
    email,
    phone,
    userInfo,
    fetchUserInfo,
    updateUserInfo,
    initUserInfo
  }
}

