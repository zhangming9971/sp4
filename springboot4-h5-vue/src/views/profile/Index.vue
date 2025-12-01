<template>
  <div class="profile-container">
    <div v-if="configStore.loading" class="profile-loading">
      <SkeletonScreen show-list :list-count="5" />
    </div>
    
    <template v-else>
      <!-- 用户信息头部 -->
      <div class="profile-header" :style="headerStyle">
        <div class="profile-info">
          <div v-if="showAvatar" class="profile-avatar-wrapper" @click="handleAvatarClick">
            <img
              v-if="userStore.avatar"
              v-lazy="userStore.avatar"
              :alt="userStore.nickname || userStore.username"
              class="profile-avatar"
              :style="avatarStyle"
            />
            <div v-else class="profile-avatar-placeholder" :style="avatarStyle">
              {{ (userStore.nickname || userStore.username || 'U').charAt(0).toUpperCase() }}
            </div>
            <div v-if="userStore.hasUserInfo" class="profile-avatar-edit">
              <van-icon name="photo-o" />
            </div>
          </div>
          <div class="profile-text">
            <div v-if="showUsername" class="profile-name">
              {{ userStore.nickname || userStore.username || t('profile.notLoggedIn') }}
            </div>
            <div v-if="showUserId && userStore.userId" class="profile-id">
              ID: {{ userStore.userId }}
            </div>
            <div v-if="showMemberLevel && userStore.hasUserInfo" class="profile-level">
              <van-icon name="medal-o" />
              <span>{{ t('profile.memberLevel') }}: {{ memberLevelText }}</span>
            </div>
            <!-- 用户详细信息（已登录时显示） -->
            <div v-if="userStore.hasUserInfo" class="profile-details">
              <div v-if="userStore.email" class="profile-detail-item">
                <van-icon name="envelop-o" />
                <span>{{ userStore.email }}</span>
              </div>
              <div v-if="userStore.phone" class="profile-detail-item">
                <van-icon name="phone-o" />
                <span>{{ userStore.phone }}</span>
              </div>
            </div>
            <div v-if="userStore.hasUserInfo" class="profile-actions">
              <van-button
                size="small"
                type="primary"
                plain
                @click="handleEditClick"
              >
                {{ t('profile.edit') }}
              </van-button>
            </div>
            <div v-else class="profile-login-prompt">
              <van-button
                size="small"
                type="primary"
                @click="router.push('/auth/login')"
              >
                {{ t('auth.login') }}
              </van-button>
            </div>
          </div>
        </div>
      </div>

      <div class="profile-content">
        <!-- 数据统计卡片（如果已登录） -->
        <div v-if="userStore.hasUserInfo" class="profile-stats">
          <van-cell-group inset>
            <van-cell>
              <template #title>
                <div class="stats-title">
                  <van-icon name="chart-trending-o" />
                  <span>{{ t('profile.myData') }}</span>
                </div>
              </template>
            </van-cell>
            <div class="stats-grid">
              <div class="stats-item" @click="router.push('/profile/orders')">
                <div class="stats-icon">
                  <van-icon name="orders-o" color="#1989fa" />
                </div>
                <div class="stats-value">{{ userStore.userInfo?.orderCount || 0 }}</div>
                <div class="stats-label">{{ t('profile.orders') }}</div>
              </div>
              <div class="stats-item" @click="router.push('/profile/favorites')">
                <div class="stats-icon">
                  <van-icon name="star-o" color="#ff976a" />
                </div>
                <div class="stats-value">{{ userStore.userInfo?.favoriteCount || 0 }}</div>
                <div class="stats-label">{{ t('profile.favorites') }}</div>
              </div>
              <div class="stats-item" @click="router.push('/profile/coupons')">
                <div class="stats-icon">
                  <van-icon name="coupon-o" color="#07c160" />
                </div>
                <div class="stats-value">{{ userStore.userInfo?.couponCount || 0 }}</div>
                <div class="stats-label">{{ t('profile.coupons') }}</div>
              </div>
              <div class="stats-item" @click="router.push('/profile')">
                <div class="stats-icon">
                  <van-icon name="gold-coin-o" color="#ffd21e" />
                </div>
                <div class="stats-value">{{ userStore.userInfo?.points || 0 }}</div>
                <div class="stats-label">{{ t('profile.points') }}</div>
              </div>
            </div>
          </van-cell-group>
        </div>

        <!-- 个人中心金刚区 -->
        <div v-if="configStore.profileGridConfig && gridList.length > 0" class="profile-grid">
          <Grid type="profile" />
        </div>

        <!-- 菜单列表 -->
        <van-cell-group v-if="menuList.length > 0" inset>
          <van-cell
            v-for="item in menuList"
            :key="item.id"
            :title="item.name || t(`profile.menu.${item.nameKey || item.name}`)"
            :value="item.rightText"
            :is-link="item.showArrow !== 0"
            :badge="item.badge"
            @click="handleMenuClick(item)"
          >
            <template #icon>
              <img v-if="item.iconUrl" v-lazy="item.iconUrl" class="menu-icon" />
              <van-icon v-else-if="item.icon" :name="item.icon" class="menu-icon" />
            </template>
          </van-cell>
        </van-cell-group>

        <!-- 系统设置入口 -->
        <van-cell-group v-if="systemMenuConfig && systemMenuConfig.showSystemMenu !== 0 && systemMenuList.length > 0" inset>
          <van-cell
            v-for="item in systemMenuList"
            :key="item.id"
            :title="item.name || t(`profile.menu.${item.nameKey || item.name}`)"
            :value="item.rightText"
            :is-link="item.showArrow !== 0"
            :badge="item.badge"
            @click="handleSystemMenuClick(item)"
          >
            <template #icon>
              <img v-if="item.iconUrl" v-lazy="item.iconUrl" class="menu-icon" />
              <van-icon v-else-if="item.icon" :name="item.icon" class="menu-icon" />
            </template>
          </van-cell>
        </van-cell-group>

        <!-- 未登录提示 -->
        <div v-if="!userStore.hasUserInfo" class="profile-login-tip">
          <van-cell-group inset>
            <van-cell
              :title="t('profile.notLoggedIn')"
              :value="t('auth.login')"
              is-link
              @click="router.push('/auth/login')"
            >
              <template #icon>
                <van-icon name="user-circle-o" class="menu-icon" />
              </template>
            </van-cell>
          </van-cell-group>
        </div>
      </div>
    </template>

    <!-- 底部TabBar -->
    <TabBar />
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { useUserStore } from '@/stores/user'
import { useConfigStore } from '@/stores/config'
import Grid from '@/components/Grid.vue'
import TabBar from '@/components/TabBar.vue'
import SkeletonScreen from '@/components/SkeletonScreen.vue'
import dialog from '@/utils/dialog'
import toast from '@/utils/toast'
import logger from '@/utils/logger'

