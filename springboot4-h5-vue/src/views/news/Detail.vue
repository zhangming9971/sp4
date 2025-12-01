<template>
  <div class="news-detail-container">
    <van-nav-bar :title="t('news.detail')" left-arrow @click-left="$router.back()" fixed />

    <div v-if="loading" class="news-detail-loading">
      <van-loading type="spinner" vertical>{{ t('common.loading') }}</van-loading>
    </div>

    <div v-else-if="news" class="news-detail-content">
      <!-- 新闻标题 -->
      <div class="news-detail-header">
        <h1 class="news-detail-title">{{ news.title }}</h1>
        <div v-if="news.subtitle" class="news-detail-subtitle">{{ news.subtitle }}</div>
        <div class="news-detail-meta">
          <div class="news-detail-meta-item">
            <van-icon name="user-o" />
            <span>{{ news.author || t('news.anonymous') }}</span>
          </div>
          <div class="news-detail-meta-item">
            <van-icon name="clock-o" />
            <span>{{ formatTime(news.publishTime) }}</span>
          </div>
          <div class="news-detail-meta-item">
            <van-icon name="eye-o" />
            <span>{{ news.viewCount || 0 }} {{ t('news.views') }}</span>
          </div>
        </div>
        <div v-if="news.categoryName" class="news-detail-category">
          <van-tag type="primary">{{ news.categoryName }}</van-tag>
        </div>
      </div>

      <!-- 封面图片 -->
      <div v-if="news.coverImage" class="news-detail-cover">
        <img v-lazy="news.coverImage" :alt="news.title" />
      </div>

      <!-- 新闻内容 -->
      <div class="news-detail-body">
        <div v-if="news.summary" class="news-detail-summary">{{ news.summary }}</div>
        <div class="news-detail-text" v-html="news.content"></div>
      </div>

      <!-- 操作栏 -->
      <div class="news-detail-actions">
        <van-button
          :icon="liked ? 'good-job' : 'good-job-o'"
          :type="liked ? 'primary' : 'default'"
          @click="handleLike"
        >
          {{ news.likeCount || 0 }}
        </van-button>
        <van-button icon="share-o" @click="handleShare">
          {{ t('common.share') }}
        </van-button>
      </div>

      <!-- 相关新闻 -->
      <div v-if="relatedNewsList.length > 0" class="news-detail-related">
        <div class="related-title">{{ t('news.related') }}</div>
        <div
          v-for="item in relatedNewsList"
          :key="item.id"
          class="related-item"
          @click="handleRelatedClick(item.id)"
        >
          <div class="related-item-content">
            <div class="related-item-title">{{ item.title }}</div>
            <div class="related-item-meta">
              <span>{{ formatTime(item.publishTime) }}</span>
              <span>{{ item.viewCount || 0 }} {{ t('news.views') }}</span>
            </div>
          </div>
          <img
            v-if="item.coverImage"
            v-lazy="item.coverImage"
            class="related-item-image"
          />
        </div>
      </div>
    </div>

    <div v-else class="news-detail-error">
      <van-empty :description="t('news.notFound')" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import toast from '@/utils/toast'
import dialog from '@/utils/dialog'
import { getNewsDetail, getRelatedNewsList, likeNews } from '@/api/news'
import { formatDate } from '@/utils/format'
import logger from '@/utils/logger'
import { copyShareLink } from '@/utils/share'

const route = useRoute()
const router = useRouter()
const { t } = useI18n()

const news = ref(null)
const relatedNewsList = ref([])
const loading = ref(true)
const liked = ref(false)

// 格式化时间
const formatTime = (time) => {
  if (!time) return ''
  return formatDate(time, 'YYYY-MM-DD HH:mm')
}

// 加载新闻详情
const loadNewsDetail = async () => {
  const id = route.params.id
  if (!id) {
    toast.fail(t('news.invalidId'))
    router.back()
    return
  }

  loading.value = true
  try {
    const res = await getNewsDetail(id)
    if (res && res.code === 200 && res.data) {
      news.value = res.data
      
      // 加载相关新闻
      if (news.value.categoryId) {
        loadRelatedNews()
      }
    } else {
      toast.fail(res?.message || t('news.notFound'))
      router.back()
    }
  } catch (error) {
    logger.error('加载新闻详情失败:', error)
    toast.fail(t('news.loadFailed'))
    router.back()
  } finally {
    loading.value = false
  }
}

