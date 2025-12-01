<template>
  <van-button
    :type="type"
    :size="size"
    :plain="plain"
    :hairline="hairline"
    :disabled="disabled"
    :loading="loading"
    :loading-text="loadingText"
    :loading-type="loadingType"
    :loading-size="loadingSize"
    :round="round"
    :square="square"
    :block="block"
    :icon="icon"
    :icon-position="iconPosition"
    :color="computedColor"
    :native-type="nativeType"
    :url="url"
    :to="to"
    :replace="replace"
    :class="['custom-button', customClass]"
    :style="computedStyle"
    @click="handleClick"
  >
    <slot />
  </van-button>
</template>

<script setup>
import { computed } from 'vue'
import { useConfigStore } from '@/stores/config'

const props = defineProps({
  // 按钮类型：primary, success, warning, danger, default
  type: {
    type: String,
    default: 'default'
  },
  // 按钮尺寸：large, normal, small, mini
  size: {
    type: String,
    default: 'normal'
  },
  // 是否为朴素按钮
  plain: {
    type: Boolean,
    default: false
  },
  // 是否使用 0.5px 边框
  hairline: {
    type: Boolean,
    default: false
  },
  // 是否禁用
  disabled: {
    type: Boolean,
    default: false
  },
  // 是否显示加载状态
  loading: {
    type: Boolean,
    default: false
  },
  // 加载状态提示文字
  loadingText: {
    type: String,
    default: ''
  },
  // 加载图标类型
  loadingType: {
    type: String,
    default: 'circular'
  },
  // 加载图标大小
  loadingSize: {
    type: String,
    default: '20px'
  },
  // 是否为圆形按钮
  round: {
    type: Boolean,
    default: false
  },
  // 是否为方形按钮
  square: {
    type: Boolean,
    default: false
  },
  // 是否为块级元素
  block: {
    type: Boolean,
    default: false
  },
  // 左侧图标名称或图片链接
  icon: {
    type: String,
    default: ''
  },
  // 图标展示位置
  iconPosition: {
    type: String,
    default: 'left'
  },
  // 按钮颜色
  color: {
    type: String,
    default: undefined
  },
  // 原生 button 标签的 type 属性
  nativeType: {
    type: String,
    default: 'button'
  },
  // 跳转链接
  url: {
    type: String,
    default: ''
  },
  // 路由跳转
  to: {
    type: [String, Object],
    default: undefined
  },
  // 是否在跳转时替换当前页面历史
  replace: {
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

const emit = defineEmits(['click'])

const configStore = useConfigStore()

// 从配置获取Button配置
const buttonConfig = computed(() => {
  if (!props.useConfig) return null
  return configStore.buttonConfig || configStore.config?.buttonConfig
})

// 计算颜色
const computedColor = computed(() => {
  if (props.color) {
    return props.color
  }
  
  // 根据type使用主题色
  if (props.type === 'primary' && configStore.themeConfig?.primaryColor) {
    return configStore.themeConfig.primaryColor
  }
  
  if (buttonConfig.value?.color) {
    return buttonConfig.value.color
  }
  
  return undefined
})

// 计算样式
const computedStyle = computed(() => {
  const style = { ...props.customStyle }
  
  if (buttonConfig.value?.style) {
    Object.assign(style, buttonConfig.value.style)
  }
  
  return style
})

// 处理点击
const handleClick = (event) => {
  if (!props.disabled && !props.loading) {
    emit('click', event)
  }
}
</script>

<style scoped>
.custom-button {
  /* 样式可以通过配置覆盖 */
}
</style>

