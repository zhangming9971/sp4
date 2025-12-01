<template>
  <van-nav-bar
    v-if="show"
    :title="computedTitle"
    :fixed="fixed"
    :placeholder="placeholder"
    :border="border"
    :z-index="zIndex"
    :left-arrow="showBack"
    :left-text="backText"
    :right-text="rightText"
    :safe-area-inset-top="safeAreaInsetTop"
    :class="['custom-header', customClass]"
    :style="computedStyle"
    @click-left="handleBack"
    @click-right="handleRightClick"
  >
    <!-- 左侧插槽 -->
    <template v-if="$slots.left" #left>
      <slot name="left" />
    </template>

    <!-- 标题插槽 -->
    <template v-if="$slots.title" #title>
      <slot name="title" />
    </template>

    <!-- 右侧插槽 -->
    <template v-if="$slots.right" #right>
      <slot name="right" />
    </template>
  </van-nav-bar>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { useConfigStore } from '@/stores/config'

const props = defineProps({
  // 是否显示Header
  show: {
    type: Boolean,
    default: true
  },
  // 标题（如果提供，优先使用；否则从路由meta获取）
  title: {
    type: String,
    default: undefined
  },
  // 是否显示返回按钮
  showBack: {
    type: Boolean,
    default: undefined // undefined 时自动判断（非首页显示返回按钮）
  },
  // 返回按钮文字
  backText: {
    type: String,
    default: undefined
  },
  // 返回按钮点击事件（如果提供，优先使用；否则使用默认返回逻辑）
  onBack: {
    type: Function,
    default: undefined
  },
  // 右侧文字
  rightText: {
    type: String,
    default: undefined
  },
  // 右侧点击事件
  onRightClick: {
    type: Function,
    default: undefined
  },
  // 是否固定在顶部
  fixed: {
    type: Boolean,
    default: true
  },
  // 是否在固定定位时生成占位元素
  placeholder: {
    type: Boolean,
    default: true
  },
  // 是否显示外边框
  border: {
    type: Boolean,
    default: true
  },
  // 层级
  zIndex: {
    type: Number,
    default: 100
  },
  // 是否开启顶部安全区适配
  safeAreaInsetTop: {
    type: Boolean,
    default: false
  },
  // 自定义样式类
  customClass: {
    type: String,
    default: ''
  },
  // 自定义样式对象
  customStyle: {
    type: Object,
    default: () => ({})
  },
  // 背景颜色（从配置或props获取）
  backgroundColor: {
    type: String,
    default: undefined
  },
  // 文字颜色（从配置或props获取）
  textColor: {
    type: String,
    default: undefined
  },
  // 是否从配置获取样式
  useConfig: {
    type: Boolean,
    default: true
  }
})

const emit = defineEmits(['back', 'right-click'])

const route = useRoute()
const router = useRouter()
const { t } = useI18n()
const configStore = useConfigStore()

// 从配置获取Header配置（如果后端有配置）
const headerConfig = computed(() => {
  if (!props.useConfig) return null
  // 可以从 configStore 中获取 headerConfig
  // 目前先返回 null，后续可以扩展
  return null
})

// 计算标题
const computedTitle = computed(() => {
  // 优先使用 props.title
  if (props.title) {
    return props.title
  }
  
  // 其次从路由 meta 获取
  if (route.meta?.title) {
    const title = route.meta.title
    // 如果是国际化key，尝试翻译
    if (typeof title === 'string' && title.startsWith('$t:')) {
      const key = title.replace('$t:', '')
      return t(key)
    }
    return title
  }
  
  // 默认返回空字符串
  return ''
})

// 计算是否显示返回按钮
const shouldShowBack = computed(() => {
  if (props.showBack !== undefined) {
    return props.showBack
  }
  
  // 自动判断：如果不是首页且有历史记录，显示返回按钮
  const isHomePage = route.path === '/home' || route.path === '/'
  const hasHistory = window.history.length > 1
  
  return !isHomePage && hasHistory
})

// 计算样式
const computedStyle = computed(() => {
  const style = { ...props.customStyle }
  
  // 背景颜色
  if (props.backgroundColor) {
    style.backgroundColor = props.backgroundColor
  } else if (headerConfig.value?.backgroundColor) {
    style.backgroundColor = headerConfig.value.backgroundColor
  } else if (props.useConfig && configStore.themeConfig?.primaryColor) {
    // 如果没有配置，可以使用主题色
    style.backgroundColor = configStore.themeConfig.primaryColor
  }
  
  // 文字颜色
  if (props.textColor) {
    style.color = props.textColor
  } else if (headerConfig.value?.textColor) {
    style.color = headerConfig.value.textColor
  }
  
  return style
})

// 处理返回按钮点击
const handleBack = () => {
  if (props.onBack && typeof props.onBack === 'function') {
    props.onBack()
    emit('back')
    return
  }
  
  // 默认返回逻辑
  if (window.history.length > 1) {
    router.back()
  } else {
    // 如果没有历史记录，跳转到首页
    router.push('/home')
  }
  
  emit('back')
}

// 处理右侧点击
const handleRightClick = () => {
  if (props.onRightClick && typeof props.onRightClick === 'function') {
    props.onRightClick()
    emit('right-click')
    return
  }
  
  emit('right-click')
}
</script>

<style scoped>
.custom-header {
  background: #fff;
  color: #323233;
}

/* 主题色背景时的文字颜色 */
.custom-header[style*="background-color"] {
  color: #fff;
}

/* 响应式优化 */
@media (max-width: 375px) {
  .custom-header {
    font-size: 16px;
  }
}
</style>

