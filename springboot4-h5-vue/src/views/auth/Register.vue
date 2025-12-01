<template>
  <div class="register-container" :style="containerStyle">
    <div v-if="registerPageConfig?.showLogo !== false" class="register-header">
      <Logo v-if="!registerPageConfig?.logoUrl" />
      <img v-else v-lazy="registerPageConfig.logoUrl" alt="Logo" class="register-logo" />
      <h2>注册账号</h2>
    </div>
    
    <van-form @submit="onSubmit" class="register-form">
      <!-- 立即登录链接上移 -->
      <div class="register-top-link">
        <span>已有账号？</span>
        <router-link to="/auth/login" class="login-link">立即登录</router-link>
      </div>

      <van-cell-group inset>
        <van-field
          v-if="registerConfig?.enableUsernameRegister !== false && registerConfig?.enableUsernameRegister !== 0"
          v-model="registerForm.username"
          name="username"
          label="用户名"
          placeholder="请输入用户名"
          :rules="usernameRules"
          clearable
          autocomplete="username"
          @blur="checkUsernameAvailable"
        />
        <van-field
          v-if="registerConfig?.enableEmailRegister !== false && registerConfig?.enableEmailRegister !== 0"
          v-model="registerForm.email"
          name="email"
          type="email"
          label="邮箱"
          :placeholder="registerConfig?.emailRequired ? '请输入邮箱' : '请输入邮箱（可选）'"
          :rules="emailRules"
          clearable
          autocomplete="email"
          @blur="checkEmailAvailable"
        />
        <van-field
          v-if="registerConfig?.enablePhoneRegister !== false && registerConfig?.enablePhoneRegister !== 0"
          v-model="registerForm.phone"
          name="phone"
          type="tel"
          label="手机号"
          :placeholder="registerConfig?.phoneRequired ? '请输入手机号' : '请输入手机号（可选）'"
          :rules="phoneRules"
          clearable
          autocomplete="tel"
          @blur="checkPhoneAvailable"
        />
        
        <!-- 验证码输入（如果配置要求） -->
        <VerifyCode
          v-if="registerConfig?.enableVerificationCode !== false && registerConfig?.enableVerificationCode !== 0"
          v-model="registerForm.code"
          name="code"
          label="验证码"
          placeholder="请输入验证码"
          :can-send="canSendRegisterCode"
          :send-code="sendRegisterCodeHandler"
          :send-button-text="sendingCode ? '发送中...' : '发送验证码'"
        />
        
        <van-field
          v-model="registerForm.password"
          type="password"
          name="password"
          label="密码"
          placeholder="请输入密码"
          :rules="passwordRules"
          clearable
          autocomplete="new-password"
        />
        <van-field
          v-model="registerForm.confirmPassword"
          type="password"
          name="confirmPassword"
          label="确认密码"
          placeholder="请再次输入密码"
          :rules="confirmPasswordRules"
          clearable
          autocomplete="new-password"
        />
        <van-field
          v-if="registerConfig?.enableAgentInviteCode !== false && registerConfig?.enableAgentInviteCode !== 0"
          v-model="registerForm.agentInviteCode"
          name="agentInviteCode"
          label="邀请码"
          :placeholder="registerConfig?.inviteCodeRequired ? '请输入邀请码' : '请输入邀请码（可选）'"
          :rules="registerConfig?.inviteCodeRequired ? [{ required: true, message: '请输入邀请码' }] : []"
          clearable
        />
      </van-cell-group>

      <!-- 协议勾选（注册时始终显示） -->
      <div class="agreement-section">
        <van-checkbox v-model="agreedToTerms" :rules="agreementRules">
          <span class="agreement-text">
            我已阅读并同意
            <template v-if="agreementConfig?.userAgreement?.url">
              <a 
                :href="agreementConfig.userAgreement.url" 
                class="agreement-link" 
                target="_blank"
                @click.stop
              >
                《{{ agreementConfig.userAgreement.title || '用户协议' }}》
              </a>
            </template>
            <span v-else class="agreement-link">《{{ agreementConfig?.userAgreement?.title || '用户协议' }}》</span>
            和
            <template v-if="agreementConfig?.privacyPolicy?.url">
              <a 
                :href="agreementConfig.privacyPolicy.url" 
                class="agreement-link" 
                target="_blank"
                @click.stop
              >
                《{{ agreementConfig.privacyPolicy.title || '隐私政策' }}》
              </a>
            </template>
            <span v-else class="agreement-link">《{{ agreementConfig?.privacyPolicy?.title || '隐私政策' }}》</span>
          </span>
        </van-checkbox>
      </div>

      <div class="register-button-wrapper">
        <van-button
          round
          block
          type="primary"
          native-type="submit"
          :loading="loading"
          loading-text="注册中..."
        >
          注册
        </van-button>
      </div>
    </van-form>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import toast from '@/utils/toast'
