<template>
  <van-search
    v-model="modelValue"
    :name="name"
    :label="label"
    :left-icon="computedLeftIcon"
    :right-icon="computedRightIcon"
    :placeholder="computedPlaceholder"
    :shape="shape"
    :background="computedBackground"
    :action-text="actionText"
    :show-action="showAction"
    :clearable="clearable"
    :clear-trigger="clearTrigger"
    :clear-icon="clearIcon"
    :autofocus="autofocus"
    :maxlength="maxlength"
    :input-align="inputAlign"
    :readonly="readonly"
    :error="error"
    :error-message="errorMessage"
    :formatter="formatter"
    :format-trigger="formatTrigger"
    :arrow-direction="arrowDirection"
    :class="['custom-search', customClass]"
    :style="computedStyle"
    @search="handleSearch"
    @input="handleInput"
    @focus="handleFocus"
    @blur="handleBlur"
    @clear="handleClear"
    @cancel="handleCancel"
    @click-input="handleClickInput"
    @click-left-icon="handleClickLeftIcon"
    @click-right-icon="handleClickRightIcon"
  />
</template>

<script setup>
import { computed } from 'vue'
import { useConfigStore } from '@/stores/config'
import i18n from '@/i18n'

const props = defineProps({
  // v-model值
  modelValue: {
    type: String,
    default: ''
  },
  // 字段名称
  name: {
    type: String,
    default: ''
  },
  // 左侧图标
  leftIcon: {
    type: String,
    default: undefined
  },
  // 右侧图标
  rightIcon: {
    type: String,
    default: undefined
  },
  // 标签
  label: {
    type: String,
    default: ''
  },
  // 占位符
  placeholder: {
    type: String,
    default: undefined
  },
  // 形状：round, square
  shape: {
    type: String,
    default: undefined
  },
  // 背景色
  background: {
    type: String,
    default: undefined
  },
  // 取消按钮文字
  actionText: {
    type: String,
    default: '取消'
  },
  // 是否显示取消按钮
  showAction: {
    type: Boolean,
    default: false
  },
  // 是否可清除
  clearable: {
    type: Boolean,
    default: true
  },
  // 清除图标
  clearIcon: {
    type: String,
    default: 'clear'
  },
  // 清除按钮的显示时机
  clearTrigger: {
    type: String,
    default: 'focus'
  },
  // 是否自动聚焦
  autofocus: {
    type: Boolean,
    default: false
  },
  // 最大输入长度
  maxlength: {
    type: Number,
    default: undefined
  },
  // 输入框对齐方式
  inputAlign: {
    type: String,
    default: 'left'
  },
  // 是否只读
  readonly: {
    type: Boolean,
    default: false
  },
  // 是否显示错误
  error: {
    type: Boolean,
    default: false
  },
  // 错误提示
  errorMessage: {
    type: String,
    default: ''
  },
  // 输入格式化函数
  formatter: {
    type: Function,
    default: undefined
  },
  // 格式化时机
  formatTrigger: {
    type: String,
    default: 'onChange'
  },
  // 箭头方向
  arrowDirection: {
    type: String,
    default: 'down'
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

const emit = defineEmits(['update:modelValue', 'search', 'input', 'focus', 'blur', 'clear', 'cancel', 'click-input', 'click-left-icon', 'click-right-icon'])

const configStore = useConfigStore()

// 从配置获取Search配置
const searchConfig = computed(() => {
  if (!props.useConfig) return null
  return configStore.searchConfig || configStore.config?.searchConfig
})

// 计算左侧图标
const computedLeftIcon = computed(() => {
  if (props.leftIcon !== undefined) {
    return props.leftIcon
  }
  return searchConfig.value?.leftIcon || 'search'
})

// 计算右侧图标
const computedRightIcon = computed(() => {
  if (props.rightIcon !== undefined) {
    return props.rightIcon
  }
  return searchConfig.value?.rightIcon
})

// 计算占位符
const computedPlaceholder = computed(() => {
  if (props.placeholder) {
    return translateText(props.placeholder)
  }
  return translateText(searchConfig.value?.placeholder || '请输入搜索关键词')
})

// 计算背景色
const computedBackground = computed(() => {
  if (props.background) {
    return props.background
  }
  return searchConfig.value?.background || '#f7f8fa'
})

// 计算样式
const computedStyle = computed(() => {
  const style = { ...props.customStyle }
  
  if (searchConfig.value?.style) {
    Object.assign(style, searchConfig.value.style)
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

// 处理搜索
const handleSearch = (value) => {
  emit('search', value)
}

// 处理输入
const handleInput = (value) => {
  emit('update:modelValue', value)
  emit('input', value)
}

// 处理聚焦
const handleFocus = (event) => {
  emit('focus', event)
}

// 处理失焦
const handleBlur = (event) => {
  emit('blur', event)
}

// 处理清除
const handleClear = () => {
  emit('update:modelValue', '')
  emit('clear')
}

// 处理取消
const handleCancel = () => {
  emit('cancel')
}

// 处理点击输入框
const handleClickInput = (event) => {
  emit('click-input', event)
}

// 处理点击左侧图标
const handleClickLeftIcon = (event) => {
  emit('click-left-icon', event)
}

// 处理点击右侧图标
const handleClickRightIcon = (event) => {
  emit('click-right-icon', event)
}
</script>

<style scoped>
.custom-search {
  /* 样式可以通过配置覆盖 */
}
</style>

