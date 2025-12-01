<template>
  <div class="config-editor">
    <el-form :model="formData" label-width="150px" :rules="rules" ref="formRef">
      <el-form-item label="是否启用" prop="enabled">
        <el-switch v-model="formData.enabled" />
      </el-form-item>
      
      <el-form-item label="是否需要审核" prop="requireAudit">
        <el-switch v-model="formData.requireAudit" />
      </el-form-item>
      
      <el-form-item label="手续费类型" prop="feeType">
        <el-select v-model="formData.feeType" placeholder="请选择手续费类型">
          <el-option label="无手续费" :value="0" />
          <el-option label="固定金额" :value="1" />
          <el-option label="百分比" :value="2" />
        </el-select>
      </el-form-item>
      
      <el-form-item 
        v-if="formData.feeType === 1" 
        label="手续费金额" 
        prop="feeAmount"
      >
        <el-input-number 
          v-model="formData.feeAmount" 
          :precision="8" 
          :min="0"
          style="width: 100%"
        />
      </el-form-item>
      
      <el-form-item 
        v-if="formData.feeType === 2" 
        label="手续费费率" 
        prop="feeRate"
      >
        <el-input-number 
          v-model="formData.feeRate" 
          :precision="8" 
          :min="0"
          :max="1"
          style="width: 100%"
        />
        <span style="margin-left: 10px; color: #909399">例如：0.01 表示 1%</span>
      </el-form-item>
      
      <el-form-item label="最小金额" prop="minAmount">
        <el-input-number 
          v-model="formData.minAmount" 
          :precision="8" 
          :min="0"
          style="width: 100%"
        />
      </el-form-item>
      
      <el-form-item label="最大金额" prop="maxAmount">
        <el-input-number 
          v-model="formData.maxAmount" 
          :precision="8" 
          :min="0"
          style="width: 100%"
        />
      </el-form-item>
      
      <el-form-item label="每日限额" prop="dailyLimit">
        <el-input-number 
          v-model="formData.dailyLimit" 
          :precision="8" 
          :min="0"
          style="width: 100%"
        />
      </el-form-item>
      
      <el-form-item label="每日次数限制" prop="dailyCountLimit">
        <el-input-number 
          v-model="formData.dailyCountLimit" 
          :min="0"
          style="width: 100%"
        />
      </el-form-item>
      
      <!-- 充值/提现特有字段 -->
      <el-form-item 
        v-if="category === 'recharge' || category === 'withdraw'"
        label="支持的支付方式" 
        prop="supportedMethods"
      >
        <el-select 
          v-model="formData.supportedMethods" 
          multiple 
          placeholder="请选择支持的支付方式"
          style="width: 100%"
        >
          <el-option label="银行卡" value="bank" />
          <el-option label="支付宝" value="alipay" />
          <el-option label="微信" value="wechat" />
        </el-select>
      </el-form-item>
      
      <el-form-item>
        <el-button type="primary" @click="handleSubmit">保存</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'
import { ElMessage } from 'element-plus'

const props = defineProps({
  category: {
    type: String,
    required: true
  },
  scope: {
    type: String,
    required: true
  },
  config: {
    type: Object,
    default: () => null
  }
})

const emit = defineEmits(['save'])

const formRef = ref(null)
const formData = ref({
  enabled: true,
  requireAudit: false,
  feeType: 0,
  feeAmount: null,
  feeRate: null,
  minAmount: null,
  maxAmount: null,
  dailyLimit: null,
  dailyCountLimit: null,
  supportedMethods: []
})

const rules = {
  feeAmount: [
    { 
      validator: (rule, value, callback) => {
        if (formData.value.feeType === 1 && (!value || value <= 0)) {
          callback(new Error('固定金额模式下，手续费金额必须大于0'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  feeRate: [
    { 
      validator: (rule, value, callback) => {
        if (formData.value.feeType === 2 && (!value || value <= 0 || value > 1)) {
          callback(new Error('百分比模式下，手续费费率必须在0-1之间'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 监听配置变化
watch(() => props.config, (newConfig) => {
  if (newConfig) {
    formData.value = {
      enabled: newConfig.enabled ?? true,
      requireAudit: newConfig.requireAudit ?? false,
      feeType: newConfig.feeType ?? 0,
      feeAmount: newConfig.feeAmount ?? null,
      feeRate: newConfig.feeRate ?? null,
      minAmount: newConfig.minAmount ?? null,
      maxAmount: newConfig.maxAmount ?? null,
      dailyLimit: newConfig.dailyLimit ?? null,
      dailyCountLimit: newConfig.dailyCountLimit ?? null,
      supportedMethods: newConfig.supportedMethods ?? []
    }
  }
}, { immediate: true, deep: true })

const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    emit('save', { ...formData.value })
  } catch (error) {
    console.error('表单验证失败:', error)
  }
}

const handleReset = () => {
  if (props.config) {
    formData.value = {
      enabled: props.config.enabled ?? true,
      requireAudit: props.config.requireAudit ?? false,
      feeType: props.config.feeType ?? 0,
      feeAmount: props.config.feeAmount ?? null,
      feeRate: props.config.feeRate ?? null,
      minAmount: props.config.minAmount ?? null,
      maxAmount: props.config.maxAmount ?? null,
      dailyLimit: props.config.dailyLimit ?? null,
      dailyCountLimit: props.config.dailyCountLimit ?? null,
      supportedMethods: props.config.supportedMethods ?? []
    }
  } else {
    formData.value = {
      enabled: true,
      requireAudit: false,
      feeType: 0,
      feeAmount: null,
      feeRate: null,
      minAmount: null,
      maxAmount: null,
      dailyLimit: null,
      dailyCountLimit: null,
      supportedMethods: []
    }
  }
  formRef.value?.resetFields()
}
</script>

<style scoped>
.config-editor {
  padding: 20px;
}
</style>

