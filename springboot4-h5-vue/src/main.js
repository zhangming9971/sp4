/**
 * 应用入口文件
 */

import { createApp } from 'vue'
import { createPinia } from 'pinia'
import router from './router'
import App from './App.vue'

// 引入Vant
import Vant from 'vant'
import 'vant/lib/index.css'

// 引入全局样式
import './assets/styles/index.css'

// 引入自定义指令
import lazyDirective from './directives/lazy'

// 引入国际化
import i18n from './i18n'

// 创建应用实例
const app = createApp(App)

// 注册自定义指令
app.directive('lazy', lazyDirective)

// 使用Vant
app.use(Vant)

// 使用Pinia
const pinia = createPinia()
app.use(pinia)

// 使用路由
app.use(router)

// 使用国际化
app.use(i18n)

// 初始化认证状态和配置
import { useAuthStore } from './stores/auth'
import { useConfigStore } from './stores/config'

const authStore = useAuthStore()
const configStore = useConfigStore()

// 初始化认证状态
authStore.initAuth()

// 初始化配置（从缓存恢复或从后端获取）
import logger from './utils/logger'
configStore.initConfig().catch(() => {
  // 配置加载失败，使用默认配置或显示错误提示
  logger.warn('配置加载失败，使用默认配置')
})

// 挂载应用
app.mount('#app')
