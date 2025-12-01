<template>
  <div class="addresses-container">
    <van-nav-bar :title="t('profile.addresses')" left-arrow @click-left="$router.back()">
      <template #right>
        <van-icon name="plus" @click="handleAdd" />
      </template>
    </van-nav-bar>
    
    <van-loading v-if="loading && addressList.length === 0" type="spinner" vertical>
      {{ t('common.loading') }}
    </van-loading>
    <Empty v-else-if="addressList.length === 0" :description="t('address.noAddress')" />
    <van-list v-else>
      <van-cell
        v-for="item in addressList"
        :key="item.id"
        :title="item.name"
        :label="`${item.phone} | ${item.fullAddress}`"
        :value="item.isDefault ? t('address.default') : ''"
        is-link
        @click="handleEdit(item)"
      >
        <template #right-icon>
          <van-icon name="edit" @click.stop="handleEdit(item)" />
        </template>
      </van-cell>
    </van-list>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { getAddressList } from '@/api/address'
import Empty from '@/components/Empty.vue'
import logger from '@/utils/logger'

const router = useRouter()
const { t } = useI18n()

const loading = ref(false)
const addressList = ref([])

// 加载地址列表
const loadAddresses = async () => {
  loading.value = true

  try {
    const res = await getAddressList()
    if (res && res.code === 200 && res.data) {
      addressList.value = res.data.list || res.data || []
    }
  } catch (error) {
    logger.error('加载地址失败:', error)
  } finally {
    loading.value = false
  }
}

// 添加地址
const handleAdd = () => {
  router.push('/address/add')
}

// 编辑地址
const handleEdit = (item) => {
  router.push(`/address/edit/${item.id}`)
}

onMounted(() => {
  loadAddresses()
})
</script>

<style scoped>
.addresses-container {
  min-height: 100vh;
  background: #f5f5f5;
}
</style>

