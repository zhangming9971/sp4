<template>
  <van-cell
    :class="['coin-card', { 'coin-card-favorite': isFavorite }]"
    :title="coin.name"
    :label="coin.symbol"
    is-link
    @click="handleClick"
  >
    <template #icon>
      <div class="coin-icon">
        <img v-if="coin.image" v-lazy="coin.image" :alt="coin.name" />
        <div v-else class="coin-icon-placeholder">{{ coin.symbol?.charAt(0) || '?' }}</div>
      </div>
    </template>
    <template #value>
      <div class="coin-info">
        <div class="coin-price">
          <span class="price-value">{{ formattedPrice }}</span>
          <PriceChange :change="coin.priceChange24h" :show-icon="false" />
        </div>
        <div class="coin-market-cap">{{ formattedMarketCap }}</div>
      </div>
    </template>
    <template #right-icon>
      <van-icon
        :name="isFavorite ? 'star' : 'star-o'"
        :color="isFavorite ? '#ffd21e' : '#c8c9cc'"
        class="favorite-icon"
        @click.stop="handleToggleFavorite"
      />
    </template>
  </van-cell>
</template>

<script setup>
import { computed } from 'vue'
import { formatPrice, formatMarketCap } from '@/utils/price'
import PriceChange from './PriceChange.vue'

const props = defineProps({
  // 币种数据
  coin: {
    type: Object,
    required: true
  },
  // 是否已收藏
  isFavorite: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['click', 'toggle-favorite'])

// 格式化价格
const formattedPrice = computed(() => {
  return formatPrice(props.coin.currentPrice || props.coin.price, 2, '$')
})

// 格式化市值
const formattedMarketCap = computed(() => {
  return formatMarketCap(props.coin.marketCap)
})

// 处理点击
const handleClick = () => {
  emit('click', props.coin)
}

// 处理收藏切换
const handleToggleFavorite = () => {
  emit('toggle-favorite', props.coin)
}
</script>

<style scoped>
.coin-card {
  padding: 12px 16px;
}

.coin-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  overflow: hidden;
  margin-right: 12px;
  flex-shrink: 0;
  background: #f7f8fa;
  display: flex;
  align-items: center;
  justify-content: center;
}

.coin-icon img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.coin-icon-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  font-weight: bold;
  color: #969799;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.coin-info {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 4px;
}

.coin-price {
  display: flex;
  align-items: center;
  gap: 8px;
}

.price-value {
  font-size: 16px;
  font-weight: 600;
  color: #323233;
}

.coin-market-cap {
  font-size: 12px;
  color: #969799;
}

.favorite-icon {
  font-size: 20px;
  margin-left: 8px;
}
</style>

