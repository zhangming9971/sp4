<template>
  <div class="orders-container">
    <van-nav-bar :title="t('profile.orders')" left-arrow @click-left="$router.back()" />
    
    <van-tabs v-model:active="activeTab" @change="handleTabChange">
      <van-tab :title="t('order.all')" name="all" />
      <van-tab :title="t('order.pending')" name="pending" />
      <van-tab :title="t('order.processing')" name="processing" />
      <van-tab :title="t('order.completed')" name="completed" />
      <van-tab :title="t('order.cancelled')" name="cancelled" />
    </van-tabs>

    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <van-loading v-if="loading && orderList.length === 0" type="spinner" vertical>
        {{ t('common.loading') }}
      </van-loading>
      <Empty v-else-if="orderList.length === 0" :description="t('order.noOrder')" />
      <van-list
        v-else
        v-model:loading="loading"
        :finished="finished"
        :finished-text="t('common.noMore')"
        @load="loadMore"
      >
        <van-cell
          v-for="item in orderList"
          :key="item.id"
          :title="item.orderNo"
          :label="item.createTime"
          :value="item.statusText"
          is-link
          @click="handleOrderClick(item)"
        />
      </van-list>
    </van-pull-refresh>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { getOrderList } from '@/api/order'
import Empty from '@/components/Empty.vue'
import logger from '@/utils/logger'

const router = useRouter()
const { t } = useI18n()

const activeTab = ref('all')
const refreshing = ref(false)
const loading = ref(false)
const finished = ref(false)
const orderList = ref([])
const page = ref(1)
const pageSize = ref(20)

// 加载订单列表
const loadOrders = async () => {
  loading.value = true

  try {
    const res = await getOrderList({
      status: activeTab.value === 'all' ? undefined : activeTab.value,
      page: page.value,
      size: pageSize.value
    })

    if (res && res.code === 200 && res.data) {
      const list = res.data.list || res.data || []
      if (page.value === 1) {
        orderList.value = list
      } else {
        orderList.value.push(...list)
      }

      if (list.length < pageSize.value) {
        finished.value = true
      }
    }
  } catch (error) {
    logger.error('加载订单失败:', error)
  } finally {
    loading.value = false
  }
}

// 切换标签
const handleTabChange = (name) => {
  activeTab.value = name
  page.value = 1
  finished.value = false
  loadOrders()
}

// 加载更多
const loadMore = async () => {
  if (finished.value) return
  page.value++
  await loadOrders()
}

// 刷新
const onRefresh = async () => {
  refreshing.value = true
  page.value = 1
  finished.value = false
  await loadOrders()
  refreshing.value = false
}

// 点击订单
const handleOrderClick = (item) => {
  router.push(`/order/${item.id}`)
}

onMounted(() => {
  loadOrders()
})
</script>

<style scoped>
.orders-container {
  min-height: 100vh;
  background: #f5f5f5;
}
</style>

