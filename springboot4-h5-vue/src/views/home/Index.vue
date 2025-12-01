<template>
  <div class="home-container">
    <!-- 消息提示（固定在顶部） -->
    <div v-if="userStore.hasUserInfo && messageStore && messageStore.hasUnread" class="home-message-badge">
      <Badge :content="messageStore.unreadCount || 0" :max="99">
        <van-icon name="bell" size="20" @click="handleMessageClick" />
      </Badge>
    </div>

    <PullRefresh v-model="refreshing" @refresh="onRefresh">
      <div v-if="configStore.loading" class="home-loading">
        <SkeletonScreen show-logo show-banner show-grid :grid-columns="4" :grid-rows="2" />
      </div>
      
      <div v-else class="home-content">
        <!-- Logo区域 -->
        <div v-if="configStore.logoConfig" class="home-logo">
          <Logo />
        </div>

        <!-- Banner轮播 -->
        <div v-if="configStore.bannerConfig && bannerList.length > 0" class="home-banner">
          <Banner />
        </div>

        <!-- 首页金刚区 -->
        <div v-if="configStore.homeGridConfig && gridList.length > 0" class="home-grid">
          <Grid type="home" />
        </div>

        <!-- 数据统计卡片（如果已登录） -->
        <div v-if="userStore.hasUserInfo" class="home-stats">
          <van-cell-group inset>
            <van-cell>
              <template #title>
                <div class="stats-title">
                  <van-icon name="chart-trending-o" />
                  <span>{{ t('home.stats') }}</span>
                </div>
              </template>
            </van-cell>
            <div class="stats-grid">
              <div class="stats-item" @click="handleStatsClick('orders')">
                <div class="stats-value">{{ statsData.orders || 0 }}</div>
                <div class="stats-label">{{ t('home.statsOrders') }}</div>
              </div>
              <div class="stats-item" @click="handleStatsClick('favorites')">
                <div class="stats-value">{{ statsData.favorites || 0 }}</div>
                <div class="stats-label">{{ t('home.statsFavorites') }}</div>
              </div>
              <div class="stats-item" @click="handleStatsClick('coupons')">
                <div class="stats-value">{{ statsData.coupons || 0 }}</div>
                <div class="stats-label">{{ t('home.statsCoupons') }}</div>
              </div>
              <div class="stats-item" @click="handleStatsClick('points')">
                <div class="stats-value">{{ statsData.points || 0 }}</div>
                <div class="stats-label">{{ t('home.statsPoints') }}</div>
              </div>
            </div>
          </van-cell-group>
        </div>

        <!-- 快捷操作 -->
        <div class="home-quick-actions">
          <van-cell-group inset>
            <van-cell :title="t('home.quickActions')" :value="t('common.more')" is-link @click="handleQuickActionsClick" />
            <div class="quick-actions-grid">
              <div 
                v-for="action in quickActions" 
                :key="action.id"
                class="quick-action-item"
                @click="handleQuickActionClick(action)"
              >
                <div class="quick-action-icon">
                  <van-icon :name="action.icon" :color="action.color" />
                </div>
                <div class="quick-action-label">{{ action.label }}</div>
              </div>
            </div>
          </van-cell-group>
        </div>

        <!-- 公告/通知 -->
        <div v-if="notices.length > 0" class="home-notices">
          <van-cell-group inset>
            <van-cell :title="t('home.notices')" :value="t('common.more')" is-link @click="handleNoticesClick" />
            <NoticeBar
              v-for="notice in notices"
              :key="notice.id"
              :text="notice.content"
              :color="notice.color || '#1989fa'"
              :background="notice.background || '#ecf9ff'"
              left-icon="volume-o"
              @click="handleNoticeClick(notice)"
            />
          </van-cell-group>
        </div>

        <!-- 新闻推荐 -->
        <div v-if="newsList.length > 0" class="home-news">
          <van-cell-group inset>
            <van-cell :title="t('home.news')" :value="t('common.more')" is-link @click="handleNewsMoreClick" />
            <div class="news-list">
              <div
                v-for="item in newsList"
                :key="item.id || item.title"
                class="news-item"
                @click="handleNewsClick(item.id)"
              >
                <img v-if="item.coverImage" v-lazy="item.coverImage" class="news-image" alt="" />
                <div class="news-content">
                  <div class="news-title">{{ item.title || '' }}</div>
                  <div class="news-meta">
                    <span>{{ formatTime(item.publishTime || item.createTime) }}</span>
                    <span>{{ item.viewCount || 0 }} {{ t('news.views') }}</span>
                  </div>
                </div>
              </div>
            </div>
          </van-cell-group>
        </div>

        <!-- 内容推荐 -->
        <div v-if="recommendations.length > 0" class="home-recommendations">
          <van-cell-group inset>
            <van-cell :title="t('home.recommendations')" :value="t('common.more')" is-link @click="handleRecommendationsClick" />
            <div class="recommendations-list">
              <div
                v-for="item in recommendations"
                :key="item.id"
                class="recommendation-item"
                @click="handleRecommendationClick(item)"
              >
                <div class="recommendation-image">
                  <img v-lazy="item.image || 'https://via.placeholder.com/100x100'" :alt="item.title" />
                </div>
                <div class="recommendation-content">
                  <div class="recommendation-title">{{ item.title }}</div>
                  <div class="recommendation-desc">{{ item.description }}</div>
                  <div class="recommendation-meta">
                    <span class="recommendation-time">{{ formatTime(item.createTime) }}</span>
                    <span v-if="item.viewCount" class="recommendation-views">
                      <van-icon name="eye-o" /> {{ item.viewCount }}
                    </span>
                  </div>
                </div>
              </div>
            </div>
          </van-cell-group>
        </div>

        <!-- 内容区域 -->
        <div class="home-main">
          <van-cell-group inset>
            <van-cell 
              :title="t('home.welcome')" 
              :value="t('common.more')" 
              is-link 
              @click="handleWelcomeClick"
            />
            <van-cell 
              :title="t('home.features')" 
              :value="t('common.view')" 
              is-link 
              @click="handleFeaturesClick"
            />
          </van-cell-group>
        </div>
      </div>
    </PullRefresh>

    <!-- 底部TabBar -->
    <TabBar />

    <!-- 公告/活动弹窗 -->
    <NoticePopup
      v-if="currentNotice"
      v-model:show="showNoticePopup"
      :notice-data="currentNotice"
      @confirm="handleNoticeConfirm"
      @close="handleNoticeClose"
    />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { useConfigStore } from '@/stores/config'
