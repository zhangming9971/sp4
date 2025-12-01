<template>
  <div class="coupons-container">
    <van-nav-bar :title="t('profile.coupons')" left-arrow @click-left="$router.back()" />
    
    <van-tabs v-model:active="activeTab" @change="handleTabChange">
      <van-tab :title="t('coupon.available')" name="available" />
      <van-tab :title="t('coupon.used')" name="used" />
      <van-tab :title="t('coupon.expired')" name="expired" />
    </van-tabs>

    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <van-loading v-if="loading && couponList.length === 0" type="spinner" vertical>
        {{ t('common.loading') }}
      </van-loading>
      <Empty v-else-if="couponList.length === 0" :description="t('coupon.noCoupon')" />
      <van-list
        v-else
        v-model:loading="loading"
        :finished="finished"
        :finished-text="t('common.noMore')"
        @load="loadMore"
      >
        <van-cell
          v-for="item in couponList"
          :key="item.id"
          :title="item.name"
          :label="item.description"
          :value="item.amount"
          is-link
          @click="handleCouponClick(item)"
        />
      </van-list>
    </van-pull-refresh>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { getCouponList } from '@/api/coupon'
import Empty from '@/components/Empty.vue'
import logger from '@/utils/logger'

const router = useRouter()
const { t } = useI18n()

const activeTab = ref('available')
const refreshing = ref(false)
const loading = ref(false)
const finished = ref(false)
const couponList = ref([])
const page = ref(1)
const pageSize = ref(20)

// 加载优惠券列表
const loadCoupons = async () => {
  loading.value = true

  try {
    const res = await getCouponList({
      status: activeTab.value,
      page: page.value,
      size: pageSize.value
    })

    if (res && res.code === 200 && res.data) {
      const list = res.data.list || res.data || []
      if (page.value === 1) {
        couponList.value = list
      } else {
        couponList.value.push(...list)
      }

      if (list.length < pageSize.value) {
        finished.value = true
      }
    }
  } catch (error) {
    logger.error('加载优惠券失败:', error)
  } finally {
    loading.value = false
  }
}

// 切换标签
const handleTabChange = (name) => {
  activeTab.value = name
  page.value = 1
  finished.value = false
  loadCoupons()
}

// 加载更多
const loadMore = async () => {
  if (finished.value) return
  page.value++
  await loadCoupons()
}

// 刷新
const onRefresh = async () => {
  refreshing.value = true
  page.value = 1
  finished.value = false
  await loadCoupons()
  refreshing.value = false
}

// 点击优惠券
const handleCouponClick = (item) => {
  // 显示优惠券详情
  logger.debug('点击优惠券:', item)
}

onMounted(() => {
  loadCoupons()
})
</script>

<style scoped>
.coupons-container {
  min-height: 100vh;
  background: #f5f5f5;
}
</style>

