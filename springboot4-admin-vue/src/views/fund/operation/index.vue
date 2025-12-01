<template>
  <div class="fund-operation">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>资金操作</span>
        </div>
      </template>

      <!-- 操作表单 -->
      <el-form :model="operationForm" :rules="rules" ref="operationFormRef" label-width="120px" class="operation-form">
        <el-form-item label="操作类型" prop="operationType">
          <el-select v-model="operationForm.operationType" placeholder="请选择操作类型" style="width: 100%">
            <el-option label="充值" value="recharge" />
            <el-option label="提现" value="withdraw" />
            <el-option label="划转" value="transfer" />
            <el-option label="冻结" value="freeze" />
            <el-option label="解冻" value="unfreeze" />
            <el-option label="消费" value="consume" />
            <el-option label="赠送" value="gift" />
          </el-select>
        </el-form-item>

        <el-form-item label="用户ID" prop="userId">
          <el-input-number v-model="operationForm.userId" :min="1" style="width: 100%" />
        </el-form-item>

        <el-form-item label="资金类型ID" prop="fundTypeId">
          <el-input-number v-model="operationForm.fundTypeId" :min="1" style="width: 100%" />
        </el-form-item>

        <el-form-item label="操作金额" prop="amount">
          <el-input-number v-model="operationForm.amount" :min="0" :precision="8" style="width: 100%" />
        </el-form-item>

        <el-form-item label="目标资金类型ID" v-if="operationForm.operationType === 'transfer'">
          <el-input-number v-model="operationForm.toFundTypeId" :min="1" style="width: 100%" />
        </el-form-item>

        <el-form-item label="目标用户ID" v-if="operationForm.operationType === 'gift'">
          <el-input-number v-model="operationForm.toUserId" :min="1" style="width: 100%" />
        </el-form-item>

        <el-form-item label="支付方式" v-if="operationForm.operationType === 'recharge'">
          <el-input v-model="operationForm.paymentMethod" placeholder="请输入支付方式" />
        </el-form-item>

        <el-form-item label="提现方式" v-if="operationForm.operationType === 'withdraw'">
          <el-input v-model="operationForm.withdrawMethod" placeholder="请输入提现方式" />
        </el-form-item>

        <el-form-item label="业务类型">
          <el-input v-model="operationForm.businessType" placeholder="请输入业务类型（可选）" />
        </el-form-item>

        <el-form-item label="业务ID">
          <el-input v-model="operationForm.businessId" placeholder="请输入业务ID（可选）" />
        </el-form-item>

        <el-form-item label="操作描述">
          <el-input v-model="operationForm.description" type="textarea" :rows="3" placeholder="请输入操作描述（可选）" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :icon="Check" @click="handleExecute" :loading="executing">执行操作</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 操作结果 -->
      <el-card v-if="operationResult" shadow="hover" style="margin-top: 20px">
        <template #header>
          <span>操作结果</span>
        </template>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="操作状态">
            <el-tag :type="operationResult.success ? 'success' : 'danger'">
              {{ operationResult.success ? '成功' : '失败' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="操作类型">{{ operationResult.operationType }}</el-descriptions-item>
          <el-descriptions-item label="操作金额">{{ formatAmount(operationResult.amount) }}</el-descriptions-item>
          <el-descriptions-item label="手续费">{{ formatAmount(operationResult.fee) }}</el-descriptions-item>
          <el-descriptions-item label="实际金额">{{ formatAmount(operationResult.actualAmount) }}</el-descriptions-item>
          <el-descriptions-item label="操作前可用余额">{{ formatAmount(operationResult.availableBalanceBefore) }}</el-descriptions-item>
          <el-descriptions-item label="操作后可用余额">{{ formatAmount(operationResult.availableBalanceAfter) }}</el-descriptions-item>
          <el-descriptions-item label="操作前冻结余额">{{ formatAmount(operationResult.frozenBalanceBefore) }}</el-descriptions-item>
          <el-descriptions-item label="操作后冻结余额">{{ formatAmount(operationResult.frozenBalanceAfter) }}</el-descriptions-item>
          <el-descriptions-item label="消息" :span="2">{{ operationResult.message }}</el-descriptions-item>
        </el-descriptions>
      </el-card>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { Check } from '@element-plus/icons-vue'
import { executeFundOperation } from '@/api/fundOperation'

const operationFormRef = ref(null)
const executing = ref(false)
const operationResult = ref(null)

const operationForm = reactive({
  operationType: '',
  userId: null,
  fundTypeId: null,
  amount: null,
  toFundTypeId: null,
  toUserId: null,
  paymentMethod: '',
  withdrawMethod: '',
  businessType: '',
  businessId: '',
  description: ''
})

const rules = {
  operationType: [{ required: true, message: '请选择操作类型', trigger: 'change' }],
  userId: [{ required: true, message: '请输入用户ID', trigger: 'blur' }],
  fundTypeId: [{ required: true, message: '请输入资金类型ID', trigger: 'blur' }],
  amount: [{ required: true, message: '请输入操作金额', trigger: 'blur' }],
  toFundTypeId: [
    { 
      required: true, 
      message: '请输入目标资金类型ID', 
      trigger: 'blur',
      validator: (rule, value, callback) => {
        if (operationForm.operationType === 'transfer' && !value) {
          callback(new Error('划转操作必须指定目标资金类型ID'))
        } else {
          callback()
        }
      }
    }
  ],
  toUserId: [
    { 
      required: true, 
      message: '请输入目标用户ID', 
      trigger: 'blur',
      validator: (rule, value, callback) => {
        if (operationForm.operationType === 'gift' && !value) {
          callback(new Error('赠送操作必须指定目标用户ID'))
        } else {
          callback()
        }
      }
    }
  ]
}

const handleExecute = async () => {
  if (!operationFormRef.value) return
  
  await operationFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    executing.value = true
    try {
      const res = await executeFundOperation(operationForm)
      if (res.code === 0 || res.code === 200) {
        operationResult.value = res.data
        ElMessage.success('操作执行成功')
      } else {
        operationResult.value = res.data || { success: false, message: res.message || '操作失败' }
        ElMessage.error(res.message || '操作失败')
      }
    } catch (error) {
      ElMessage.error('操作执行失败：' + (error.message || '未知错误'))
      operationResult.value = { success: false, message: error.message || '未知错误' }
    } finally {
      executing.value = false
    }
  })
}

const handleReset = () => {
  operationFormRef.value?.resetFields()
  operationResult.value = null
}

const formatAmount = (amount) => {
  if (amount == null) return '-'
  return new Intl.NumberFormat('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 8
  }).format(amount)
}
</script>

<style scoped>
.fund-operation {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.operation-form {
  max-width: 800px;
}
</style>