const router = useRouter()
const { t } = useI18n()
const userStore = useUserStore()
const configStore = useConfigStore()

// 从配置获取个人中心配置
const profileConfig = computed(() => configStore.profileConfig)
const systemMenuConfig = computed(() => configStore.systemMenuConfig)

// 是否显示头像
const showAvatar = computed(() => profileConfig.value?.showAvatar !== 0)
// 头像大小
const avatarSize = computed(() => profileConfig.value?.avatarSize || 60)
// 头像圆角
const avatarBorderRadius = computed(() => {
  const radius = profileConfig.value?.avatarBorderRadius
  if (radius === -1) return '50%' // 圆形
  return radius ? `${radius}px` : '8px'
})
// 是否显示用户名
const showUsername = computed(() => profileConfig.value?.showUsername !== 0)
// 是否显示用户ID
const showUserId = computed(() => profileConfig.value?.showUserId !== 0)
// 是否显示会员等级
const showMemberLevel = computed(() => profileConfig.value?.showMemberLevel !== 0)

// 菜单列表
const menuList = computed(() => profileConfig.value?.menuList || [])
// 系统设置菜单列表
const systemMenuList = computed(() => systemMenuConfig.value?.menuList || [])
// Grid列表
const gridList = computed(() => {
  return configStore.profileGridConfig?.items || []
})

// 会员等级文本
const memberLevelText = computed(() => {
  const level = userStore.userInfo?.memberLevel || 'normal'
  const levelMap = {
    normal: t('profile.memberLevelNormal'),
    vip: t('profile.memberLevelVip'),
    svip: t('profile.memberLevelSvip')
  }
  return levelMap[level] || t('profile.memberLevelNormal')
})

// 头部样式
const headerStyle = computed(() => {
  const style = {}
  if (profileConfig.value?.backgroundImageUrl) {
    style.backgroundImage = `url(${profileConfig.value.backgroundImageUrl})`
    style.backgroundSize = 'cover'
    style.backgroundPosition = 'center'
  } else if (profileConfig.value?.backgroundColor) {
    style.backgroundColor = profileConfig.value.backgroundColor
  } else {
    style.background = 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
  }
  return style
})

// 头像样式
const avatarStyle = computed(() => {
  return {
    width: `${avatarSize.value}px`,
    height: `${avatarSize.value}px`,
    borderRadius: avatarBorderRadius.value
  }
})

