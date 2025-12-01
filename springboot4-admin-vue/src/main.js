import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import 'element-plus/theme-chalk/dark/css-vars.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'

import App from './App.vue'
import router from './router'
import './styles/index.scss'

// 导入系统配置
import { META_CONFIG, SYSTEM_CONFIG } from './config'

// 导入权限指令
import permissionDirective from './directives/permission'
import roleDirective from './directives/role'

// 设置页面标题和 meta 信息
document.title = META_CONFIG.title
const metaDescription = document.querySelector('meta[name="description"]')
if (metaDescription) {
  metaDescription.setAttribute('content', META_CONFIG.description)
} else {
  const meta = document.createElement('meta')
  meta.name = 'description'
  meta.content = META_CONFIG.description
  document.head.appendChild(meta)
}

const metaKeywords = document.querySelector('meta[name="keywords"]')
if (metaKeywords) {
  metaKeywords.setAttribute('content', META_CONFIG.keywords)
} else {
  const meta = document.createElement('meta')
  meta.name = 'keywords'
  meta.content = META_CONFIG.keywords
  document.head.appendChild(meta)
}

// 将系统配置挂载到全局，方便在组件中使用
window.__SYSTEM_CONFIG__ = SYSTEM_CONFIG

const app = createApp(App)

// 注册所有图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// 注册全局指令
app.directive('permission', permissionDirective)
app.directive('role', roleDirective)

app.use(createPinia())
app.use(router)
app.use(ElementPlus, {
  locale: zhCn,
})

app.mount('#app')

