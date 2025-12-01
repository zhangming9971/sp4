<template>
  <div class="message-container">
    <van-nav-bar :title="t('message.title')" fixed placeholder />
    
    <van-tabs v-model:active="activeTab" @change="handleTabChange">
      <van-tab :title="t('message.all')" name="all" />
      <van-tab :title="t('message.system')" name="system" />
      <van-tab :title="t('message.order')" name="order" />
    </van-tabs>

    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <van-loading v-if="loading && messageList.length === 0" type="spinner" vertical>
        {{ t('common.loading') }}
      </van-loading>
      <Empty v-else-if="messageList.length === 0" :description="t('message.noMessage')" />
      <van-list
        v-else
        v-model:loading="loading"
        :finished="finished"
        :finished-text="t('common.noMore')"
        @load="loadMore"
      >
        <van-cell
          v-for="item in messageList"
          :key="item.id"
          :title="item.title"
          :label="item.content"
          :value="item.createTime"
          :badge="item.read ? null : t('message.unread')"
          is-link
          @click="handleMessageClick(item)"
        >
          <template #icon>
            <van-icon
              :name="item.type === 'system' ? 'bell-o' : 'orders-o'"
              size="20"
              :color="item.read ? '#969799' : '#1989fa'"
            />
          </template>
        </van-cell>
      </van-list>
    </van-pull-refresh>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { useMessageStore } from '@/stores/message'
import Empty from '@/components/Empty.vue'
import logger from '@/utils/logger'

const router = useRouter()
const { t } = useI18n()
const messageStore = useMessageStore()

const activeTab = ref('all')
const refreshing = ref(false)
const loading = ref(false)
const finished = ref(false)
const page = ref(1)
const pageSize = ref(20)

// 消息列表
const messageList = computed(() => {
  if (activeTab.value === 'all') {
    return messageStore.messageList
  } else if (activeTab.value === 'system') {
    return messageStore.systemMessages
  } else if (activeTab.value === 'order') {
    return messageStore.orderMessages
  }
  return []
})

// 切换标签
const handleTabChange = (name) => {
  activeTab.value = name
  page.value = 1
  finished.value = false
  loadMessages()
}

// 加载消息
const loadMessages = async () => {
  loading.value = true

  try {
    await messageStore.fetchMessageList({
      type: activeTab.value === 'all' ? undefined : activeTab.value,
      page: page.value,
      size: pageSize.value
    })

    if (messageStore.messageList.length < pageSize.value) {
      finished.value = true
    }
  } catch (error) {
    logger.error('加载消息失败:', error)
  } finally {
    loading.value = false
  }
}

// 加载更多
const loadMore = async () => {
  if (finished.value) return
  page.value++
  await loadMessages()
}

// 刷新
const onRefresh = async () => {
  refreshing.value = true
  page.value = 1
  finished.value = false
  await loadMessages()
  refreshing.value = false
}

// 点击消息
const handleMessageClick = async (item) => {
  // 标记为已读
  if (!item.read) {
    await messageStore.markAsRead(item.id)
  }
  
  // 跳转到消息详情或相关页面
  // router.push(`/message/${item.id}`)
}

// 初始化
onMounted(async () => {
  await messageStore.initMessages()
  await loadMessages()
})
</script>

<style scoped>
.message-container {
  min-height: 100vh;
  background: #f5f5f5;
}
</style>