// 处理头像点击
const handleAvatarClick = () => {
  if (!userStore.hasUserInfo) {
    router.push('/auth/login')
    return
  }
  
  // 创建文件选择器
  const input = document.createElement('input')
  input.type = 'file'
  input.accept = 'image/*'
  input.onchange = async (e) => {
    const file = e.target.files[0]
    if (!file) return
    
    // 验证文件大小（最大5MB）
    if (file.size > 5 * 1024 * 1024) {
      toast.fail(t('profile.avatarSizeLimit'))
      return
    }
    
    // 验证文件类型
    if (!file.type.startsWith('image/')) {
      toast.fail(t('profile.avatarTypeError'))
      return
    }
    
    try {
      // 上传图片
      const { uploadImage } = await import('@/api/upload')
      const res = await uploadImage(file)
      
      if (res && res.code === 200 && res.data) {
        const avatarUrl = res.data.url || res.data
        // 更新用户信息
        const { updateUserInfo } = await import('@/api/user')
        await updateUserInfo({ avatar: avatarUrl })
        // 刷新用户信息
        await userStore.fetchUserInfo()
        toast.success(t('profile.avatarUploadSuccess'))
      } else {
        toast.fail(res?.message || t('profile.avatarUploadFailed'))
      }
    } catch (error) {
      logger.error('头像上传失败:', error)
      toast.fail(error.message || t('profile.avatarUploadFailed'))
    }
  }
  input.click()
}

// 处理编辑点击
const handleEditClick = () => {
  if (!userStore.hasUserInfo) {
    router.push('/auth/login')
    return
  }
  router.push('/profile/edit')
}

// 处理菜单点击
const handleMenuClick = (item) => {
  if (item.requireLogin === 1 && !userStore.hasUserInfo) {
    router.push('/auth/login')
    return
  }

  if (!item.linkUrl || !item.linkType) return

  if (item.linkType === 'page') {
    router.push(item.linkUrl)
  } else if (item.linkType === 'url') {
    window.open(item.linkUrl, item.openType || '_self')
  }
}

// 处理系统菜单点击
const handleSystemMenuClick = (item) => {
  if (item.requireLogin === 1 && !userStore.hasUserInfo) {
    router.push('/auth/login')
    return
  }

  if (!item.linkUrl || !item.linkType) return

  if (item.linkType === 'page') {
    router.push(item.linkUrl)
  } else if (item.linkType === 'url') {
    window.open(item.linkUrl, item.openType || '_self')
  }
}

onMounted(() => {
  // 如果未登录，尝试获取用户信息
  if (!userStore.hasUserInfo) {
    userStore.fetchUserInfo().catch(() => {
      // 获取失败，可能是未登录
    })
  }
})
</script>

<style scoped>
.profile-container {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 60px; /* 为TabBar留出空间 */
}

.profile-loading {
  padding: 10px;
}

.profile-header {
  padding: 40px 20px 30px;
  color: #fff;
}

.profile-info {
  display: flex;
  align-items: flex-start;
  gap: 15px;
}

.profile-avatar-wrapper {
  flex-shrink: 0;
  position: relative;
  cursor: pointer;
  transition: transform 0.2s;
}

.profile-avatar-wrapper:active {
  transform: scale(0.95);
}

.profile-avatar {
  display: block;
  object-fit: cover;
  border: 3px solid rgba(255, 255, 255, 0.5);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.profile-avatar-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.3);
  color: #fff;
  font-size: 24px;
  font-weight: bold;
  border: 3px solid rgba(255, 255, 255, 0.5);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.profile-avatar-edit {
  position: absolute;
  bottom: 0;
  right: 0;
  width: 24px;
  height: 24px;
  background: #1989fa;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 12px;
  border: 2px solid #fff;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.profile-text {
  flex: 1;
  min-width: 0;
}

.profile-name {
  font-size: 20px;
  font-weight: bold;
  margin-bottom: 8px;
  word-break: break-word;
}

.profile-id,
.profile-level {
  font-size: 14px;
  opacity: 0.9;
  margin-top: 6px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.profile-details {
  margin-top: 12px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.profile-detail-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  opacity: 0.85;
}

.profile-detail-item .van-icon {
  font-size: 14px;
}

.profile-actions {
  margin-top: 16px;
}

.profile-login-prompt {
  margin-top: 16px;
}

.profile-content {
  margin-top: 10px;
}

/* 数据统计 */
.profile-stats {
  margin-bottom: 10px;
}

.stats-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 500;
  font-size: 15px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  padding: 16px;
}

.stats-item {
  text-align: center;
  cursor: pointer;
  transition: transform 0.2s;
  padding: 8px;
  border-radius: 8px;
}

.stats-item:active {
  transform: scale(0.95);
  background: #f7f8fa;
}

.stats-icon {
  margin-bottom: 8px;
  font-size: 24px;
}

.stats-value {
  font-size: 18px;
  font-weight: bold;
  color: #323233;
  margin-bottom: 4px;
}

.stats-label {
  font-size: 12px;
  color: #969799;
}

.profile-grid {
  margin-bottom: 10px;
}

.menu-icon {
  width: 20px;
  height: 20px;
  margin-right: 10px;
  object-fit: contain;
}

.profile-login-tip {
  margin-top: 10px;
}
</style>