import { useAuthStore } from '@/stores/auth'
import { useUserStore } from '@/stores/user'
import { useConfigStore } from '@/stores/config'
import { register, checkUsername, checkEmail, checkPhone, sendRegisterCode as sendRegisterCodeApi } from '@/api/user'
import { getRegisterPageConfig, getAgreementConfig } from '@/api/config'
import Logo from '@/components/Logo.vue'
import VerifyCode from '@/components/VerifyCode.vue'
import { validateEmail, validatePhone } from '@/utils/validate'
import logger from '@/utils/logger'

const router = useRouter()
const { t } = useI18n()
const authStore = useAuthStore()
const userStore = useUserStore()
const configStore = useConfigStore()

// 从配置获取注册配置
const registerConfig = computed(() => configStore.registerConfigData)
const verificationConfig = computed(() => configStore.verificationConfigData)
const registerPageConfig = ref(null)
const agreementConfig = ref(null)

const registerForm = ref({
  username: '',
  email: '',
  phone: '',
  password: '',
  confirmPassword: '',
  code: '',
  agentInviteCode: ''
})

const loading = ref(false)
const sendingCode = ref(false)
const agreedToTerms = ref(false)

// 初始化：获取注册配置和验证配置
onMounted(async () => {
  try {
    await Promise.all([
      configStore.fetchRegisterConfig(),
      configStore.fetchVerificationConfig(),
      getRegisterPageConfig().then(config => {
        registerPageConfig.value = config
      }),
      getAgreementConfig().then(config => {
        agreementConfig.value = config
      })
    ])
  } catch (error) {
    logger.warn('获取注册配置失败，使用默认配置', error)
  }
})

// 用户名验证规则
const usernameRules = [
  { required: true, message: '请输入用户名' },
  { pattern: /^[a-zA-Z0-9_]{3,20}$/, message: '用户名只能包含字母、数字和下划线，长度3-20位' }
]

// 邮箱验证规则
const emailRules = computed(() => {
  const rules = []
  if (registerConfig.value?.emailRequired) {
    rules.push({ required: true, message: '请输入邮箱' })
  }
  rules.push({ pattern: /^[^\s@]+@[^\s@]+\.[^\s@]+$/, message: '请输入正确的邮箱格式' })
  return rules
})

