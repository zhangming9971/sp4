<template>
  <div v-if="showLogo" class="logo-container" :style="containerStyle">
    <img
      v-if="logoUrl"
      v-lazy="logoUrl"
      :alt="alt"
      :style="imageStyle"
      class="logo-image"
      @error="handleError"
    />
    <div v-else class="logo-placeholder">
      {{ appName || 'Logo' }}
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useConfigStore } from '@/stores/config'
import logger from '@/utils/logger'

// 注册懒加载指令（如果未全局注册）
// import lazyDirective from '@/directives/lazy'

const props = defineProps({
  // 是否显示Logo（如果配置中有，优先使用配置）
  show: {
    type: Boolean,
    default: undefined
  },
  // Logo URL（如果提供，优先使用）
  url: {
    type: String,
    default: ''
  },
  // Logo宽度
  width: {
    type: [Number, String],
    default: undefined
  },
  // Logo高度
  height: {
    type: [Number, String],
    default: undefined
  },
  // Logo位置
  position: {
    type: String,
    default: undefined // top, left, center
  },
  // 圆角
  borderRadius: {
    type: [Number, String],
    default: undefined
  },
  // 替代文本
  alt: {
    type: String,
    default: 'Logo'
  }
})

const configStore = useConfigStore()

// 从配置获取Logo信息
const logoConfig = computed(() => configStore.logoConfig)

// 是否显示Logo
const showLogo = computed(() => {
  if (props.show !== undefined) return props.show
  return logoConfig.value?.showLogo !== 0
})

// Logo URL
const logoUrl = computed(() => {
  if (props.url) return props.url
  return logoConfig.value?.logoUrl || ''
})

// Logo宽度
const logoWidth = computed(() => {
  if (props.width !== undefined) return props.width
  return logoConfig.value?.logoWidth || 120
})

// Logo高度
const logoHeight = computed(() => {
  if (props.height !== undefined) return props.height
  return logoConfig.value?.logoHeight || 40
})

// Logo位置
const logoPosition = computed(() => {
  if (props.position) return props.position
  return logoConfig.value?.logoPosition || 'center'
})

// 圆角
const logoBorderRadius = computed(() => {
  if (props.borderRadius !== undefined) return props.borderRadius
  return logoConfig.value?.logoBorderRadius || 0
})

// 应用名称（用于占位符）
const appName = computed(() => {
  return configStore.baseConfig?.appName || 'App'
})

// 容器样式
const containerStyle = computed(() => {
  const style = {}
  
  // 位置
  if (logoPosition.value === 'center') {
    style.justifyContent = 'center'
  } else if (logoPosition.value === 'left') {
    style.justifyContent = 'flex-start'
  } else if (logoPosition.value === 'top') {
    style.justifyContent = 'flex-start'
    style.flexDirection = 'column'
  }
  
  return style
})

// 图片样式
const imageStyle = computed(() => {
  const width = typeof logoWidth.value === 'number' ? `${logoWidth.value}px` : logoWidth.value
  const height = typeof logoHeight.value === 'number' ? `${logoHeight.value}px` : logoHeight.value
  const borderRadius = typeof logoBorderRadius.value === 'number' 
    ? `${logoBorderRadius.value}px` 
    : logoBorderRadius.value
  
  return {
    width,
    height,
    borderRadius,
    objectFit: 'contain'
  }
})

// 图片加载错误处理
const handleError = (e) => {
  logger.error('Logo图片加载失败:', e)
  e.target.style.display = 'none'
}
</script>

<style scoped>
.logo-container {
  display: flex;
  align-items: center;
  padding: 10px;
}

.logo-image {
  display: block;
  max-width: 100%;
  height: auto;
}

.logo-placeholder {
  font-size: 18px;
  font-weight: bold;
  color: #333;
  text-align: center;
}
</style>

