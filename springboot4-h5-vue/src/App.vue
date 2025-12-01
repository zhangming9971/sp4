<template>
  <div id="app">
    <router-view v-slot="{ Component }">
      <transition name="fade" mode="out-in">
        <component :is="Component" />
      </transition>
    </router-view>
  </div>
</template>

<script setup>
import { onMounted, watch } from 'vue'
import { useConfigStore } from '@/stores/config'

const configStore = useConfigStore()

// 应用主题配置到CSS变量
const applyThemeConfig = () => {
  const themeConfig = configStore.themeConfig
  if (!themeConfig) return

  const root = document.documentElement

  // 应用字体
  if (themeConfig.fontFamily) {
    root.style.setProperty('--h5-font-family', themeConfig.fontFamily)
    document.body.style.fontFamily = themeConfig.fontFamily
  }

  // 应用字体大小
  if (themeConfig.fontSize) {
    root.style.setProperty('--h5-font-size', `${themeConfig.fontSize}px`)
    document.documentElement.style.fontSize = `${themeConfig.fontSize}px`
  }

  // 应用主色调
  if (themeConfig.primaryColor) {
    root.style.setProperty('--h5-primary-color', themeConfig.primaryColor)
    root.style.setProperty('--primary-color', themeConfig.primaryColor)
  }

  // 应用副色调1
  if (themeConfig.secondaryColor1) {
    root.style.setProperty('--h5-secondary-color-1', themeConfig.secondaryColor1)
    root.style.setProperty('--secondary-color-1', themeConfig.secondaryColor1)
  }

  // 应用副色调2
  if (themeConfig.secondaryColor2) {
    root.style.setProperty('--h5-secondary-color-2', themeConfig.secondaryColor2)
    root.style.setProperty('--secondary-color-2', themeConfig.secondaryColor2)
  }
}

onMounted(() => {
  // 应用启动时，如果配置未加载，尝试加载
  if (!configStore.hasConfig) {
    configStore.initConfig().then(() => {
      applyThemeConfig()
    })
  } else {
    applyThemeConfig()
  }
})

// 监听主题配置变化
watch(() => configStore.themeConfig, () => {
  applyThemeConfig()
}, { deep: true })
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body {
  width: 100%;
  height: 100%;
  font-family: var(--h5-font-family, -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif);
  font-size: var(--h5-font-size, 14px);
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

#app {
  width: 100%;
  height: 100%;
}

/* 页面切换动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* 滑动动画 */
.slide-enter-active,
.slide-leave-active {
  transition: transform 0.3s ease;
}

.slide-enter-from {
  transform: translateX(100%);
}

.slide-leave-to {
  transform: translateX(-100%);
}

/* 缩放动画 */
.scale-enter-active,
.scale-leave-active {
  transition: transform 0.3s ease, opacity 0.3s ease;
}

.scale-enter-from,
.scale-leave-to {
  transform: scale(0.95);
  opacity: 0;
}
</style>
