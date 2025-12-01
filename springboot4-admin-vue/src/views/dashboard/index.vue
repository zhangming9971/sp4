<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: #409eff;">
              <el-icon :size="30"><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.userCount || 0 }}</div>
              <div class="stat-label">用户总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: #67c23a;">
              <el-icon :size="30"><UserFilled /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.roleCount || 0 }}</div>
              <div class="stat-label">角色总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: #e6a23c;">
              <el-icon :size="30"><Key /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.permissionCount || 0 }}</div>
              <div class="stat-label">权限总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: #f56c6c;">
              <el-icon :size="30"><Warning /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.onlineCount || 0 }}</div>
              <div class="stat-label">在线用户</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>系统信息</span>
            </div>
          </template>
          <div class="info-content">
            <el-descriptions :column="1" border>
              <el-descriptions-item label="系统名称">SpringBoot4 后台管理系统</el-descriptions-item>
              <el-descriptions-item label="系统版本">1.0.0</el-descriptions-item>
              <el-descriptions-item label="当前用户">{{ userStore.username || '未知' }}</el-descriptions-item>
              <el-descriptions-item label="用户ID">{{ userStore.userId || '未知' }}</el-descriptions-item>
              <el-descriptions-item label="登录时间">{{ loginTime }}</el-descriptions-item>
            </el-descriptions>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>快捷操作</span>
            </div>
          </template>
          <div class="quick-actions">
            <el-button type="primary" :icon="User" @click="$router.push('/system/user')">
              用户管理
            </el-button>
            <el-button type="success" :icon="UserFilled" @click="$router.push('/system/role')">
              角色管理
            </el-button>
            <el-button type="warning" :icon="Key" @click="$router.push('/system/permission')">
              权限管理
            </el-button>
            <el-button type="info" :icon="Setting" @click="$router.push('/profile')">
              个人中心
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { User, UserFilled, Key, Warning, Setting } from '@element-plus/icons-vue'
import { getUserList } from '@/api/user'
import { getRoleList } from '@/api/role'
import { getPermissionList } from '@/api/permission'
import { formatDateTime } from '@/utils'

const userStore = useUserStore()

const stats = ref({
  userCount: 0,
  roleCount: 0,
  permissionCount: 0,
  onlineCount: 0
})

const loginTime = ref('')

// 获取统计数据
const fetchStats = async () => {
  try {
    // 获取用户数量
    const userRes = await getUserList({ pageNo: 1, pageSize: 1 })
    if (userRes.code === 200) {
      stats.value.userCount = userRes.data?.total || 0
    }
    
    // 获取角色数量
    const roleRes = await getRoleList()
    if (roleRes.code === 200) {
      stats.value.roleCount = Array.isArray(roleRes.data) ? roleRes.data.length : 0
    }
    
    // 获取权限数量
    const permissionRes = await getPermissionList()
    if (permissionRes.code === 200) {
      stats.value.permissionCount = Array.isArray(permissionRes.data) ? permissionRes.data.length : 0
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

onMounted(() => {
  loginTime.value = formatDateTime(new Date())
  fetchStats()
})
</script>

<style lang="scss" scoped>
.dashboard {
  .stat-card {
    cursor: pointer;
    transition: all 0.3s;

    &:hover {
      transform: translateY(-5px);
    }

    .stat-content {
      display: flex;
      align-items: center;
      gap: 20px;

      .stat-icon {
        width: 60px;
        height: 60px;
        border-radius: 8px;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #fff;
      }

      .stat-info {
        flex: 1;

        .stat-value {
          font-size: 24px;
          font-weight: bold;
          color: #303133;
          margin-bottom: 8px;
        }

        .stat-label {
          font-size: 14px;
          color: #909399;
        }
      }
    }
  }

  .info-content {
    :deep(.el-descriptions__label) {
      font-weight: 500;
    }
  }

  .quick-actions {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;
  }
}
</style>