// 加载相关新闻
const loadRelatedNews = async () => {
  try {
    const res = await getRelatedNewsList(route.params.id, 5)
    if (res && res.code === 200 && res.data) {
      relatedNewsList.value = res.data || []
    }
  } catch (error) {
    logger.error('加载相关新闻失败:', error)
  }
}

// 点赞
const handleLike = async () => {
  if (liked.value) {
    toast.text(t('news.alreadyLiked'))
    return
  }

  try {
    const res = await likeNews(route.params.id)
    if (res && res.code === 200 && res.data) {
      liked.value = true
      if (news.value) {
        news.value.likeCount = res.data.likeCount || news.value.likeCount + 1
      }
      toast.success(t('news.likeSuccess'))
    }
  } catch (error) {
    logger.error('点赞失败:', error)
  }
}

// 分享
const handleShare = () => {
  const shareUrl = window.location.href
  const shareTitle = news.value?.title || ''
  const shareDesc = news.value?.summary || ''
  const shareImg = news.value?.coverImage || ''
  
  // 显示分享选项（可以扩展为分享面板）
  dialog.confirm({
    title: t('common.share'),
    message: t('news.shareTip'),
    confirmButtonText: t('common.copyLink'),
    cancelButtonText: t('common.cancel')
  }).then(() => {
    // 复制链接
    copyShareLink(shareUrl)
  }).catch(() => {
    // 取消
  })
}

// 点击相关新闻
const handleRelatedClick = (id) => {
  router.push(`/news/${id}`)
  // 重新加载当前页面数据
  loadNewsDetail()
}

onMounted(() => {
  loadNewsDetail()
})
</script>

<style scoped>
.news-detail-container {
  min-height: 100vh;
  background: #f5f5f5;
  padding-top: 46px; /* 导航栏高度 */
}

.news-detail-loading,
.news-detail-error {
  padding: 50px 20px;
  text-align: center;
}

.news-detail-content {
  background: #fff;
  margin-bottom: 20px;
}

.news-detail-header {
  padding: 20px;
  border-bottom: 1px solid #f0f0f0;
}

.news-detail-title {
  font-size: 20px;
  font-weight: bold;
  color: #323233;
  line-height: 1.5;
  margin-bottom: 10px;
}

.news-detail-subtitle {
  font-size: 14px;
  color: #969799;
  margin-bottom: 15px;
}

.news-detail-meta {
  display: flex;
  gap: 15px;
  margin-bottom: 15px;
  font-size: 12px;
  color: #969799;
}

.news-detail-meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.news-detail-category {
  margin-top: 10px;
}

.news-detail-cover {
  width: 100%;
  margin-bottom: 20px;
}

.news-detail-cover img {
  width: 100%;
  height: auto;
  display: block;
}

.news-detail-body {
  padding: 20px;
}

.news-detail-summary {
  font-size: 16px;
  color: #646566;
  line-height: 1.8;
  margin-bottom: 20px;
  padding: 15px;
  background: #f7f8fa;
  border-left: 3px solid #1989fa;
  border-radius: 4px;
}

.news-detail-text {
  font-size: 16px;
  color: #323233;
  line-height: 1.8;
  word-wrap: break-word;
}

.news-detail-text :deep(img) {
  max-width: 100%;
  height: auto;
  margin: 10px 0;
  border-radius: 4px;
}

.news-detail-text :deep(p) {
  margin-bottom: 15px;
}

.news-detail-text :deep(h1),
.news-detail-text :deep(h2),
.news-detail-text :deep(h3) {
  margin-top: 20px;
  margin-bottom: 10px;
  font-weight: bold;
}

.news-detail-actions {
  display: flex;
  gap: 10px;
  padding: 15px 20px;
  background: #fff;
  border-top: 1px solid #f0f0f0;
  position: sticky;
  bottom: 0;
  z-index: 10;
}

.news-detail-actions .van-button {
  flex: 1;
}

.news-detail-related {
  background: #fff;
  padding: 20px;
  margin-top: 10px;
}

.related-title {
  font-size: 18px;
  font-weight: bold;
  color: #323233;
  margin-bottom: 15px;
}

.related-item {
  display: flex;
  padding: 15px 0;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
}

.related-item:last-child {
  border-bottom: none;
}

.related-item-content {
  flex: 1;
  min-width: 0;
  margin-right: 10px;
}

.related-item-title {
  font-size: 15px;
  color: #323233;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.related-item-meta {
  font-size: 12px;
  color: #969799;
  display: flex;
  gap: 10px;
}

.related-item-image {
  width: 80px;
  height: 60px;
  object-fit: cover;
  border-radius: 4px;
  flex-shrink: 0;
}
</style>

