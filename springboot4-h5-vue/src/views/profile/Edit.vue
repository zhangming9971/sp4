<template>
  <div class="edit-container">
    <van-nav-bar :title="t('profile.edit')" left-arrow @click-left="$router.back()" />

    <van-form @submit="onSubmit" class="edit-form">
      <van-cell-group inset>
        <van-field
          v-model="form.nickname"
          name="nickname"
          :label="t('profile.nickname')"
          :placeholder="t('profile.nicknamePlaceholder')"
          clearable
        />
        <van-field
          v-model="form.email"
          name="email"
          :label="t('profile.email')"
          :placeholder="t('profile.emailPlaceholder')"
          clearable
        />
        <van-field
          v-model="form.phone"
          name="phone"
          :label="t('profile.phone')"
          :placeholder="t('profile.phonePlaceholder')"
          clearable
        />
        <van-field
          v-model="form.realName"
          name="realName"
          :label="t('profile.realName')"
          :placeholder="t('profile.realNamePlaceholder')"
          clearable
        />
        <van-field
          v-model="form.idCard"
          name="idCard"
          :label="t('profile.idCard')"
          :placeholder="t('profile.idCardPlaceholder')"
          clearable
        />
        <van-field
          v-model="form.address"
          name="address"
          :label="t('profile.address')"
          :placeholder="t('profile.addressPlaceholder')"
          clearable
        />
      </van-cell-group>

      <div class="edit-button-wrapper">
        <van-button
          round
          block
          type="primary"
          native-type="submit"
          :loading="loading"
          :loading-text="t('common.saving')"
        >
          {{ t('common.save') }}
        </van-button>
      </div>
    </van-form>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import toast from '@/utils/toast'
import { useUserStore } from '@/stores/user'
import { updateUserInfo } from '@/api/user'
import logger from '@/utils/logger'

const { t } = useI18n()
const userStore = useUserStore()

const form = ref({
  nickname: '',
  email: '',
  phone: '',
  realName: '',
  idCard: '',
  address: ''
})

const loading = ref(false)

// 初始化表单数据
onMounted(() => {
  if (userStore.userInfo) {
    form.value = {
      nickname: userStore.nickname || '',
      email: userStore.email || '',
      phone: userStore.phone || '',
      realName: userStore.realName || '',
      idCard: userStore.idCard || '',
      address: userStore.address || ''
    }
  } else {
    // 如果没有用户信息，先获取
    userStore.fetchUserInfo().then(() => {
      if (userStore.userInfo) {
        form.value = {
          nickname: userStore.nickname || '',
          email: userStore.email || '',
          phone: userStore.phone || '',
          realName: userStore.realName || '',
          idCard: userStore.idCard || '',
          address: userStore.address || ''
        }
      }
    })
  }
})

const onSubmit = async () => {
  loading.value = true

  try {
    const res = await userStore.updateUserInfo(form.value)
    
    if (res && res.code === 200) {
      toast.success(t('common.saveSuccess'))
      
      // 返回上一页
      setTimeout(() => {
        window.history.back()
      }, 1000)
    } else {
      toast.fail(res?.message || t('common.saveFailed'))
    }
  } catch (error) {
    logger.error('保存错误:', error)
    toast.fail(error.message || t('common.saveFailed'))
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.edit-container {
  min-height: 100vh;
  background: #f5f5f5;
}

.edit-form {
  padding: 20px 0;
}

.edit-button-wrapper {
  padding: 20px 16px;
}
</style>