import { useUserStore } from '@/stores/user'
import { useMessageStore } from '@/stores/message'
import Logo from '@/components/Logo.vue'
import Banner from '@/components/Banner.vue'
import Grid from '@/components/Grid.vue'
import TabBar from '@/components/TabBar.vue'
import SkeletonScreen from '@/components/SkeletonScreen.vue'
import NoticePopup from '@/components/NoticePopup.vue'
import { formatDate } from '@/utils/format'
import { localStorage } from '@/utils/storage'
import { getRecommendNewsList } from '@/api/news'
import { getHomeStats, getHomeNotices, getPopupNotices, getRecommendations, markNoticeRead } from '@/api/home'
import logger from '@/utils/logger'
import toast from '@/utils/toast'
import PullRefresh from '@/components/PullRefresh.vue'
import NoticeBar from '@/components/NoticeBar.vue'
import Badge from '@/components/Badge.vue'

const { t } = useI18n()
const router = useRouter()
const configStore = useConfigStore()
const userStore = useUserStore()
const messageStore = useMessageStore()
const refreshing = ref(false)
const showNoticePopup = ref(false)
const currentNotice = ref(null)

// 统计数据
const statsData = ref({
  orders: 0,
  favorites: 0,
  coupons: 0,
  points: 0
})

// 快捷操作
const quickActions = ref([
  { id: 1, label: t('home.quickSearch'), icon: 'search', color: '#1989fa', path: '/search' },
  { id: 2, label: t('home.quickMessage'), icon: 'chat-o', color: '#07c160', path: '/message' },
  { id: 3, label: t('home.quickFeedback'), icon: 'comment-o', color: '#ff976a', path: '/feedback' },
  { id: 4, label: t('home.quickShare'), icon: 'share-o', color: '#ee0a24', path: '' }
])

