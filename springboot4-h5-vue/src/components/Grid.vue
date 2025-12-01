<template>
  <div v-if="showGrid && gridList.length > 0" class="grid-container" :style="containerStyle">
    <div
      v-for="(item, index) in gridList"
      :key="item.id || index"
      class="grid-item"
      :style="itemStyle"
      @click="handleGridClick(item)"
    >
      <div class="grid-icon-wrapper">
        <img
          v-if="item.iconUrl"
          v-lazy="item.iconUrl"
          :alt="item.name"
          class="grid-icon"
          :style="iconStyle"
        />
        <div
          v-else
          class="grid-icon-placeholder"
          :style="iconStyle"
        >
          {{ item.name?.charAt(0) || '?' }}
        </div>
        <van-badge
          v-if="item.badge"
          :content="item.badge"
          :color="item.badgeColor || '#ee0a24'"
          class="grid-badge"
        />
      </div>
      <div v-if="showText" class="grid-text">{{ item.name }}</div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
// Vant组件已在main.js中全局注册
import { useRouter } from 'vue-router'
import { useConfigStore } from '@/stores/config'
import logger from '@/utils/logger'

const props = defineProps({
  // 配置类型：home 或 profile
  type: {
    type: String,
    default: 'home', // home, profile
    validator: (value) => ['home', 'profile'].includes(value)
  },
  // 是否显示Grid（如果配置中有，优先使用配置）
  show: {
    type: Boolean,
    default: undefined
  },
  // Grid列表（如果提供，优先使用）
  list: {
    type: Array,
    default: () => []
  },
  // 列数
  columnCount: {
    type: Number,
    default: undefined
  },
  // 图标大小
  iconSize: {
    type: [Number, String],
    default: undefined
  },
  // 图标圆角
  iconBorderRadius: {
    type: [Number, String],
    default: undefined
  },
  // 间距
  spacing: {
    type: [Number, String],
    default: undefined
  },
  // 是否显示文字
  showText: {
    type: Boolean,
    default: true
  }
})

const router = useRouter()
const configStore = useConfigStore()

// 从配置获取Grid信息
const gridConfig = computed(() => {
  if (props.type === 'home') {
    return configStore.homeGridConfig
  } else {
    return configStore.profileGridConfig
  }
})

// 是否显示Grid
const showGrid = computed(() => {
  if (props.show !== undefined) return props.show
  return gridConfig.value?.showGrid !== 0
})

// Grid列表
const gridList = computed(() => {
  if (props.list && props.list.length > 0) return props.list
  return gridConfig.value?.gridList || []
})

// 列数
const columnCount = computed(() => {
  if (props.columnCount !== undefined) return props.columnCount
  return gridConfig.value?.columnCount || 4
})

// 图标大小
const iconSize = computed(() => {
  if (props.iconSize !== undefined) {
    return typeof props.iconSize === 'number' ? `${props.iconSize}px` : props.iconSize
  }
  const size = gridConfig.value?.iconSize || 40
  return typeof size === 'number' ? `${size}px` : size
})

// 图标圆角
const iconBorderRadius = computed(() => {
  if (props.iconBorderRadius !== undefined) {
    return typeof props.iconBorderRadius === 'number' 
      ? `${props.iconBorderRadius}px` 
      : props.iconBorderRadius
  }
  const radius = gridConfig.value?.iconBorderRadius || 8
  return typeof radius === 'number' ? `${radius}px` : radius
})

// 间距
const spacing = computed(() => {
  if (props.spacing !== undefined) {
    return typeof props.spacing === 'number' ? `${props.spacing}px` : props.spacing
  }
  const space = gridConfig.value?.spacing || 10
  return typeof space === 'number' ? `${space}px` : space
})

// 容器样式
const containerStyle = computed(() => {
  return {
    gridTemplateColumns: `repeat(${columnCount.value}, 1fr)`,
    gap: spacing.value
  }
})

// 项目样式
const itemStyle = computed(() => {
  return {
    padding: spacing.value
  }
})

// 图标样式
const iconStyle = computed(() => {
  return {
    width: iconSize.value,
    height: iconSize.value,
    borderRadius: iconBorderRadius.value
  }
})

// 处理Grid点击
const handleGridClick = (item) => {
  if (!item.linkUrl || !item.linkType) return

  if (item.linkType === 'page') {
    // 页面跳转
    router.push(item.linkUrl)
  } else if (item.linkType === 'url') {
    // 外部链接
    window.open(item.linkUrl, item.openType || '_self')
  } else if (item.linkType === 'action') {
    // 自定义动作（可以通过事件通知父组件）
    // 这里可以根据需要扩展
    logger.debug('Grid自定义动作:', item.action)
  }
}
</script>

<style scoped>
.grid-container {
  display: grid;
  padding: 10px;
  background: #fff;
  border-radius: 8px;
}

.grid-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: transform 0.2s;
}

.grid-item:active {
  transform: scale(0.95);
}

.grid-icon-wrapper {
  position: relative;
  margin-bottom: 8px;
}

.grid-icon {
  display: block;
  object-fit: cover;
}

.grid-icon-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f0f0;
  color: #666;
  font-size: 20px;
  font-weight: bold;
}

.grid-badge {
  position: absolute;
  top: -5px;
  right: -5px;
}

.grid-text {
  font-size: 12px;
  color: #333;
  text-align: center;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 100%;
}
</style>

