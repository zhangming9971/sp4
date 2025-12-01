<template>
  <van-notice-bar
    :text="text"
    :mode="mode"
    :color="computedColor"
    :background="computedBackground"
    :left-icon="leftIcon"
    :right-icon="rightIcon"
    :scrollable="scrollable"
    :delay="delay"
    :speed="speed"
    :wrapable="wrapable"
    :class="['custom-notice-bar', customClass]"
    :style="computedStyle"
    @click="handleClick"
    @close="handleClose"
    @replay="handleReplay"
  >
    <template v-if="$slots.default" #default>
      <slot />
    </template>
    <template v-if="$slots.left-icon" #left-icon>
      <slot name="left-icon" />
    </template>
    <template v-if="$slots.right-icon" #right-icon>
      <slot name="right-icon" />
    </template>
  </van-notice-bar>
</template>

<script setup>
import { computed } from 'vue'
import { useConfigStore } from '@/stores/config'

const props = defineProps({
  // 通知文本内容
  text: {
    type: String,
    default: ''
  },
  // 通知栏模式：closeable, link
  mode: {
    type: String,
    default: ''
  },
  // 通知文本颜色
  color: {
    type: String,
    default: undefined
  },
  // 滚动条背景
  background: {
    type: String,
    default: undefined
  },
  // 左侧图标名称或图片链接
  leftIcon: {
    type: String,
    default: ''
  },
  // 右侧图标名称或图片链接
  rightIcon: {
    type: String,
    default: ''
  },
  // 是否开启滚动播放
  scrollable: {
    type: Boolean,
    default: undefined
  },
  // 动画延迟时间 (ms)
  delay: {
    type: Number,
    default: 1
  },
  // 滚动速率 (px/s)
  speed: {
    type: Number,
    default: 50
  },
  // 是否开启文本换行
  wrapable: {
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

const emit = defineEmits(['click', 'close', 'replay'])

const configStore = useConfigStore()

// 从配置获取NoticeBar配置
const noticeBarConfig = computed(() => {
  if (!props.useConfig) return null
  return configStore.noticeBarConfig || configStore.config?.noticeBarConfig
})

// 计算颜色
const computedColor = computed(() => {
  if (props.color) {
    return props.color
  }
  if (noticeBarConfig.value?.color) {
    return noticeBarConfig.value.color
  }
  return '#ed6a0c'
})

// 计算背景色
const computedBackground = computed(() => {
  if (props.background) {
    return props.background
  }
  if (noticeBarConfig.value?.background) {
    return noticeBarConfig.value.background
  }
  return '#fff7cc'
})

// 计算样式
const computedStyle = computed(() => {
  const style = { ...props.customStyle }
  
  if (noticeBarConfig.value?.style) {
    Object.assign(style, noticeBarConfig.value.style)
  }
  
  return style
})

// 处理点击
const handleClick = (event) => {
  emit('click', event)
}

// 处理关闭
const handleClose = (event) => {
  emit('close', event)
}

// 处理重播
const handleReplay = () => {
  emit('replay')
}
</script>

<style scoped>
.custom-notice-bar {
  /* 样式可以通过配置覆盖 */
}
</style>

