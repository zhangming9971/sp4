<template>
  <div class="settings-container">
    <van-nav-bar :title="t('system.title')" left-arrow @click-left="$router.back()" />

    <van-cell-group inset>
      <van-cell :title="t('system.changePassword')" is-link @click="showPasswordDialog = true" />
      <van-cell :title="t('system.language')" is-link @click="showLanguagePicker = true">
        <template #value>
          <LanguageSwitcher />
        </template>
      </van-cell>
      <van-cell :title="t('system.theme')" :value="currentThemeLabel" is-link @click="showThemePicker = true" />
      <van-cell :title="t('system.about')" is-link @click="showAbout = true" />
      <van-cell :title="t('auth.logout')" is-link @click="handleLogout" />
    </van-cell-group>

    <!-- 修改密码对话框 -->
    <van-dialog
      v-model:show="showPasswordDialog"
      :title="t('system.changePassword')"
      show-cancel-button
      @confirm="handleChangePassword"
    >
      <van-form @submit="handleChangePassword" class="password-form">
        <van-cell-group inset>
          <van-field
            v-model="passwordForm.oldPassword"
            type="password"
            :label="t('system.oldPassword')"
            :placeholder="t('system.oldPasswordPlaceholder')"
            :rules="[{ required: true, message: t('system.oldPasswordRequired') }]"
          />
          <van-field
            v-model="passwordForm.newPassword"
            type="password"
            :label="t('system.newPassword')"
            :placeholder="t('system.newPasswordPlaceholder')"
            :rules="[
              { required: true, message: t('system.newPasswordRequired') },
              { min: 6, message: t('system.passwordMinLength') }
            ]"
          />
          <van-field
            v-model="passwordForm.confirmPassword"
            type="password"
            :label="t('auth.confirmPassword')"
            :placeholder="t('system.confirmPasswordPlaceholder')"
            :rules="[
              { required: true, message: t('system.confirmPasswordRequired') },
              {
                validator: (value) => {
                  if (value !== passwordForm.newPassword) {
                    return t('auth.passwordMismatch')
                  }
                  return true
                }
              }
            ]"
          />
        </van-cell-group>
      </van-form>
    </van-dialog>

    <!-- 语言选择器 -->
    <van-popup v-model:show="showLanguagePicker" position="bottom">
      <van-picker
        :columns="languageColumns"
        @confirm="onLanguageConfirm"
        @cancel="showLanguagePicker = false"
      />
    </van-popup>

    <!-- 主题选择器 -->
    <van-popup v-model:show="showThemePicker" position="bottom">
      <van-picker
        :columns="themeColumns"
        @confirm="onThemeConfirm"
        @cancel="showThemePicker = false"
      />
    </van-popup>

    <!-- 关于我们对话框 -->
    <van-dialog
      v-model:show="showAbout"
      :title="t('system.about')"
      :confirm-button-text="t('common.confirm')"
    >
      <div class="about-content">
        <p>{{ APP_CONFIG.title }}</p>
        <p>{{ t('system.version') }}: {{ APP_CONFIG.version }}</p>
        <p>{{ APP_CONFIG.description }}</p>
      </div>
    </van-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import toast from '@/utils/toast'
import dialog from '@/utils/dialog'
import { useAuthStore } from '@/stores/auth'
import { useUserStore } from '@/stores/user'
import { useConfigStore } from '@/stores/config'
import { changePassword } from '@/api/user'
import LanguageSwitcher from '@/components/LanguageSwitcher.vue'
import { APP_CONFIG, I18N_CONFIG, STORAGE_CONFIG } from '@/config'
import logger from '@/utils/logger'
import { localStorage } from '@/utils/storage'

const router = useRouter()
const { t, locale } = useI18n()
const authStore = useAuthStore()
const userStore = useUserStore()
const configStore = useConfigStore()

const showPasswordDialog = ref(false)
const showAbout = ref(false)
const showLanguagePicker = ref(false)
const showThemePicker = ref(false)

// 主题选项
const themeOptions = computed(() => [
  { label: t('system.themeLight'), value: 'light' },
  { label: t('system.themeDark'), value: 'dark' },
  { label: t('system.themeAuto'), value: 'auto' }
])

// 当前主题（从localStorage恢复）
const currentTheme = ref(localStorage.get('theme', 'light'))

const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 语言选项
const languageColumns = computed(() => {
  return I18N_CONFIG.supportedLocales.map(loc => {
    const labels = {
      'zh-CN': '中文',
      'en-US': 'English'
    }
    return { text: labels[loc] || loc, value: loc }
  })
})

// 主题选项
const themeColumns = computed(() => {
  return themeOptions.value.map(opt => ({ text: opt.label, value: opt.value }))
})

// 当前主题标签
const currentThemeLabel = computed(() => {
  const theme = themeOptions.value.find(opt => opt.value === currentTheme.value)
  return theme ? theme.label : themeOptions.value[0]?.label || ''
})

// 语言确认
const onLanguageConfirm = ({ selectedOptions }) => {
  locale.value = selectedOptions[0].value
  showLanguagePicker.value = false
}

// 应用主题
const applyTheme = (theme) => {
  const html = document.documentElement
  const body = document.body
  
  // 移除所有主题类
  html.classList.remove('theme-light', 'theme-dark')
  body.classList.remove('theme-light', 'theme-dark')
  
  if (theme === 'auto') {
    // 自动模式：根据系统偏好
    const prefersDark = window.matchMedia('(prefers-color-scheme: dark)').matches
    theme = prefersDark ? 'dark' : 'light'
  }
  
  // 添加主题类
  html.classList.add(`theme-${theme}`)
  body.classList.add(`theme-${theme}`)
  
  // 保存到localStorage
  localStorage.set('theme', currentTheme.value)
}

// 主题确认
const onThemeConfirm = ({ selectedOptions }) => {
  currentTheme.value = selectedOptions[0].value
  applyTheme(currentTheme.value)
  showThemePicker.value = false
  toast.success(t('system.themeChanged'))
}

// 初始化主题
onMounted(() => {
  applyTheme(currentTheme.value)
})

const handleChangePassword = async () => {
  if (!passwordForm.value.oldPassword || !passwordForm.value.newPassword) {
    toast.text(t('common.fillComplete'))
    return
  }

  if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
    toast.fail(t('auth.passwordMismatch'))
    return
  }

  try {
    const res = await changePassword({
      oldPassword: passwordForm.value.oldPassword,
      newPassword: passwordForm.value.newPassword
    })

    if (res && res.code === 200) {
      toast.success(t('system.passwordChanged'))
      showPasswordDialog.value = false
      passwordForm.value = {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      }
    } else {
      toast.fail(res?.message || t('system.passwordChangeFailed'))
    }
  } catch (error) {
    logger.error('修改密码错误:', error)
    toast.fail(error.message || t('system.passwordChangeFailed'))
  }
}

const handleLogout = () => {
  dialog.confirm({
    title: t('common.confirm'),
    message: t('system.logoutConfirm'),
    confirmButtonText: t('common.confirm'),
    cancelButtonText: t('common.cancel')
  }).then(() => {
    authStore.logout()
    userStore.clearUserInfo()
    router.push('/auth/login')
  }).catch(() => {
    // 取消
  })
}
</script>

<style scoped>
.settings-container {
  min-height: 100vh;
  background: #f5f5f5;
}

.password-form {
  padding: 20px 0;
}

.about-content {
  padding: 20px;
  text-align: center;
  line-height: 2;
}
</style>

