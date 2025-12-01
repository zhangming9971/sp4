<template>
  <div class="news-container">
    <van-nav-bar :title="t('news.title')" fixed>
      <template #right>
        <van-icon name="search" size="18" @click="handleSearch" />
      </template>
    </van-nav-bar>

    <div class="news-content">
      <!-- 分类标签 -->
      <div class="news-categories">
        <van-tabs v-model:active="activeCategory" @change="handleCategoryChange" sticky>
          <van-tab :title="t('news.all')" :name="0" />
          <van-tab
            v-for="category in categories"
            :key="category.id"
            :title="category.name"
            :name="category.id"
          />
        </van-tabs>
      </div>

      <!-- 置顶新闻 -->
      <div v-if="topNewsList.length > 0" class="news-top">
        <van-swipe :autoplay="3000" indicator-color="#1989fa">
          <van-swipe-item v-for="news in topNewsList" :key="news.id">
            <div class="top-news-item" @click="handleNewsClick(news.id)">
              <img v-if="news.coverImage" v-lazy="news.coverImage" class="top-news-image" />
              <div class="top-news-content">
                <div class="top-news-title">{{ news.title }}</div>
                <div class="top-news-meta">
                  <span>{{ formatTime(news.publishTime) }}</span>
                  <span>{{ news.viewCount || 0 }} {{ t('news.views') }}</span>
                </div>
              </div>
            </div>
          </van-swipe-item>
        </van-swipe>
      </div>

      <!-- 新闻列表 -->
      <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
        <van-list
          v-model:loading="loading"
          :finished="finished"
          :finished-text="t('common.noMore')"
          @load="onLoad"
        >
          <div
            v-for="news in newsList"
            :key="news.id"
            class="news-item"
            @click="handleNewsClick(news.id)"
          >
            <div class="news-item-content">
              <div class="news-item-title">{{ news.title }}</div>
              <div v-if="news.subtitle" class="news-item-subtitle">{{ news.subtitle }}</div>
              <div class="news-item-meta">
                <span class="news-item-category">{{ news.categoryName || t('news.uncategorized') }}</span>
                <span class="news-item-time">{{ formatTime(news.publishTime) }}</span>
                <span class="news-item-views">{{ news.viewCount || 0 }} {{ t('news.views') }}</span>
              </div>
            </div>
            <img
              v-if="news.coverImage"
              v-lazy="news.coverImage"
              class="news-item-image"
            />
          </div>
        </van-list>
      </van-pull-refresh>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { getNewsList, getTopNewsList } from '@/api/news'
import { formatDate } from '@/utils/format'
import logger from '@/utils/logger'

const router = useRouter()
const { t } = useI18n()

const activeCategory = ref(0)
const categories = ref([
  { id: 1, name: '综合新闻' },
  { id: 2, name: '科技资讯' },
  { id: 3, name: '财经新闻' },
  { id: 4, name: '娱乐新闻' },
  { id: 5, name: '体育新闻' }
])

const newsList = ref([])
const topNewsList = ref([])
const loading = ref(false)
const finished = ref(false)
const refreshing = ref(false)
const page = ref(1)
const size = ref(10)

// 格式化时间
const formatTime = (time) => {
  if (!time) return ''
  return formatDate(time, 'MM-DD HH:mm')
}

// 加载新闻列表
const loadNewsList = async (reset = false) => {
  if (loading.value) return

  loading.value = true
  try {
    const params = {
      page: reset ? 1 : page.value,
      size: size.value
    }

    if (activeCategory.value > 0) {
      params.categoryId = activeCategory.value
    }

    const res = await getNewsList(params)
    if (res && res.code === 200 && res.data) {
      const list = res.data.list || res.data.records || []
      if (reset) {
        newsList.value = list
        page.value = 2
      } else {
        newsList.value.push(...list)
        page.value++
      }

      // 判断是否加载完成
      if (list.length < size.value) {
        finished.value = true
      }
    }
  } catch (error) {
    logger.error('加载新闻列表失败:', error)
  } finally {
    loading.value = false
    refreshing.value = false
  }
}

// 加载置顶新闻
const loadTopNews = async () => {
  try {
    const res = await getTopNewsList(5)
    if (res && res.code === 200 && res.data) {
      topNewsList.value = res.data || []
    }
  } catch (error) {
    logger.error('加载置顶新闻失败:', error)
  }
}

// 下拉刷新
const onRefresh = () => {
  finished.value = false
  page.value = 1
  loadTopNews()
  loadNewsList(true)
}

// 上拉加载
const onLoad = () => {
  loadNewsList()
}

// 分类切换
const handleCategoryChange = () => {
  finished.value = false
  page.value = 1
  loadNewsList(true)
}

// 点击新闻
const handleNewsClick = (id) => {
  router.push(`/news/${id}`)
}

// 搜索
const handleSearch = () => {
  router.push({
    path: '/search',
    query: { type: 'news' }
  })
}

onMounted(() => {
  loadTopNews()
  loadNewsList(true)
})
</script>

<style scoped>
.news-container {
  min-height: 100vh;
  background: #f5f5f5;
  padding-top: 46px; /* 导航栏高度 */
}

.news-content {
  padding-bottom: 20px;
}

.news-categories {
  background: #fff;
  margin-bottom: 10px;
}

.news-top {
  margin-bottom: 10px;
  background: #fff;
  padding: 10px;
}

.top-news-item {
  position: relative;
  height: 180px;
  border-radius: 8px;
  overflow: hidden;
}

.top-news-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.top-news-content {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: linear-gradient(to top, rgba(0, 0, 0, 0.7), transparent);
  padding: 15px;
  color: #fff;
}

.top-news-title {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.top-news-meta {
  font-size: 12px;
  opacity: 0.9;
  display: flex;
  gap: 15px;
}

.news-item {
  display: flex;
  padding: 15px;
  background: #fff;
  margin-bottom: 10px;
  cursor: pointer;
  transition: background 0.2s;
}

.news-item:active {
  background: #f7f8fa;
}

.news-item-content {
  flex: 1;
  min-width: 0;
  margin-right: 10px;
}

.news-item-title {
  font-size: 16px;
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

.news-item-subtitle {
  font-size: 14px;
  color: #969799;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
}

.news-item-meta {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 12px;
  color: #969799;
}

.news-item-category {
  padding: 2px 6px;
  background: #f0f0f0;
  border-radius: 4px;
  color: #1989fa;
}

.news-item-image {
  width: 100px;
  height: 75px;
  object-fit: cover;
  border-radius: 4px;
  flex-shrink: 0;
}
</style>

