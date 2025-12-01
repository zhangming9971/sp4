/**
 * 配置相关的组合式函数
 */

import { computed, onMounted } from 'vue'
import { useConfigStore } from '@/stores/config'
import toast from '@/utils/toast'
import logger from '@/utils/logger'

export function useConfig() {
  const configStore = useConfigStore()

  /**
   * 是否有配置
   */
  const hasConfig = computed(() => configStore.hasConfig)

  /**
   * 基础配置
   */
  const baseConfig = computed(() => configStore.baseConfig)

  /**
   * Logo配置
   */
  const logoConfig = computed(() => configStore.logoConfig)

  /**
   * Banner配置
   */
  const bannerConfig = computed(() => configStore.bannerConfig)

  /**
   * 首页Grid配置
   */
  const homeGridConfig = computed(() => configStore.homeGridConfig)

  /**
   * 个人中心Grid配置
   */
  const profileGridConfig = computed(() => configStore.profileGridConfig)

  /**
   * Tab配置
   */
  const tabConfig = computed(() => configStore.tabConfig)

  /**
   * 个人中心配置
   */
  const profileConfig = computed(() => configStore.profileConfig)

  /**
   * 系统设置菜单配置
   */
  const systemMenuConfig = computed(() => configStore.systemMenuConfig)

  /**
   * 刷新配置
   * @param {boolean} showMessage - 是否显示提示消息
   * @returns {Promise}
   */
  const refreshConfig = async (showMessage = false) => {
    try {
      await configStore.refreshConfig()
      if (showMessage) {
        toast.success('配置已更新')
      }
      return Promise.resolve()
    } catch (error) {
      logger.error('刷新配置失败:', error)
      if (showMessage) {
        toast.fail('配置刷新失败')
      }
      return Promise.reject(error)
    }
  }

  /**
   * 初始化配置
   * @returns {Promise}
   */
  const initConfig = () => {
    if (!hasConfig.value) {
      return configStore.initConfig().catch(() => {
        logger.warn('配置初始化失败')
      })
    }
    return Promise.resolve()
  }

  return {
    hasConfig,
    baseConfig,
    logoConfig,
    bannerConfig,
    homeGridConfig,
    profileGridConfig,
    tabConfig,
    profileConfig,
    systemMenuConfig,
    refreshConfig,
    initConfig
  }
}