// 公告列表
const notices = ref([
  // 可以从后端获取
  // { id: 1, content: '欢迎使用H5应用', color: '#1989fa', background: '#ecf9ff', linkUrl: '' }
])

// 弹窗公告列表（需要弹窗显示的公告）
const popupNotices = ref([
  // 可以从后端获取
  // { id: 1, title: '重要公告', content: '这是重要公告内容', image: '', buttonText: '我知道了', showClose: true, linkUrl: '' }
])

// 内容推荐
const recommendations = ref([
  // 可以从后端获取
  // { id: 1, title: '推荐内容1', description: '这是推荐内容的描述', image: '', createTime: new Date(), viewCount: 100 }
])

// 新闻列表
const newsList = ref([])

// Banner列表
const bannerList = computed(() => {
  return configStore.bannerConfig?.items || []
})

// Grid列表
const gridList = computed(() => {
  return configStore.homeGridConfig?.items || []
})

// 格式化时间
const formatTime = (time) => {
  if (!time) return ''
  try {
    return formatDate(time, 'MM-DD HH:mm')
  } catch (error) {
    logger.warn('时间格式化失败:', error, time)
    return ''
  }
}

// 刷新数据
const onRefresh = async () => {
  refreshing.value = true
  try {
    // 刷新配置
    await configStore.refreshConfig()
    // 刷新统计数据
    if (userStore.hasUserInfo) {
      const promises = [fetchStats()]
      if (messageStore && messageStore.fetchUnreadCount) {
        promises.push(messageStore.fetchUnreadCount())
      }
      await Promise.all(promises)
    }
    // 刷新公告、推荐内容和新闻
    await Promise.all([
      fetchNotices(),
      fetchRecommendations(),
      fetchNews(),
      fetchPopupNotices()
    ])
    // 检查并显示弹窗公告
    checkAndShowPopupNotices()
  } catch (error) {
    logger.error('刷新数据失败:', error)
    toast.fail('刷新失败，请稍后重试')
  } finally {
    refreshing.value = false
  }
}

// 获取统计数据
const fetchStats = async () => {
  try {
    const res = await getHomeStats()
    if (res) {
      statsData.value = {
        orders: res.orders || 0,
        favorites: res.favorites || 0,
        coupons: res.coupons || 0,
        points: res.points || 0
      }
    }
  } catch (error) {
    logger.warn('获取统计数据失败，使用用户信息中的统计数据:', error)
    // 降级：使用用户信息中的统计数据
    if (userStore.userInfo) {
      statsData.value = {
        orders: userStore.userInfo.orderCount || 0,
        favorites: userStore.userInfo.favoriteCount || 0,
        coupons: userStore.userInfo.couponCount || 0,
        points: userStore.userInfo.points || 0
      }
    }
  }
}

// 获取公告
const fetchNotices = async () => {
  try {
    const res = await getHomeNotices({ page: 1, size: 5 })
    if (res) {
      const list = Array.isArray(res) ? res : (res.list || [])
      notices.value = list
    }
  } catch (error) {
    logger.warn('获取公告失败:', error)
    notices.value = []
  }
}

// 获取推荐内容
const fetchRecommendations = async () => {
  try {
    const res = await getRecommendations({ page: 1, size: 5 })
    if (res) {
      const list = Array.isArray(res) ? res : (res.list || [])
      recommendations.value = list
    }
  } catch (error) {
    logger.warn('获取推荐内容失败:', error)
    recommendations.value = []
  }
}

// 获取新闻列表
const fetchNews = async () => {
  try {
    const res = await getRecommendNewsList(5)
    if (res && res.code === 200 && res.data) {
      // 确保数据是数组格式
      const data = Array.isArray(res.data) ? res.data : []
      newsList.value = data
    } else {
      newsList.value = []
    }
  } catch (error) {
    logger.warn('获取新闻列表失败:', error)
    // 出错时设置为空数组，避免页面报错
    newsList.value = []
  }
}

