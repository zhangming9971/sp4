<template>
  <div class="user-2fa-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>2FA（双因素认证）管理</span>
        </div>
      </template>

      <div v-if="!twoFAInfo || !twoFAInfo.enabled" class="setup-section">
        <el-alert
          title="2FA未启用"
          type="info"
          :closable="false"
          show-icon
        >
          <template #default>
            <div style="margin-top: 10px;">
              <p>双因素认证（2FA）可以为您的账户提供额外的安全保护。</p>
              <p>启用后，登录时需要输入Google Authenticator生成的6位验证码。</p>
              <el-button type="primary" :icon="Plus" @click="handleGenerateSecret" style="margin-top: 10px;">
                启用2FA
              </el-button>
            </div>
          </template>
        </el-alert>
      </div>

      <div v-else class="enabled-section">
        <el-alert
          title="2FA已启用"
          type="success"
          :closable="false"
          show-icon
        >
          <template #default>
            <div style="margin-top: 10px;">
              <p>您的账户已启用双因素认证。</p>
              <p>最后验证时间：{{ twoFAInfo.lastVerifiedTime || '无' }}</p>
              <el-button type="danger" :icon="Delete" @click="handleDisable" style="margin-top: 10px;">
                禁用2FA
              </el-button>
            </div>
          </template>
        </el-alert>
      </div>

      <!-- 生成密钥对话框 -->
      <el-dialog
        v-model="generateDialogVisible"
        title="启用2FA"
        width="600px"
      >
        <div v-if="secretKeyInfo">
          <el-steps :active="currentStep" finish-status="success" align-center>
            <el-step title="扫描QR码" />
            <el-step title="验证验证码" />
            <el-step title="完成" />
          </el-steps>

          <div v-if="currentStep === 0" style="margin-top: 30px; text-align: center;">
            <p style="margin-bottom: 20px;">请使用Google Authenticator扫描以下QR码：</p>
            <div style="margin-bottom: 20px;">
              <img :src="secretKeyInfo.qrCodeBase64" alt="QR Code" style="max-width: 300px; border: 1px solid #ddd; padding: 10px; background: white;" />
            </div>
            <p style="color: #909399; font-size: 12px; margin-bottom: 10px;">
              或者手动输入密钥：<code style="background: #f5f5f5; padding: 5px; border-radius: 4px;">{{ secretKeyInfo.secretKey }}</code>
            </p>
            <el-alert
              title="备用验证码"
              type="warning"
              :closable="false"
              style="margin-top: 20px;"
            >
              <template #default>
                <p>请妥善保管以下备用验证码，用于紧急情况：</p>
                <div style="margin-top: 10px;">
                  <el-tag 
                    v-for="(code, index) in secretKeyInfo.backupCodes" 
                    :key="index" 
                    style="margin-right: 5px; margin-bottom: 5px;"
                  >
                    {{ code }}
                  </el-tag>
                </div>
              </template>
            </el-alert>
            <el-button type="primary" @click="currentStep = 1" style="margin-top: 20px;">
              下一步：验证验证码
            </el-button>
          </div>

          <div v-if="currentStep === 1" style="margin-top: 30px;">
            <el-form :model="verifyForm" :rules="verifyRules" ref="verifyFormRef" label-width="120px">
              <el-form-item label="验证码" prop="verificationCode">
                <el-input
                  v-model="verifyForm.verificationCode"
                  placeholder="请输入Google Authenticator中的6位验证码"
                  maxlength="6"
                  style="width: 200px;"
                />
                <div style="margin-top: 10px; color: #909399; font-size: 12px;">
                  请输入Google Authenticator应用显示的6位数字验证码
                </div>
              </el-form-item>
            </el-form>
            <div style="text-align: center; margin-top: 20px;">
              <el-button @click="currentStep = 0">上一步</el-button>
              <el-button type="primary" @click="handleEnable2FA">启用2FA</el-button>
            </div>
          </div>

          <div v-if="currentStep === 2" style="margin-top: 30px; text-align: center;">
            <el-result icon="success" title="2FA启用成功" sub-title="您的账户已成功启用双因素认证">
              <template #extra>
                <el-button type="primary" @click="generateDialogVisible = false; fetch2FAInfo()">确定</el-button>
              </template>
            </el-result>
          </div>
        </div>
      </el-dialog>

      <!-- 禁用确认对话框 -->
      <el-dialog
        v-model="disableDialogVisible"
        title="禁用2FA"
        width="500px"
      >
        <el-alert
          title="警告"
          type="warning"
          :closable="false"
        >
          <template #default>
            <p>禁用2FA后，您的账户将失去额外的安全保护。</p>
            <p>确定要禁用吗？</p>
          </template>
        </el-alert>
        <template #footer>
          <el-button @click="disableDialogVisible = false">取消</el-button>
          <el-button type="danger" @click="confirmDisable">确定禁用</el-button>
        </template>
      </el-dialog>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Delete } from '@element-plus/icons-vue'
import {
  generateSecretKey,
  enable2FA,
  disable2FA,
  get2FAInfo,
  is2FAEnabled
} from '@/api/user2FA'

// 响应式数据
const twoFAInfo = ref(null)
const generateDialogVisible = ref(false)
const disableDialogVisible = ref(false)
const secretKeyInfo = ref(null)
const currentStep = ref(0)
const verifyFormRef = ref(null)

// 验证表单
const verifyForm = reactive({
  verificationCode: ''
})

// 验证规则
const verifyRules = {
  verificationCode: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { pattern: /^\d{6}$/, message: '验证码必须是6位数字', trigger: 'blur' }
  ]
}

// 获取2FA信息
const fetch2FAInfo = async () => {
  try {
    const response = await get2FAInfo()
    if (response.code === 200) {
      twoFAInfo.value = response.data
    } else {
      ElMessage.error(response.message || '获取2FA信息失败')
    }
  } catch (error) {
    console.error('获取2FA信息失败:', error)
    ElMessage.error('获取2FA信息失败')
  }
}

// 生成密钥
const handleGenerateSecret = async () => {
  try {
    const response = await generateSecretKey()
    if (response.code === 200) {
      secretKeyInfo.value = response.data
      currentStep.value = 0
      generateDialogVisible.value = true
    } else {
      ElMessage.error(response.message || '生成密钥失败')
    }
  } catch (error) {
    console.error('生成密钥失败:', error)
    ElMessage.error('生成密钥失败')
  }
}

// 启用2FA
const handleEnable2FA = async () => {
  if (!verifyFormRef.value) return
  
  await verifyFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const response = await enable2FA({
          secretKey: secretKeyInfo.value.secretKey,
          verificationCode: parseInt(verifyForm.verificationCode)
        })
        
        if (response.code === 200 && response.data) {
          currentStep.value = 2
          ElMessage.success('2FA启用成功')
        } else {
          ElMessage.error('验证码错误，请重试')
        }
      } catch (error) {
        console.error('启用2FA失败:', error)
        ElMessage.error('启用2FA失败')
      }
    }
  })
}

// 禁用2FA
const handleDisable = () => {
  disableDialogVisible.value = true
}

// 确认禁用
const confirmDisable = async () => {
  try {
    await disable2FA()
    ElMessage.success('2FA已禁用')
    disableDialogVisible.value = false
    fetch2FAInfo()
  } catch (error) {
    console.error('禁用2FA失败:', error)
    ElMessage.error('禁用2FA失败')
  }
}

// 初始化
onMounted(() => {
  fetch2FAInfo()
})
</script>

<style scoped>
.user-2fa-management {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.setup-section,
.enabled-section {
  margin-bottom: 20px;
}
</style>

