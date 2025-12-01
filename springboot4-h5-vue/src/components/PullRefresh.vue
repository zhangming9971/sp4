<template>
  <van-pull-refresh
    v-model="refreshing"
    :disabled="disabled"
    :head-height="headHeight"
    :animation-duration="animationDuration"
    :success-text="computedSuccessText"
    :pulling-text="computedPullingText"
    :loosing-text="computedLoosingText"
    :loading-text="computedLoadingText"
    :success-duration="successDuration"
    :class="['custom-pull-refresh', customClass]"
    :style="computedStyle"
    @refresh="handleRefresh"
    @change="handleChange"
  >
    <slot />
  </van-pull-refresh>
</template>

<script setup>
import { computed } from 'vue'
import { useConfigStore } from '@/stores/config'
import i18n from '@/i18n'

const props = defineProps({
  // 是否处于加载中状态
  modelValue: {
    type: Boolean,
    default: false
  },
  // 是否禁用下拉刷新
  disabled: {
    type: Boolean,
    default: false
  },
  // 顶部内容高度
  headHeight: {
    type: [String, Number],
    default: 50
  },
  // 动画时长
  animationDuration: {
    type: Number,
    default: 300
  },
  // 刷新成功提示文案
  successText: {
    type: String,
    default: undefined
  },
  // 下拉过程提示文案
  pullingText: {
    type: String,
    default: undefined
  },
  // 释放过程提示文案
  loosingText: {
    type: String,
    default: undefined
  },
  // 加载过程提示文案
  loadingText: {
    type: String,
    default: undefined
  },
  // 刷新成功提示展示时长(ms)
  successDuration: {
    type: Number,
    default: 1000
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

const emit = defineEmits(['update:modelValue', 'refresh', 'change'])

const configStore = useConfigStore()

// 从配置获取PullRefresh配置
const pullRefreshConfig = computed(() => {
  if (!props.useConfig) return null
  return configStore.pullRefreshConfig || configStore.config?.pullRefreshConfig
})

// 计算refreshing（v-model）
const refreshing = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

// 计算成功文本
const computedSuccessText = computed(() => {
  if (props.successText) {
    return translateText(props.successText)
  }
  return translateText(pullRefreshConfig.value?.successText || '刷新成功')
})

// 计算下拉文本
const computedPullingText = computed(() => {
  if (props.pullingText) {
    return translateText(props.pullingText)
  }
  return translateText(pullRefreshConfig.value?.pullingText || '下拉即可刷新...')
})

// 计算释放文本
const computedLoosingText = computed(() => {
  if (props.loosingText) {
    return translateText(props.loosingText)
  }
  return translateText(pullRefreshConfig.value?.loosingText || '释放即可刷新...')
})

// 计算加载文本
const computedLoadingText = computed(() => {
  if (props.loadingText) {
    return translateText(props.loadingText)
  }
  return translateText(pullRefreshConfig.value?.loadingText || '加载中...')
})

// 计算样式
const computedStyle = computed(() => {
  const style = { ...props.customStyle }
  
  if (pullRefreshConfig.value?.style) {
    Object.assign(style, pullRefreshConfig.value.style)
  }
  
  return style
})

// 翻译文本
function translateText(text) {
  if (typeof text === 'string' && text.startsWith('$t:')) {
    const key = text.replace('$t:', '')
    return i18n.global.t(key)
  }
  return text
}

// 处理刷新
const handleRefresh = () => {
  emit('refresh')
}

// 处理状态变化
const handleChange = (isRefresh) => {
  emit('change', isRefresh)
}
</script>

<style scoped>
.custom-pull-refresh {
  /* 样式可以通过配置覆盖 */
}
</style>