// 处理统计数据点击
const handleStatsClick = (type) => {
  const routes = {
    orders: '/profile/orders',
    favorites: '/profile/favorites',
    coupons: '/profile/coupons',
    points: '/profile'
  }
  if (routes[type]) {
    router.push(routes[type])
  }
}

// 处理快捷操作点击
const handleQuickActionClick = (action) => {
  if (action.path) {
    router.push(action.path)
  } else if (action.id === 4) {
    // 分享功能
    handleShare()
  }
}

// 处理快捷操作更多
const handleQuickActionsClick = () => {
  router.push('/profile/settings')
}

// 处理公告点击
const handleNoticeClick = (notice) => {
  if (notice.linkUrl) {
    if (notice.linkType === 'page') {
      router.push(notice.linkUrl)
    } else {
      window.open(notice.linkUrl, notice.openType || '_self')
    }
  }
}

// 处理公告更多
const handleNoticesClick = () => {
  // 跳转到公告列表页（如果存在）
  toast.text('公告列表功能开发中')
}

// 处理推荐内容点击
const handleRecommendationClick = (item) => {
  if (item.linkUrl) {
    if (item.linkType === 'page') {
      router.push(item.linkUrl)
    } else {
      window.open(item.linkUrl, item.openType || '_self')
    }
  }
}

// 处理推荐内容更多
const handleRecommendationsClick = () => {
  // 跳转到推荐内容列表页（如果存在）
  toast.text('推荐内容列表功能开发中')
}

// 处理新闻点击
const handleNewsClick = (id) => {
  if (id) {
    router.push(`/news/${id}`)
  }
}

// 处理新闻更多
const handleNewsMoreClick = () => {
  router.push('/news')
}

// 处理欢迎点击
const handleWelcomeClick = () => {
  toast.success(t('home.welcomeMessage') || '欢迎使用H5应用')
}

// 处理功能模块点击
const handleFeaturesClick = () => {
  router.push('/profile/settings')
}

// 分享功能
const handleShare = () => {
  // 使用分享工具
  import('@/utils/share').then(({ share }) => {
    share('copy', {
      link: window.location.href,
      title: document.title
    })
  }).catch(error => {
    logger.error('分享功能加载失败:', error)
    toast.fail('分享功能暂不可用')
  })
}

// 处理消息点击
const handleMessageClick = () => {
  router.push('/message')
}

// 处理公告弹窗确认
const handleNoticeConfirm = async () => {
  if (currentNotice.value?.id) {
    try {
      // 调用API标记为已读
      await markNoticeRead(currentNotice.value.id)
    } catch (error) {
      logger.warn('标记公告已读失败:', error)
    }
    
    // 本地也标记为已读，不再显示
    const readNotices = localStorage.get('h5_read_notices', [])
    if (!readNotices.includes(currentNotice.value.id)) {
      readNotices.push(currentNotice.value.id)
      localStorage.set('h5_read_notices', readNotices)
    }
  }
}

// 处理公告弹窗关闭
const handleNoticeClose = () => {
  handleNoticeConfirm()
}

// 检查并显示弹窗公告
const checkAndShowPopupNotices = () => {
  if (popupNotices.value.length === 0) return
  
  const readNotices = localStorage.get('h5_read_notices', [])
  
  // 找到第一个未读的弹窗公告
  const unreadNotice = popupNotices.value.find(notice => !readNotices.includes(notice.id))
  
  if (unreadNotice) {
    currentNotice.value = unreadNotice
    showNoticePopup.value = true
  }
}

// 获取弹窗公告
const fetchPopupNotices = async () => {
  try {
    const res = await getPopupNotices()
    if (res) {
      const list = Array.isArray(res) ? res : (res.list || [])
      popupNotices.value = list
    }
  } catch (error) {
    logger.warn('获取弹窗公告失败:', error)
    popupNotices.value = []
  }
}

// 初始化
onMounted(async () => {
  // 如果已登录，获取统计数据和消息
  if (userStore.hasUserInfo) {
    const promises = [fetchStats()]
    if (messageStore && messageStore.fetchUnreadCount) {
      promises.push(messageStore.fetchUnreadCount())
    }
    await Promise.all(promises)
  }
  
  // 获取公告、推荐内容和新闻
  await Promise.all([
    fetchNotices(),
    fetchRecommendations(),
    fetchNews(),
    fetchPopupNotices()
  ])
  
  // 检查并显示弹窗公告
  checkAndShowPopupNotices()
})

