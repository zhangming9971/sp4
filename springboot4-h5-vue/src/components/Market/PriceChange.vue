<template>
  <div class="price-change" :class="changeClass" :style="changeStyle">
    <van-icon v-if="showIcon" :name="changeIcon" :color="changeColor" />
    <span>{{ formattedChange }}</span>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { formatChange, getChangeColor } from '@/utils/price'

const props = defineProps({
  // 涨跌幅（百分比）
  change: {
    type: [Number, String],
    default: 0
  },
  // 是否显示图标
  showIcon: {
    type: Boolean,
    default: true
  },
  // 是否显示正负号
  showSign: {
    type: Boolean,
    default: true
  },
  // 自定义颜色
  color: {
    type: String,
    default: undefined
  },
  // 自定义样式
  customStyle: {
    type: Object,
    default: () => ({})
  }
})

// 格式化涨跌幅
const formattedChange = computed(() => {
  return formatChange(props.change, props.showSign)
})

// 涨跌颜色
const changeColor = computed(() => {
  if (props.color) {
    return props.color
  }
  return getChangeColor(props.change)
})

// 涨跌图标
const changeIcon = computed(() => {
  const num = typeof props.change === 'string' ? parseFloat(props.change) : props.change
  if (isNaN(num)) {
    return ''
  }
  if (num > 0) {
    return 'arrow-up'
  } else if (num < 0) {
    return 'arrow-down'
  }
  return ''
})

// 样式类
const changeClass = computed(() => {
  const num = typeof props.change === 'string' ? parseFloat(props.change) : props.change
  if (isNaN(num)) {
    return 'price-change-neutral'
  }
  if (num > 0) {
    return 'price-change-up'
  } else if (num < 0) {
    return 'price-change-down'
  }
  return 'price-change-neutral'
})

// 样式
const changeStyle = computed(() => {
  return {
    color: changeColor.value,
    ...props.customStyle
  }
})
</script>

<style scoped>
.price-change {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 14px;
  font-weight: 500;
}

.price-change-up {
  color: #ee0a24;
}

.price-change-down {
  color: #07c160;
}

.price-change-neutral {
  color: #969799;
}
</style>