// 手机号验证规则
const phoneRules = computed(() => {
  const rules = []
  if (registerConfig.value?.phoneRequired) {
    rules.push({ required: true, message: '请输入手机号' })
  }
  rules.push({ pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号' })
  return rules
})

// 密码验证规则
const passwordRules = [
  { required: true, message: '请输入密码' },
  { min: 6, message: '密码长度至少6位' },
  { max: 20, message: '密码长度不能超过20位' }
]

// 确认密码验证规则
const confirmPasswordRules = [
  { required: true, message: '请再次输入密码' },
  {
    validator: (value) => {
      if (value !== registerForm.value.password) {
        return '两次输入的密码不一致'
      }
      return true
    }
  }
]

// 协议验证规则（注册时默认要求同意）
const agreementRules = computed(() => {
  // 如果配置要求同意协议，或者配置未加载时默认要求同意
  const requireAgreement = agreementConfig.value?.requireAgreementOnRegister !== false
  if (requireAgreement) {
    return [{ required: true, message: '请先同意用户协议和隐私政策' }]
  }
  return []
})

// 验证码类型（短信或邮箱）
const codeType = computed(() => {
  return verificationConfig.value?.registerCodeType || 'sms'
})

// 是否可以发送注册验证码
const canSendRegisterCode = computed(() => {
  if (codeType.value === 'sms') {
    return /^1[3-9]\d{9}$/.test(registerForm.value.phone)
  } else if (codeType.value === 'email') {
    return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(registerForm.value.email)
  }
  return false
})

// 发送注册验证码
const sendRegisterCodeHandler = async () => {
  if (!canSendRegisterCode.value) {
    toast.fail(codeType.value === 'sms' ? '请输入正确的手机号' : '请输入正确的邮箱')
    return
  }

  sendingCode.value = true
  try {
    const data = codeType.value === 'sms'
      ? { phone: registerForm.value.phone, type: 'sms' }
      : { email: registerForm.value.email, type: 'email' }
    
    await sendRegisterCodeApi(data)
    toast.success('验证码已发送')
  } catch (error) {
    logger.error('发送验证码失败:', error)
    toast.fail(error.message || '发送验证码失败')
  } finally {
    sendingCode.value = false
  }
}

// 容器样式（支持背景图片和背景颜色）
const containerStyle = computed(() => {
  const style = {}
  if (registerPageConfig.value?.backgroundImageUrl) {
    style.backgroundImage = `url(${registerPageConfig.value.backgroundImageUrl})`
    style.backgroundSize = 'cover'
    style.backgroundPosition = 'center'
    style.backgroundRepeat = 'no-repeat'
  } else if (registerPageConfig.value?.backgroundColor) {
    style.backgroundColor = registerPageConfig.value.backgroundColor
  } else {
    style.background = 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
  }
  return style
})

// 检查用户名
const checkUsernameAvailable = async () => {
  if (!registerForm.value.username) return
  
  try {
    const res = await checkUsername(registerForm.value.username)
    if (res && res.code === 200) {
      if (!res.data.available) {
        toast.fail('用户名已被使用')
      }
    }
  } catch (error) {
    logger.error('检查用户名失败:', error)
  }
}

// 检查邮箱
const checkEmailAvailable = async () => {
  if (!registerForm.value.email) return
  
  try {
    const res = await checkEmail(registerForm.value.email)
    if (res && res.code === 200) {
      if (!res.data.available) {
        toast.fail('邮箱已被使用')
      }
    }
  } catch (error) {
    logger.error('检查邮箱失败:', error)
  }
}

// 检查手机号
const checkPhoneAvailable = async () => {
  if (!registerForm.value.phone) return
  
  try {
    const res = await checkPhone(registerForm.value.phone)
    if (res && res.code === 200) {
      if (!res.data.available) {
        toast.fail('手机号已被使用')
      }
    }
  } catch (error) {
    logger.error('检查手机号失败:', error)
  }
}

const onSubmit = async () => {
  // 检查协议同意（注册时默认要求同意）
  const requireAgreement = agreementConfig.value?.requireAgreementOnRegister !== false
  if (requireAgreement && !agreedToTerms.value) {
    toast.text('请先同意用户协议和隐私政策')
    return
  }

  // 检查必填项
  if (registerConfig.value?.enableUsernameRegister !== false && registerConfig.value?.enableUsernameRegister !== 0) {
    if (!registerForm.value.username) {
      toast.text('请输入用户名')
      return
    }
  }

  if (!registerForm.value.password) {
    toast.text('请输入密码')
    return
  }

  if (registerForm.value.password !== registerForm.value.confirmPassword) {
    toast.fail('两次输入的密码不一致')
    return
  }

  loading.value = true

  try {
    const registerData = {
      password: registerForm.value.password,
      confirmPassword: registerForm.value.confirmPassword
    }

    // 添加可选字段
    if (registerForm.value.username) {
      registerData.username = registerForm.value.username
    }
    if (registerForm.value.email) {
      registerData.email = registerForm.value.email
    }
    if (registerForm.value.phone) {
      registerData.phone = registerForm.value.phone
    }
    if (registerForm.value.code && registerConfig.value?.enableVerificationCode !== false && registerConfig.value?.enableVerificationCode !== 0) {
      registerData.code = registerForm.value.code
    }
    if (registerForm.value.agentInviteCode && registerConfig.value?.enableAgentInviteCode !== false && registerConfig.value?.enableAgentInviteCode !== 0) {
      registerData.agentInviteCode = registerForm.value.agentInviteCode
    }

    const res = await register(registerData)
    
    if (res && res.code === 200 && res.data) {
      // 注册成功，自动登录
      authStore.setToken(res.data.token, res.data.refreshToken)
      
      // 获取用户信息
      try {
        await userStore.fetchUserInfo()
        if (res.data.userInfo) {
          userStore.setUserInfo(res.data.userInfo)
        }
      } catch (error) {
        logger.warn('获取用户信息失败:', error)
      }

      toast.success('注册成功')

      // 跳转到首页
      router.push('/home')
    } else {
      toast.fail(res?.message || '注册失败')
    }
  } catch (error) {
    logger.error('注册错误:', error)
    toast.fail(error.message || '注册失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-container {
  min-height: 100vh;
  padding: 20px 16px;
  display: flex;
  flex-direction: column;
  box-sizing: border-box;
}

.register-header {
  margin-bottom: 20px;
  text-align: center;
  padding-top: 20px;
  color: #fff;
}

.register-header h2 {
  margin-top: 10px;
  font-size: 24px;
  font-weight: bold;
}

.register-logo {
  max-width: 200px;
  max-height: 100px;
  object-fit: contain;
}

.register-form {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.register-top-link {
  text-align: center;
  padding: 12px 16px;
  color: #fff;
  font-size: 14px;
  margin-bottom: 16px;
}

.login-link {
  color: #fff;
  font-weight: 500;
  text-decoration: underline;
  margin-left: 5px;
  opacity: 0.95;
  transition: opacity 0.3s;
}

.login-link:hover {
  opacity: 1;
}

.van-cell-group {
  margin-bottom: 16px;
}

.agreement-section {
  padding: 12px 16px;
  font-size: 12px;
  color: #fff;
  margin-bottom: 16px;
  display: block;
  min-height: 40px;
}

.agreement-section :deep(.van-checkbox) {
  display: flex;
  align-items: flex-start;
  width: 100%;
}

.agreement-section :deep(.van-checkbox__label) {
  color: #fff;
  font-size: 12px;
  line-height: 1.6;
  flex: 1;
  word-break: break-word;
}

.agreement-text {
  display: inline;
  word-break: break-word;
}

.agreement-link {
  color: #fff;
  text-decoration: underline;
  font-weight: 500;
  cursor: pointer;
  display: inline;
}

.agreement-link:hover {
  opacity: 0.8;
}

.register-button-wrapper {
  padding: 0 16px 16px;
}

.register-button-wrapper :deep(.van-button) {
  height: 44px;
  font-size: 16px;
  font-weight: 500;
  box-shadow: 0 4px 12px rgba(25, 137, 250, 0.3);
}

/* 响应式优化 */
@media (max-width: 375px) {
  .register-container {
    padding: 16px 12px;
  }
  
  .register-header {
    margin-bottom: 16px;
    padding-top: 16px;
  }
  
  .register-header h2 {
    font-size: 20px;
  }
}
</style>
