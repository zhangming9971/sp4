<template>
  <div class="price-chart">
    <div class="chart-header">
      <div class="chart-price-info">
        <div class="chart-price">{{ formattedPrice }}</div>
        <PriceChange :change="priceChange" :show-icon="true" />
      </div>
      <div class="chart-intervals">
        <van-button
          v-for="interval in intervals"
          :key="interval.value"
          :type="selectedInterval === interval.value ? 'primary' : 'default'"
          size="mini"
          @click="handleIntervalChange(interval.value)"
        >
          {{ interval.label }}
        </van-button>
      </div>
    </div>
    <div ref="chartContainer" class="chart-container">
      <div v-if="loading" class="chart-loading">
        <van-loading type="spinner" />
      </div>
      <div v-else-if="error" class="chart-error">
        {{ error }}
      </div>
      <div v-else-if="!chartData || chartData.length === 0" class="chart-empty">
        {{ t('common.noData') }}
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch, nextTick } from 'vue'
import { useI18n } from 'vue-i18n'
import { formatPrice } from '@/utils/price'
import PriceChange from './PriceChange.vue'
import logger from '@/utils/logger'

const props = defineProps({
  // 币种符号
  symbol: {
    type: String,
    required: true
  },
  // 当前价格
  currentPrice: {
    type: [Number, String],
    default: 0
  },
  // 价格变化
  priceChange: {
    type: [Number, String],
    default: 0
  },
  // 默认时间周期
  defaultInterval: {
    type: String,
    default: '1d'
  }
})

const emit = defineEmits(['interval-change'])

const { t } = useI18n()

const chartContainer = ref(null)
const loading = ref(false)
const error = ref('')
const chartData = ref([])
const selectedInterval = ref(props.defaultInterval)
const chartInstance = ref(null)

// 时间周期选项
const intervals = [
  { label: '1m', value: '1m' },
  { label: '5m', value: '5m' },
  { label: '15m', value: '15m' },
  { label: '30m', value: '30m' },
  { label: '1h', value: '1h' },
  { label: '4h', value: '4h' },
  { label: '1d', value: '1d' },
  { label: '1w', value: '1w' }
]

// 格式化价格
const formattedPrice = computed(() => {
  return formatPrice(props.currentPrice, 2, '$')
})

// 处理时间周期变化
const handleIntervalChange = (interval) => {
  selectedInterval.value = interval
  emit('interval-change', interval)
  loadChartData()
}

// 加载图表数据
const loadChartData = async () => {
  if (!props.symbol) return

  loading.value = true
  error.value = ''

  try {
    // 使用市场store获取价格历史
    const { useMarketStore } = await import('@/stores/market')
    const marketStore = useMarketStore()
    const res = await marketStore.fetchPriceHistory(props.symbol, selectedInterval.value, 100)
    
    if (res && Array.isArray(res)) {
      chartData.value = res
    } else if (res && res.data && Array.isArray(res.data)) {
      chartData.value = res.data
    } else if (res && res.list && Array.isArray(res.list)) {
      chartData.value = res.list
    } else {
      // 如果没有数据，使用模拟数据作为后备
      chartData.value = generateMockData()
    }
    
    renderChart()
  } catch (err) {
    logger.error('加载图表数据失败:', err)
    // 如果API失败，使用模拟数据作为后备
    try {
      chartData.value = generateMockData()
      renderChart()
    } catch (renderErr) {
      logger.error('渲染图表失败:', renderErr)
      error.value = t('common.loadFailed')
    }
  } finally {
    loading.value = false
  }
}

// 生成模拟数据（临时）
const generateMockData = () => {
  const data = []
  const now = Date.now()
  const intervalMs = {
    '1m': 60000,
    '5m': 300000,
    '15m': 900000,
    '30m': 1800000,
    '1h': 3600000,
    '4h': 14400000,
    '1d': 86400000,
    '1w': 604800000
  }[selectedInterval.value] || 86400000

  for (let i = 100; i >= 0; i--) {
    const time = now - i * intervalMs
    const basePrice = parseFloat(props.currentPrice) || 50000
    const change = (Math.random() - 0.5) * 0.02 // ±1% 随机变化
    const price = basePrice * (1 + change)
    data.push({
      time: Math.floor(time / 1000),
      open: price * 0.999,
      high: price * 1.002,
      low: price * 0.998,
      close: price,
      volume: Math.random() * 1000000
    })
  }
  return data
}

// 渲染图表
const renderChart = async () => {
  if (!chartContainer.value || chartData.value.length === 0) {
    return
  }

  await nextTick()

  try {
    // 简单的Canvas绘制（可以使用echarts或lightweight-charts）
    // 这里先使用简单的折线图
    const canvas = document.createElement('canvas')
    canvas.width = chartContainer.value.clientWidth
    canvas.height = 200
    chartContainer.value.innerHTML = ''
    chartContainer.value.appendChild(canvas)

    const ctx = canvas.getContext('2d')
    const width = canvas.width
    const height = canvas.height
    const padding = 20

    // 计算价格范围
    const prices = chartData.value.map(d => d.close)
    const minPrice = Math.min(...prices)
    const maxPrice = Math.max(...prices)
    const priceRange = maxPrice - minPrice || 1

    // 绘制背景
    ctx.fillStyle = '#f7f8fa'
    ctx.fillRect(0, 0, width, height)

    // 绘制网格线
    ctx.strokeStyle = '#ebedf0'
    ctx.lineWidth = 1
    for (let i = 0; i <= 5; i++) {
      const y = padding + (height - padding * 2) * (i / 5)
      ctx.beginPath()
      ctx.moveTo(padding, y)
      ctx.lineTo(width - padding, y)
      ctx.stroke()
    }

    // 绘制价格线
    ctx.strokeStyle = '#1989fa'
    ctx.lineWidth = 2
    ctx.beginPath()
    chartData.value.forEach((point, index) => {
      const x = padding + (width - padding * 2) * (index / (chartData.value.length - 1))
      const y = height - padding - ((point.close - minPrice) / priceRange) * (height - padding * 2)
      if (index === 0) {
        ctx.moveTo(x, y)
      } else {
        ctx.lineTo(x, y)
      }
    })
    ctx.stroke()

    chartInstance.value = canvas
  } catch (err) {
    logger.error('渲染图表失败:', err)
  }
}

// 监听数据变化
watch(() => props.symbol, () => {
  loadChartData()
}, { immediate: true })

watch(() => props.currentPrice, () => {
  if (chartData.value.length > 0) {
    // 更新最新价格点
    const lastPoint = chartData.value[chartData.value.length - 1]
    lastPoint.close = parseFloat(props.currentPrice) || lastPoint.close
    renderChart()
  }
})

onMounted(() => {
  loadChartData()
})

onUnmounted(() => {
  if (chartInstance.value) {
    chartInstance.value = null
  }
})
</script>

<style scoped>
.price-chart {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 10px;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.chart-price-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.chart-price {
  font-size: 24px;
  font-weight: 600;
  color: #323233;
}

.chart-intervals {
  display: flex;
  gap: 4px;
}

.chart-container {
  width: 100%;
  height: 200px;
  position: relative;
}

.chart-loading,
.chart-error,
.chart-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #969799;
}
</style>

