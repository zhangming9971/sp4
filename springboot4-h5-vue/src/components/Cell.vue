<template>
  <van-cell
    :title="title"
    :value="value"
    :label="label"
    :size="size"
    :icon="icon"
    :is-link="isLink"
    :required="required"
    :center="center"
    :clickable="clickable"
    :title-style="computedTitleStyle"
    :value-class="valueClass"
    :label-class="labelClass"
    :url="url"
    :to="to"
    :replace="replace"
    :border="border"
    :class="['custom-cell', customClass]"
    :style="computedStyle"
    @click="handleClick"
  >
    <template v-if="$slots.icon" #icon>
      <slot name="icon" />
    </template>
    <template v-if="$slots.title" #title>
      <slot name="title" />
    </template>
    <template v-if="$slots.value" #value>
      <slot name="value" />
    </template>
    <template v-if="$slots.label" #label>
      <slot name="label" />
    </template>
    <template v-if="$slots.right-icon" #right-icon>
      <slot name="right-icon" />
    </template>
    <template v-if="$slots.extra" #extra>
      <slot name="extra" />
    </template>
  </van-cell>
</template>

<script setup>
import { computed } from 'vue'
import { useConfigStore } from '@/stores/config'

const props = defineProps({
  // 左侧标题
  title: {
    type: [String, Number],
    default: ''
  },
  // 右侧内容
  value: {
    type: [String, Number],
    default: ''
  },
  // 标题下方的描述信息
  label: {
    type: String,
    default: ''
  },
  // 单元格大小：large
  size: {
    type: String,
    default: undefined
  },
  // 左侧图标名称或图片链接
  icon: {
    type: String,
    default: ''
  },
  // 是否显示右侧箭头
  isLink: {
    type: Boolean,
    default: false
  },
  // 是否显示表单必填星号
  required: {
    type: Boolean,
    default: false
  },
  // 是否使内容垂直居中
  center: {
    type: Boolean,
    default: false
  },
  // 是否开启点击反馈
  clickable: {
    type: Boolean,
    default: undefined
  },
  // 标题样式
  titleStyle: {
    type: [String, Object],
    default: undefined
  },
  // 右侧内容额外类名
  valueClass: {
    type: String,
    default: ''
  },
  // 标题下方描述信息额外类名
  labelClass: {
    type: String,
    default: ''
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
  // 是否显示边框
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

const emit = defineEmits(['click'])

const configStore = useConfigStore()

// 从配置获取Cell配置
const cellConfig = computed(() => {
  if (!props.useConfig) return null
  return configStore.cellConfig || configStore.config?.cellConfig
})

// 计算标题样式
const computedTitleStyle = computed(() => {
  if (props.titleStyle) {
    return props.titleStyle
  }
  if (cellConfig.value?.titleStyle) {
    return cellConfig.value.titleStyle
  }
  return undefined
})

// 计算样式
const computedStyle = computed(() => {
  const style = { ...props.customStyle }
  
  if (cellConfig.value?.style) {
    Object.assign(style, cellConfig.value.style)
  }
  
  return style
})

// 处理点击
const handleClick = (event) => {
  emit('click', event)
}
</script>

<style scoped>
.custom-cell {
  /* 样式可以通过配置覆盖 */
}
</style>

