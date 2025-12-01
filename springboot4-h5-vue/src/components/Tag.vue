<template>
  <van-tag
    :type="type"
    :size="size"
    :color="computedColor"
    :plain="plain"
    :round="round"
    :mark="mark"
    :text-color="textColor"
    :closeable="closeable"
    :class="['custom-tag', customClass]"
    :style="computedStyle"
    @close="handleClose"
  >
    <slot />
  </van-tag>
</template>

<script setup>
import { computed } from 'vue'
import { useConfigStore } from '@/stores/config'

const props = defineProps({
  // 类型：primary, success, warning, danger
  type: {
    type: String,
    default: 'default'
  },
  // 大小：large, medium
  size: {
    type: String,
    default: 'medium'
  },
  // 标签颜色
  color: {
    type: String,
    default: undefined
  },
  // 是否为空心样式
  plain: {
    type: Boolean,
    default: false
  },
  // 是否为圆形样式
  round: {
    type: Boolean,
    default: false
  },
  // 是否为标记样式
  mark: {
    type: Boolean,
    default: false
  },
  // 文字颜色，优先级高于 color 属性
  textColor: {
    type: String,
    default: undefined
  },
  // 是否为可关闭标签
  closeable: {
    type: Boolean,
    default: false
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

const emit = defineEmits(['close'])

const configStore = useConfigStore()

// 从配置获取Tag配置
const tagConfig = computed(() => {
  if (!props.useConfig) return null
  return configStore.tagConfig || configStore.config?.tagConfig
})

// 计算颜色
const computedColor = computed(() => {
  if (props.color) {
    return props.color
  }
  if (tagConfig.value?.color) {
    return tagConfig.value.color
  }
  // 根据type使用主题色
  if (props.type === 'primary' && configStore.themeConfig?.primaryColor) {
    return configStore.themeConfig.primaryColor
  }
  return undefined
})

// 计算样式
const computedStyle = computed(() => {
  const style = { ...props.customStyle }
  
  if (tagConfig.value?.style) {
    Object.assign(style, tagConfig.value.style)
  }
  
  return style
})

// 处理关闭
const handleClose = (event) => {
  emit('close', event)
}
</script>

<style scoped>
.custom-tag {
  /* 样式可以通过配置覆盖 */
}
</style>

