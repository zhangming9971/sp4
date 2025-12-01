<template>
  <div class="reset-password-container">
    <div class="reset-password-header">
      <h2>{{ t('auth.resetPassword') }}</h2>
      <p class="subtitle">{{ t('auth.resetPasswordDesc') }}</p>
    </div>

    <van-form @submit="onSubmit">
      <van-cell-group inset>
        <van-field
          v-model="form.newPassword"
          type="password"
          name="newPassword"
          :label="t('system.newPassword')"
          :placeholder="t('auth.newPasswordPlaceholder')"
          :rules="passwordRules"
          clearable
        />
        <van-field
          v-model="form.confirmPassword"
          type="password"
          name="confirmPassword"
          :label="t('auth.confirmPassword')"
          :placeholder="t('auth.confirmPasswordPlaceholder')"
          :rules="confirmPasswordRules"
          clearable
        />
      </van-cell-group>

      <div style="margin: 16px;">
        <van-button round block type="primary" native-type="submit" :loading="loading">
          {{ t('auth.confirmReset') }}
        </van-button>
      </div>
    </van-form>

    <div class="login-link">
      <router-link to="/auth/login">{{ t('auth.rememberPassword') }}</router-link>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import toast from '@/utils/toast'
import { resetPassword } from '@/api/auth'
import { validatePassword } from '@/utils/validate'
import logger from '@/utils/logger'

const router = useRouter()
const route = useRoute()
const { t } = useI18n()

const form = ref({
  newPassword: '',
  confirmPassword: ''
})

const loading = ref(false)
const account = ref('')
const code = ref('')

// 密码验证规则
const passwordRules = computed(() => [
  { required: true, message: t('system.newPasswordRequired') },
  {
    validator: (value) => {
      const result = validatePassword(value)
      return result.valid || result.message
    }
  }
])

// 确认密码验证规则
const confirmPasswordRules = computed(() => [
  { required: true, message: t('auth.confirmPasswordRequired') },
  {
    validator: (value) => {
      if (value !== form.value.newPassword) {
        return t('auth.passwordMismatch')
      }
      return true
    }
  }
])

onMounted(() => {
  // 从路由参数获取账号和验证码
  account.value = route.query.account || ''
  code.value = route.query.code || ''

  if (!account.value || !code.value) {
    toast.fail(t('auth.missingParams'))
    router.push('/auth/forgot-password')
  }
})

// 提交表单
const onSubmit = async () => {
  loading.value = true

  try {
    const data = {
      ...(account.value.includes('@') ? { email: account.value } : { phone: account.value }),
      code: code.value,
      newPassword: form.value.newPassword,
      confirmPassword: form.value.confirmPassword
    }

    const res = await resetPassword(data)
    
    if (res && res.code === 200) {
      toast.success(t('auth.resetPasswordSuccess'))
      
      // 延迟跳转到登录页
      setTimeout(() => {
        router.push('/auth/login')
      }, 1500)
    }
  } catch (error) {
    logger.error('重置密码失败:', error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.reset-password-container {
  min-height: 100vh;
  background: #f5f5f5;
  padding: 40px 20px;
}

.reset-password-header {
  text-align: center;
  margin-bottom: 40px;
}

.reset-password-header h2 {
  font-size: 24px;
  color: #333;
  margin-bottom: 10px;
}

.subtitle {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
}

.login-link {
  text-align: center;
  margin-top: 20px;
}

.login-link a {
  color: #1989fa;
  font-size: 14px;
  text-decoration: none;
}
</style>

