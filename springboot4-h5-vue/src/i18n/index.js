/**
 * 国际化配置
 */

import { createI18n } from 'vue-i18n'
import zhCN from '@/locales/zh-CN'
import enUS from '@/locales/en-US'
import { localStorage } from '@/utils/storage'
import { I18N_CONFIG } from '@/config'

// 从localStorage读取语言设置
const savedLocale = localStorage.get('h5_language') || I18N_CONFIG.defaultLocale

const i18n = createI18n({
  locale: savedLocale,
  fallbackLocale: I18N_CONFIG.defaultLocale,
  messages: {
    'zh-CN': zhCN,
    'en-US': enUS
  },
  legacy: false, // 使用Composition API模式
  globalInjection: true // 全局注入$t
})

export default i18n

