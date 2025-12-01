<template>
  <van-cell-group
    :title="title"
    :inset="inset"
    :border="border"
    :class="['custom-cell-group', customClass]"
    :style="computedStyle"
  >
    <slot />
  </van-cell-group>
</template>

<script setup>
import { computed } from 'vue'
import { useConfigStore } from '@/stores/config'

const props = defineProps({
  // 分组标题
  title: {
    type: String,
    default: ''
  },
  // 是否展示为圆角卡片风格
  inset: {
    type: Boolean,
    default: false
  },
  // 是否显示外边框
  border: {
    type: Boolean,
    default: true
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

// 从配置获取CellGroup配置
const cellGroupConfig = computed(() => {
  if (!props.useConfig) return null
  return configStore.cellGroupConfig || configStore.config?.cellGroupConfig
})

// 计算样式
const computedStyle = computed(() => {
  const style = { ...props.customStyle }
  
  if (cellGroupConfig.value?.style) {
    Object.assign(style, cellGroupConfig.value.style)
  }
  
  return style
})
</script>

<style scoped>
.custom-cell-group {
  /* 样式可以通过配置覆盖 */
}
</style>

