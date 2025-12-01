<template>
  <div class="trending-coins">
    <van-cell-group inset>
      <van-cell :title="title" :value="t('common.more')" is-link @click="handleMoreClick" />
      <div class="trending-list">
        <div
          v-for="(coin, index) in coins"
          :key="coin.id || coin.symbol || index"
          class="trending-item"
          @click="handleCoinClick(coin)"
        >
          <div class="trending-rank">{{ index + 1 }}</div>
          <div class="trending-icon">
            <img v-if="coin.image" v-lazy="coin.image" :alt="coin.name" />
            <div v-else class="coin-icon-placeholder">{{ coin.symbol?.charAt(0) || '?' }}</div>
          </div>
          <div class="trending-info">
            <div class="trending-name">{{ coin.name }}</div>
            <div class="trending-symbol">{{ coin.symbol }}</div>
          </div>
          <div class="trending-price">
            <div class="trending-price-value">{{ formattedPrice(coin) }}</div>
            <PriceChange :change="coin.priceChange24h" :show-icon="false" />
          </div>
        </div>
      </div>
    </van-cell-group>
  </div>
</template>

<script setup>
import { useI18n } from 'vue-i18n'
import { formatPrice } from '@/utils/price'
import PriceChange from './PriceChange.vue'

const props = defineProps({
  // 币种列表
  coins: {
    type: Array,
    default: () => []
  },
  // 标题
  title: {
    type: String,
    default: '热门币种'
  }
})

const emit = defineEmits(['more-click', 'coin-click'])

const { t } = useI18n()

// 格式化价格
const formattedPrice = (coin) => {
  return formatPrice(coin.currentPrice || coin.price, 2, '$')
}

// 处理更多点击
const handleMoreClick = () => {
  emit('more-click')
}

// 处理币种点击
const handleCoinClick = (coin) => {
  emit('coin-click', coin)
}
</script>

<style scoped>
.trending-coins {
  margin-bottom: 10px;
}

.trending-list {
  padding: 0 16px 16px;
}

.trending-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px solid #ebedf0;
  cursor: pointer;
  transition: background 0.2s;
}

.trending-item:last-child {
  border-bottom: none;
}

.trending-item:active {
  background: #f7f8fa;
}

.trending-rank {
  width: 24px;
  text-align: center;
  font-size: 14px;
  font-weight: 600;
  color: #969799;
  flex-shrink: 0;
}

.trending-icon {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  overflow: hidden;
  flex-shrink: 0;
  background: #f7f8fa;
  display: flex;
  align-items: center;
  justify-content: center;
}

.trending-icon img {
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
  font-size: 14px;
  font-weight: bold;
  color: #969799;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.trending-info {
  flex: 1;
  min-width: 0;
}

.trending-name {
  font-size: 15px;
  font-weight: 500;
  color: #323233;
  margin-bottom: 2px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.trending-symbol {
  font-size: 12px;
  color: #969799;
}

.trending-price {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 4px;
}

.trending-price-value {
  font-size: 15px;
  font-weight: 600;
  color: #323233;
}
</style>

