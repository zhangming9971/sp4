<template>
  <div class="login-container" :style="containerStyle">
    <div v-if="loginPageConfig?.showLogo !== false" class="login-header">
      <Logo v-if="!loginPageConfig?.logoUrl" />
      <img v-else v-lazy="loginPageConfig.logoUrl" alt="Logo" class="login-logo" />
    </div>
    
    <van-form @submit="onSubmit" class="login-form">
      <!-- 登录方式切换（如果支持多种方式） -->
      <div v-if="hasMultipleLoginTypes" class="login-type-tabs">
        <van-tabs v-model:active="loginType" @change="handleLoginTypeChange" animated>
          <van-tab v-if="showPasswordLogin" name="password" title="密码登录" />
          <van-tab v-if="showSmsLogin" name="sms" title="短信登录" />
          <van-tab v-if="showEmailLogin" name="email" title="邮箱登录" />
        </van-tabs>
      </div>

      <van-cell-group inset>
        <van-field
          v-model="loginForm.account"
          name="account"
          type="text"
          :label="accountLabel"
          :placeholder="accountPlaceholder"
          :rules="accountRules"
          clearable
          autocomplete="username"
          input-align="left"
        />
        
        <!-- 密码输入（密码登录时显示） -->
        <van-field
          v-if="loginType === 'password'"
          v-model="loginForm.password"
          type="password"
          name="password"
          label="密码"
          placeholder="请输入密码"
          :rules="passwordRules"
          clearable
          autocomplete="current-password"
          input-align="left"
        />

        <!-- 验证码输入（短信登录时显示） -->
        <VerifyCode
          v-if="loginType === 'sms'"
          v-model="loginForm.code"
          name="code"
          label="验证码"
          placeholder="请输入验证码"
          :can-send="canSendSmsCode"
          :send-code="sendSmsLoginCodeHandler"
          :send-button-text="sendingCode ? '发送中...' : '发送验证码'"
        />

        <!-- 验证码输入（邮箱登录时显示） -->
        <VerifyCode
          v-if="loginType === 'email'"
          v-model="loginForm.code"
          name="code"
          label="验证码"
          placeholder="请输入验证码"
          :can-send="canSendEmailCode"
          :send-code="sendEmailLoginCodeHandler"
          :send-button-text="sendingCode ? '发送中...' : '发送验证码'"
        />
      </van-cell-group>

      <!-- 协议勾选（如果配置要求） -->
      <div v-if="agreementConfig?.requireAgreementOnLogin" class="agreement-section">
        <van-checkbox v-model="agreedToTerms" :rules="[{ required: true, message: '请先同意用户协议和隐私政策' }]">
          <span class="agreement-text">
            我已阅读并同意
            <router-link to="/agreement/user" class="agreement-link" target="_blank">
              《{{ agreementConfig?.userAgreement?.title || '用户协议' }}》
            </router-link>
            和
            <router-link to="/agreement/privacy" class="agreement-link" target="_blank">
              《{{ agreementConfig?.privacyPolicy?.title || '隐私政策' }}》
            </router-link>
          </span>
        </van-checkbox>
      </div>

      <div class="login-options">
        <van-checkbox v-model="rememberMe">记住我</van-checkbox>
        <router-link to="/auth/forgot-password" class="forgot-password">忘记密码？</router-link>
      </div>

      <div class="login-button-wrapper">
        <van-button
          round
          block
          type="primary"
          native-type="submit"
          :loading="loading"
          loading-text="登录中..."
        >
          登录
        </van-button>
      </div>

      <div class="login-register-link">
        <span>还没有账号？</span>
        <router-link to="/auth/register" class="register-link">立即注册</router-link>
      </div>
    </van-form>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { useAuth } from '@/composables/useAuth'
import { useConfigStore } from '@/stores/config'
import { login, loginBySms, loginByEmail, sendLoginCode, sendEmailLoginCode } from '@/api/auth'
import { getLoginPageConfig, getAgreementConfig } from '@/api/config'
import Logo from '@/components/Logo.vue'
import VerifyCode from '@/components/VerifyCode.vue'
import { validateEmail, validatePhone } from '@/utils/validate'
import toast from '@/utils/toast'
import logger from '@/utils/logger'

const router = useRouter()
const route = useRoute()
const { t } = useI18n()
const { login: loginAction } = useAuth()
const configStore = useConfigStore()

// 登录方式：password（密码登录）、sms（短信验证码登录）、email（邮箱验证码登录）
const loginType = ref('password')

const loginForm = ref({
  account: '',
  password: '',
  code: ''
})

const rememberMe = ref(false)
const loading = ref(false)
const sendingCode = ref(false)
const agreedToTerms = ref(false)
const loginPageConfig = ref(null)
const agreementConfig = ref(null)

// 从配置获取登录配置
const loginConfig = computed(() => configStore.loginConfigData)

