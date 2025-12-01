<template>
  <van-badge
    :content="content"
    :dot="dot"
    :max="max"
    :offset="offset"
    :color="computedColor"
    :class="['custom-badge', customClass]"
    :style="computedStyle"
  >
    <slot />
  </van-badge>
</template>

<script setup>
import { computed } from 'vue'
import { useConfigStore } from '@/stores/config'

const props = defineProps({
  // 徽标内容
  content: {
    type: [String, Number],
    default: ''
  },
  // 是否显示为小红点
  dot: {
    type: Boolean,
    default: false
  },
  // 最大值，超过最大值会显示 {max}+
  max: {
    type: Number,
    default: 99
  },
  // 设置徽标的偏移量
  offset: {
    type: Array,
    default: () => [0, 0]
  },
  // 徽标背景颜色
  color: {
    type: String,
    default: undefined
  },
  // 自定义类名
  customClass: {
    type: String,
    default: ''
  },
  // 自定义样式
  customStyle: {
    type: Object,
    default: () => ({})
  },
  // 是否使用配置
  useConfig: {
    type: Boolean,
    default: true
  }
})

const configStore = useConfigStore()

// 从配置获取Badge配置
const badgeConfig = computed(() => {
  if (!props.useConfig) return null
  return configStore.badgeConfig || configStore.config?.badgeConfig
})

// 计算颜色
const computedColor = computed(() => {
  if (props.color) {
    return props.color
  }
  if (badgeConfig.value?.color) {
    return badgeConfig.value.color
  }
  // 默认使用主题色
  if (configStore.themeConfig?.primaryColor) {
    return configStore.themeConfig.primaryColor
  }
  return '#ee0a24'
})

// 计算样式
const computedStyle = computed(() => {
  const style = { ...props.customStyle }
  
  if (badgeConfig.value?.style) {
    Object.assign(style, badgeConfig.value.style)
  }
  
  return style
})
</script>

<style scoped>
.custom-badge {
  /* 样式可以通过配置覆盖 */
}
</style>

