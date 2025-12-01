<template>
  <van-dialog
    v-model:show="show"
    :title="computedTitle"
    :message="computedMessage"
    :theme="theme"
    :width="width"
    :className="computedClassName"
    :show-confirm-button="showConfirmButton"
    :show-cancel-button="showCancelButton"
    :confirm-button-text="computedConfirmText"
    :cancel-button-text="computedCancelText"
    :confirm-button-color="computedConfirmColor"
    :cancel-button-color="computedCancelColor"
    :allow-html="allowHtml"
    :lock-scroll="lockScroll"
    :close-on-popstate="closeOnPopstate"
    :close-on-click-overlay="closeOnClickOverlay"
    :style="computedStyle"
    @confirm="handleConfirm"
    @cancel="handleCancel"
    @close="handleClose"
  >
    <template v-if="$slots.default" #default>
      <slot />
    </template>
  </van-dialog>
</template>

<script setup>
import { computed } from 'vue'
import { useConfigStore } from '@/stores/config'
import i18n from '@/i18n'

const props = defineProps({
  // 是否显示
  show: {
    type: Boolean,
    default: false
  },
  // 标题
  title: {
    type: String,
    default: undefined
  },
  // 消息内容
  message: {
    type: String,
    default: ''
  },
  // 主题：round-button, default
  theme: {
    type: String,
    default: undefined
  },
  // 宽度
  width: {
    type: String,
    default: undefined
  },
  // 自定义类名
  className: {
    type: String,
    default: ''
  },
  // 是否显示确认按钮
  showConfirmButton: {
    type: Boolean,
    default: true
  },
  // 是否显示取消按钮
  showCancelButton: {
    type: Boolean,
    default: false
  },
  // 确认按钮文字
  confirmButtonText: {
    type: String,
    default: undefined
  },
  // 取消按钮文字
  cancelButtonText: {
    type: String,
    default: undefined
  },
  // 确认按钮颜色
  confirmButtonColor: {
    type: String,
    default: undefined
  },
  // 取消按钮颜色
  cancelButtonColor: {
    type: String,
    default: undefined
  },
  // 是否允许HTML
  allowHtml: {
    type: Boolean,
    default: false
  },
  // 是否锁定背景滚动
  lockScroll: {
    type: Boolean,
    default: true
  },
  // 是否在页面回退时关闭
  closeOnPopstate: {
    type: Boolean,
    default: true
  },
  // 是否点击遮罩层后关闭
  closeOnClickOverlay: {
    type: Boolean,
    default: false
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

const emit = defineEmits(['update:show', 'confirm', 'cancel', 'close'])

const configStore = useConfigStore()

// 从配置获取Dialog配置
const dialogConfig = computed(() => {
  if (!props.useConfig) return null
  return configStore.dialogConfig
})

// 计算标题
const computedTitle = computed(() => {
  if (props.title) {
    return translateText(props.title)
  }
  if (dialogConfig.value?.title) {
    return translateText(dialogConfig.value.title)
  }
  return '提示'
})

// 计算消息
const computedMessage = computed(() => {
  return translateText(props.message)
})

// 计算类名
const computedClassName = computed(() => {
  if (props.className) {
    return props.className
  }
  return dialogConfig.value?.className || ''
})

// 计算确认按钮文字
const computedConfirmText = computed(() => {
  if (props.confirmButtonText) {
    return translateText(props.confirmButtonText)
  }
  return translateText(dialogConfig.value?.confirmButtonText || '确认')
})

// 计算取消按钮文字
const computedCancelText = computed(() => {
  if (props.cancelButtonText) {
    return translateText(props.cancelButtonText)
  }
  return translateText(dialogConfig.value?.cancelButtonText || '取消')
})

// 计算确认按钮颜色
const computedConfirmColor = computed(() => {
  if (props.confirmButtonColor) {
    return props.confirmButtonColor
  }
  if (dialogConfig.value?.confirmButtonColor) {
    return dialogConfig.value.confirmButtonColor
  }
  // 使用主题色
  if (configStore.themeConfig?.primaryColor) {
    return configStore.themeConfig.primaryColor
  }
  return '#1989fa'
})

// 计算取消按钮颜色
const computedCancelColor = computed(() => {
  if (props.cancelButtonColor) {
    return props.cancelButtonColor
  }
  return dialogConfig.value?.cancelButtonColor || '#000'
})

// 计算样式
const computedStyle = computed(() => {
  const style = { ...props.customStyle }
  
  if (dialogConfig.value?.style) {
    Object.assign(style, dialogConfig.value.style)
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

// 处理确认
const handleConfirm = () => {
  emit('confirm')
  emit('update:show', false)
}

// 处理取消
const handleCancel = () => {
  emit('cancel')
  emit('update:show', false)
}

// 处理关闭
const handleClose = () => {
  emit('close')
  emit('update:show', false)
}
</script>

<style scoped>
/* 样式可以通过配置覆盖 */
</style>