// 支持的登录方式
const supportedLoginTypes = computed(() => {
  if (!loginConfig.value) return ['username', 'email', 'phone']
  const config = loginConfig.value
  const types = []
  if (config.enableUsernameLogin !== false && config.enableUsernameLogin !== 0) types.push('username')
  if (config.enableEmailLogin !== false && config.enableEmailLogin !== 0) types.push('email')
  if (config.enablePasswordLogin !== false && config.enablePasswordLogin !== 0) types.push('phone')
  if (config.enableSmsLogin !== false && config.enableSmsLogin !== 0) types.push('sms')
  if (types.length === 0) {
    types.push('username')
    types.push('phone')
  }
  return types
})

// 是否显示密码登录
const showPasswordLogin = computed(() => {
  return supportedLoginTypes.value.some(type => ['username', 'email', 'phone'].includes(type))
})

// 是否显示短信验证码登录
const showSmsLogin = computed(() => {
  return supportedLoginTypes.value.includes('sms')
})

// 是否显示邮箱登录
const showEmailLogin = computed(() => {
  return supportedLoginTypes.value.includes('email')
})

// 是否有多种登录方式
const hasMultipleLoginTypes = computed(() => {
  return [showPasswordLogin.value, showSmsLogin.value, showEmailLogin.value].filter(Boolean).length > 1
})

// 账号输入框标签
const accountLabel = computed(() => {
  if (loginType.value === 'sms') return '手机号'
  if (loginType.value === 'email') return '邮箱'
  return '账号'
})

// 账号输入框占位符
const accountPlaceholder = computed(() => {
  if (loginType.value === 'sms') return '请输入手机号'
  if (loginType.value === 'email') return '请输入邮箱'
  if (supportedLoginTypes.value.length === 1) {
    const type = supportedLoginTypes.value[0]
    const placeholders = {
      username: '请输入用户名',
      email: '请输入邮箱',
      phone: '请输入手机号'
    }
    return placeholders[type] || '请输入账号'
  }
  return '请输入用户名/邮箱/手机号'
})

// 账号验证规则
const accountRules = computed(() => {
  const rules = [{ required: true, message: `请输入${accountLabel.value}` }]
  
  if (loginType.value === 'sms') {
    rules.push({
      validator: (value) => {
        if (!value) return true
        return validatePhone(value) || '请输入正确的手机号'
      },
      trigger: 'onBlur'
    })
  } else if (loginType.value === 'email') {
    rules.push({
      validator: (value) => {
        if (!value) return true
        return validateEmail(value) || '请输入正确的邮箱'
      },
      trigger: 'onBlur'
    })
  } else if (loginType.value === 'password' && supportedLoginTypes.value.length === 1) {
    const type = supportedLoginTypes.value[0]
    if (type === 'email') {
      rules.push({
        validator: (value) => {
          if (!value) return true
          return validateEmail(value) || '请输入正确的邮箱'
        },
        trigger: 'onBlur'
      })
    } else if (type === 'phone') {
      rules.push({
        validator: (value) => {
          if (!value) return true
          return validatePhone(value) || '请输入正确的手机号'
        },
        trigger: 'onBlur'
      })
    }
  }
  
  return rules
})

// 密码验证规则
const passwordRules = computed(() => {
  return [
    { required: true, message: '请输入密码' },
    { min: 6, message: '密码长度至少6位', trigger: 'onBlur' }
  ]
})

// 是否可以发送短信验证码
const canSendSmsCode = computed(() => {
  if (loginType.value !== 'sms') return false
  return validatePhone(loginForm.value.account)
})

// 是否可以发送邮箱验证码
const canSendEmailCode = computed(() => {
  if (loginType.value !== 'email') return false
  return validateEmail(loginForm.value.account)
})

// 发送短信登录验证码
const sendSmsLoginCodeHandler = async () => {
  if (!canSendSmsCode.value) {
    toast.fail('请输入正确的手机号')
    return
  }

  sendingCode.value = true
  try {
    await sendLoginCode({ phone: loginForm.value.account })
    toast.success('验证码已发送')
  } catch (error) {
    logger.error('发送验证码失败:', error)
  } finally {
    sendingCode.value = false
  }
}

// 发送邮箱登录验证码
const sendEmailLoginCodeHandler = async () => {
  if (!canSendEmailCode.value) {
    toast.fail('请输入正确的邮箱')
    return
  }

  sendingCode.value = true
  try {
    await sendEmailLoginCode({ email: loginForm.value.account })
    toast.success('验证码已发送')
  } catch (error) {
    logger.error('发送验证码失败:', error)
  } finally {
    sendingCode.value = false
  }
}

