<template>
  <div class="market-overview">
    <van-cell-group inset>
      <van-cell :title="t('market.overview')" />
      <div class="overview-content">
        <div class="overview-item">
          <div class="overview-label">{{ t('market.totalMarketCap') }}</div>
          <div class="overview-value">{{ formattedTotalMarketCap }}</div>
          <PriceChange :change="marketData.marketCapChange24h" :show-icon="false" />
        </div>
        <div class="overview-item">
          <div class="overview-label">{{ t('market.totalVolume') }}</div>
          <div class="overview-value">{{ formattedTotalVolume }}</div>
        </div>
        <div class="overview-item">
          <div class="overview-label">{{ t('market.btcDominance') }}</div>
          <div class="overview-value">{{ formattedBtcDominance }}%</div>
        </div>
        <div class="overview-item">
          <div class="overview-label">{{ t('market.activeCryptos') }}</div>
          <div class="overview-value">{{ marketData.activeCryptocurrencies || '--' }}</div>
        </div>
      </div>
    </van-cell-group>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { formatMarketCap, formatVolume } from '@/utils/price'
import PriceChange from './PriceChange.vue'

const props = defineProps({
  // 市场数据
  marketData: {
    type: Object,
    default: () => ({
      totalMarketCap: 0,
      totalVolume24h: 0,
      btcDominance: 0,
      marketCapChange24h: 0,
      activeCryptocurrencies: 0
    })
  }
})

const { t } = useI18n()

// 格式化总市值
const formattedTotalMarketCap = computed(() => {
  return formatMarketCap(props.marketData.totalMarketCap)
})

// 格式化总交易量
const formattedTotalVolume = computed(() => {
  return formatVolume(props.marketData.totalVolume24h)
})

// 格式化BTC占比
const formattedBtcDominance = computed(() => {
  const value = props.marketData.btcDominance
  if (value === null || value === undefined) {
    return '--'
  }
  return typeof value === 'number' ? value.toFixed(2) : parseFloat(value).toFixed(2)
})
</script>

<style scoped>
.market-overview {
  margin-bottom: 10px;
}

.overview-content {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  padding: 16px;
}

.overview-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.overview-label {
  font-size: 12px;
  color: #969799;
}

.overview-value {
  font-size: 18px;
  font-weight: 600;
  color: #323233;
}
</style>

