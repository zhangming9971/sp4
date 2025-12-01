<template>
  <div class="forgot-password-container">
    <div class="forgot-password-header">
      <h2>{{ t('auth.forgotPassword') }}</h2>
      <p class="subtitle">{{ t('auth.forgotPasswordDesc') }}</p>
    </div>

    <van-form @submit="onSubmit">
      <van-cell-group inset>
        <van-field
          v-model="form.account"
          name="account"
          :label="t('auth.account')"
          :placeholder="t('auth.accountPlaceholder')"
          :rules="accountRules"
          clearable
        />
        <van-field
          v-model="form.code"
          name="code"
          :label="t('auth.verifyCode')"
          :placeholder="t('auth.codePlaceholder')"
          :rules="codeRules"
          clearable
        >
          <template #button>
            <van-button
              size="small"
              type="primary"
              :disabled="!canSendCode || countdown > 0"
              @click="sendCode"
            >
              {{ countdown > 0 ? t('auth.countdownRetry', { count: countdown }) : t('auth.sendCode') }}
            </van-button>
          </template>
        </van-field>
      </van-cell-group>

      <div style="margin: 16px;">
        <van-button round block type="primary" native-type="submit" :loading="loading">
          {{ t('common.next') }}
        </van-button>
      </div>
    </van-form>

    <div class="login-link">
      <router-link to="/auth/login">{{ t('auth.rememberPassword') }}</router-link>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import toast from '@/utils/toast'
import { sendResetCode, verifyResetCode } from '@/api/auth'
import { validateEmail, validatePhone } from '@/utils/validate'
import logger from '@/utils/logger'

const router = useRouter()
const { t } = useI18n()

const form = ref({
  account: '',
  code: ''
})

const loading = ref(false)
const countdown = ref(0)
const canSendCode = computed(() => {
  const account = form.value.account.trim()
  return account && (validateEmail(account) || validatePhone(account))
})

// 账号验证规则
const accountRules = computed(() => [
  { required: true, message: t('auth.accountRequired') },
  {
    validator: (value) => {
      if (!value) return true
      return validateEmail(value) || validatePhone(value) || t('auth.accountInvalid')
    }
  }
])

// 验证码规则
const codeRules = computed(() => [
  { required: true, message: t('auth.codeRequired') },
  { pattern: /^\d{4,6}$/, message: t('auth.codeInvalid') }
])

// 发送验证码
const sendCode = async () => {
  if (!canSendCode.value) {
    toast.fail(t('auth.accountInvalid'))
    return
  }

  const account = form.value.account.trim()
  const data = validateEmail(account) 
    ? { email: account }
    : { phone: account }

  try {
    await sendResetCode(data)
    toast.success(t('auth.codeSent'))
    
    // 开始倒计时
    countdown.value = 60
    const timer = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) {
        clearInterval(timer)
      }
    }, 1000)
  } catch (error) {
    logger.error('发送验证码失败:', error)
  }
}

// 提交表单
const onSubmit = async () => {
  loading.value = true

  try {
    const account = form.value.account.trim()
    const verifyData = {
      ...(validateEmail(account) ? { email: account } : { phone: account }),
      code: form.value.code
    }

    const res = await verifyResetCode(verifyData)
    
    if (res && res.code === 200) {
      // 验证成功，跳转到重置密码页面
      router.push({
        path: '/auth/reset-password',
        query: {
          account: account,
          code: form.value.code
        }
      })
    }
  } catch (error) {
    logger.error('验证失败:', error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.forgot-password-container {
  min-height: 100vh;
  background: #f5f5f5;
  padding: 40px 20px;
}

.forgot-password-header {
  text-align: center;
  margin-bottom: 40px;
}

.forgot-password-header h2 {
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