// 容器样式（支持背景图片和背景颜色）
const containerStyle = computed(() => {
  const style = {}
  if (loginPageConfig.value?.backgroundImageUrl) {
    style.backgroundImage = `url(${loginPageConfig.value.backgroundImageUrl})`
    style.backgroundSize = 'cover'
    style.backgroundPosition = 'center'
    style.backgroundRepeat = 'no-repeat'
  } else if (loginPageConfig.value?.backgroundColor) {
    style.backgroundColor = loginPageConfig.value.backgroundColor
  } else {
    style.background = 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
  }
  return style
})

// 提交登录
const onSubmit = async () => {
  // 检查协议同意
  if (agreementConfig.value?.requireAgreementOnLogin && !agreedToTerms.value) {
    toast.text('请先同意用户协议和隐私政策')
    return
  }

  if (!loginForm.value.account) {
    toast.text('请输入账号')
    return
  }

  if (loginType.value === 'password') {
    if (!loginForm.value.password) {
      toast.text('请输入密码')
      return
    }
  } else if (loginType.value === 'sms' || loginType.value === 'email') {
    if (!loginForm.value.code) {
      toast.text('请输入验证码')
      return
    }
  }

  loading.value = true

  try {
    let res
    if (loginType.value === 'sms') {
      res = await loginBySms({
        phone: loginForm.value.account,
        code: loginForm.value.code
      })
    } else if (loginType.value === 'email') {
      res = await loginByEmail({
        email: loginForm.value.account,
        code: loginForm.value.code
      })
    } else {
      res = await loginAction(loginForm.value)
    }
    
    if (res && res.code === 200) {
      const redirect = route.query.redirect || '/home'
      router.push(redirect)
    }
  } catch (error) {
    logger.error('登录错误:', error)
  } finally {
    loading.value = false
  }
}

// 处理登录方式切换
const handleLoginTypeChange = (name) => {
  loginType.value = name
  loginForm.value.password = ''
  loginForm.value.code = ''
}

// 初始化：获取配置
onMounted(async () => {
  try {
    await Promise.all([
      configStore.fetchLoginConfig(),
      getLoginPageConfig().then(config => {
        loginPageConfig.value = config
      }),
      getAgreementConfig().then(config => {
        agreementConfig.value = config
      })
    ])
    
    if (loginConfig.value?.defaultLoginType) {
      loginType.value = loginConfig.value.defaultLoginType
    }
  } catch (error) {
    logger.warn('获取配置失败，使用默认配置', error)
  }
})
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  padding: 20px 16px;
  display: flex;
  flex-direction: column;
  box-sizing: border-box;
}

.login-header {
  margin-bottom: 30px;
  text-align: center;
  padding-top: 20px;
}

.login-logo {
  max-width: 200px;
  max-height: 100px;
  object-fit: contain;
}

.login-form {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.login-type-tabs {
  margin-bottom: 20px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 12px;
  padding: 4px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.login-type-tabs :deep(.van-tabs__nav) {
  background: transparent;
}

.login-type-tabs :deep(.van-tab) {
  color: #666;
  font-size: 14px;
}

.login-type-tabs :deep(.van-tab--active) {
  color: #1989fa;
  font-weight: 500;
}

.login-type-tabs :deep(.van-tabs__line) {
  background: #1989fa;
  height: 3px;
  border-radius: 2px;
}

.van-cell-group {
  margin-bottom: 16px;
}

.agreement-section {
  padding: 12px 16px;
  font-size: 12px;
  color: #fff;
}

.agreement-section :deep(.van-checkbox__label) {
  color: #fff;
  font-size: 12px;
  line-height: 1.5;
}

.agreement-text {
  display: inline;
}

.agreement-link {
  color: #fff;
  text-decoration: underline;
  font-weight: 500;
}

.login-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  font-size: 14px;
  color: #fff;
}

.login-options :deep(.van-checkbox__label) {
  color: #fff;
  font-size: 14px;
}

.forgot-password {
  color: #fff;
  text-decoration: none;
  font-size: 14px;
  opacity: 0.9;
  transition: opacity 0.3s;
}

.forgot-password:hover {
  opacity: 1;
  text-decoration: underline;
}

.login-button-wrapper {
  padding: 0 16px 16px;
}

.login-button-wrapper :deep(.van-button) {
  height: 44px;
  font-size: 16px;
  font-weight: 500;
  box-shadow: 0 4px 12px rgba(25, 137, 250, 0.3);
}

.login-register-link {
  text-align: center;
  padding: 0 16px 16px;
  color: #fff;
  font-size: 14px;
}

.register-link {
  color: #fff;
  font-weight: 500;
  text-decoration: underline;
  margin-left: 5px;
  opacity: 0.95;
  transition: opacity 0.3s;
}

.register-link:hover {
  opacity: 1;
}

/* 响应式优化 */
@media (max-width: 375px) {
  .login-container {
    padding: 16px 12px;
  }
  
  .login-header {
    margin-bottom: 24px;
    padding-top: 16px;
  }
}
</style>
