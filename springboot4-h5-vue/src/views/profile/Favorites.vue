<template>
  <div class="favorites-container">
    <van-nav-bar :title="t('profile.favorites')" left-arrow @click-left="$router.back()" />
    
    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <van-loading v-if="loading && favoriteList.length === 0" type="spinner" vertical>
        {{ t('common.loading') }}
      </van-loading>
      <Empty v-else-if="favoriteList.length === 0" :description="t('favorite.noFavorite')" />
      <van-list
        v-else
        v-model:loading="loading"
        :finished="finished"
        :finished-text="t('common.noMore')"
        @load="loadMore"
      >
        <van-cell
          v-for="item in favoriteList"
          :key="item.id"
          :title="item.title"
          :label="item.createTime"
          is-link
          @click="handleFavoriteClick(item)"
        >
          <template #right-icon>
            <van-icon name="delete" @click.stop="handleDelete(item)" />
          </template>
        </van-cell>
      </van-list>
    </van-pull-refresh>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import toast from '@/utils/toast'
import dialog from '@/utils/dialog'
import { getFavoriteList, removeFavorite } from '@/api/favorite'
import Empty from '@/components/Empty.vue'
import logger from '@/utils/logger'

const router = useRouter()
const { t } = useI18n()

const refreshing = ref(false)
const loading = ref(false)
const finished = ref(false)
const favoriteList = ref([])
const page = ref(1)
const pageSize = ref(20)

// 加载收藏列表
const loadFavorites = async () => {
  loading.value = true

  try {
    const res = await getFavoriteList({
      page: page.value,
      size: pageSize.value
    })

    if (res && res.code === 200 && res.data) {
      const list = res.data.list || res.data || []
      if (page.value === 1) {
        favoriteList.value = list
      } else {
        favoriteList.value.push(...list)
      }

      if (list.length < pageSize.value) {
        finished.value = true
      }
    }
  } catch (error) {
    logger.error('加载收藏失败:', error)
  } finally {
    loading.value = false
  }
}

// 加载更多
const loadMore = async () => {
  if (finished.value) return
  page.value++
  await loadFavorites()
}

// 刷新
const onRefresh = async () => {
  refreshing.value = true
  page.value = 1
  finished.value = false
  await loadFavorites()
  refreshing.value = false
}

// 点击收藏
const handleFavoriteClick = (item) => {
  // 根据类型跳转
  logger.debug('点击收藏:', item)
}

// 删除收藏
const handleDelete = async (item) => {
  try {
    await dialog.confirm({
      title: t('common.confirm'),
      message: t('favorite.deleteConfirm')
    })

    await removeFavorite(item.id)
    toast.success(t('favorite.deleted'))
    await loadFavorites()
  } catch (error) {
    if (error !== 'cancel') {
      logger.error('删除收藏失败:', error)
    }
  }
}

onMounted(() => {
  loadFavorites()
})
</script>

<style scoped>
.favorites-container {
  min-height: 100vh;
  background: #f5f5f5;
}
</style>