// 监听未读消息数量变化
watch(() => messageStore?.unreadCount || 0, (newCount) => {
  if (newCount > 0 && userStore.hasUserInfo) {
    // 可以显示消息提示
  }
}, { immediate: false })
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 60px; /* 为TabBar留出空间 */
  position: relative;
}

/* 消息提示徽章 */
.home-message-badge {
  position: fixed;
  top: 10px;
  right: 10px;
  z-index: 1000;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 50%;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
  cursor: pointer;
  transition: transform 0.2s;
}

.home-message-badge:active {
  transform: scale(0.95);
}

.home-loading {
  padding: 10px;
}

.home-content {
  padding-bottom: 20px;
}

.home-logo {
  background: #fff;
  padding: 20px;
  margin-bottom: 10px;
}

.home-banner {
  margin-bottom: 10px;
}

.home-grid {
  margin-bottom: 10px;
}

/* 数据统计 */
.home-stats {
  margin-bottom: 10px;
}

.stats-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 500;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  padding: 16px;
}

.stats-item {
  text-align: center;
  cursor: pointer;
  transition: transform 0.2s;
}

.stats-item:active {
  transform: scale(0.95);
}

.stats-value {
  font-size: 20px;
  font-weight: bold;
  color: #1989fa;
  margin-bottom: 4px;
}

.stats-label {
  font-size: 12px;
  color: #969799;
}

/* 快捷操作 */
.home-quick-actions {
  margin-bottom: 10px;
}

.quick-actions-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  padding: 16px;
}

.quick-action-item {
  text-align: center;
  cursor: pointer;
  transition: transform 0.2s;
}

.quick-action-item:active {
  transform: scale(0.95);
}

.quick-action-icon {
  width: 40px;
  height: 40px;
  margin: 0 auto 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f7f8fa;
  border-radius: 50%;
  font-size: 20px;
}

.quick-action-label {
  font-size: 12px;
  color: #323233;
}

/* 公告 */
.home-notices {
  margin-bottom: 10px;
}

.home-notices :deep(.van-notice-bar) {
  margin-bottom: 8px;
}

/* 内容推荐 */
.home-news {
  margin-bottom: 10px;
}

.news-list {
  padding: 10px 0;
}

.news-item {
  display: flex;
  padding: 10px 16px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: background 0.2s;
}

.news-item:last-child {
  border-bottom: none;
}

.news-item:active {
  background: #f7f8fa;
}

.news-image {
  width: 100px;
  height: 75px;
  object-fit: cover;
  border-radius: 4px;
  margin-right: 12px;
  flex-shrink: 0;
}

.news-content {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.news-title {
  font-size: 15px;
  font-weight: 500;
  color: #323233;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  line-height: 1.4;
}

.news-meta {
  display: flex;
  gap: 10px;
  font-size: 12px;
  color: #969799;
}

.home-recommendations {
  margin-bottom: 10px;
}

.recommendations-list {
  padding: 0 16px 16px;
}

.recommendation-item {
  display: flex;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px solid #ebedf0;
  cursor: pointer;
  transition: background 0.2s;
}

.recommendation-item:last-child {
  border-bottom: none;
}

.recommendation-item:active {
  background: #f7f8fa;
}

.recommendation-image {
  width: 100px;
  height: 100px;
  flex-shrink: 0;
  border-radius: 8px;
  overflow: hidden;
  background: #f7f8fa;
}

.recommendation-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.recommendation-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.recommendation-title {
  font-size: 16px;
  font-weight: 500;
  color: #323233;
  margin-bottom: 8px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.recommendation-desc {
  font-size: 14px;
  color: #969799;
  margin-bottom: 8px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.recommendation-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 12px;
  color: #c8c9cc;
}

.recommendation-views {
  display: flex;
  align-items: center;
  gap: 4px;
}

.home-main {
  margin-top: 10px;
}
</style>
