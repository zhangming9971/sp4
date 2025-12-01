<template>
  <div class="config-content">
    <!-- 作用域Tab -->
    <el-tabs v-model="activeScope" @tab-change="handleScopeChange" class="scope-tabs">
      <el-tab-pane label="全局配置" name="global">
        <ConfigEditor 
          :category="category"
          :scope="'global'"
          :config="globalConfig"
          @save="handleSave"
        />
      </el-tab-pane>
      <el-tab-pane label="币种配置" name="fundType">
        <div class="fund-type-list">
          <el-table :data="fundTypes" border style="width: 100%">
            <el-table-column prop="code" label="币种代码" width="120" />
            <el-table-column prop="name" label="币种名称" width="150" />
            <el-table-column label="操作" width="200">
              <template #default="{ row }">
                <el-button 
                  link 
                  type="primary" 
                  @click="handleEditFundType(row)"
                >
                  编辑配置
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
        <!-- 币种配置编辑对话框 -->
        <el-dialog
          v-model="fundTypeDialogVisible"
          :title="`${editingFundType?.name} - ${categoryName}配置`"
          width="800px"
        >
          <ConfigEditor 
            v-if="editingFundType"
            :category="category"
            :scope="editingFundType.code"
            :config="fundTypeConfig"
            @save="handleSaveFundType"
          />
        </el-dialog>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import ConfigEditor from './ConfigEditor.vue'
import { getFundConfig, setFundConfig } from '@/api/fundConfig'

const props = defineProps({
  category: {
    type: String,
    required: true
  },
  fundTypes: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['refresh'])

const activeScope = ref('global')
const globalConfig = ref(null)
const fundTypeConfig = ref(null)
const fundTypeDialogVisible = ref(false)
const editingFundType = ref(null)

const categoryName = computed(() => {
  const names = {
    transfer: '划转',
    recharge: '充值',
    withdraw: '提现'
  }
  return names[props.category] || props.category
})

// 加载全局配置
const loadGlobalConfig = async () => {
  try {
    const res = await getFundConfig(props.category, 'global')
    if (res.code === 0 || res.code === 200) {
      globalConfig.value = res.data || {}
    }
  } catch (error) {
    console.error('加载全局配置失败:', error)
    ElMessage.error('加载全局配置失败')
  }
}

// 加载币种配置
const loadFundTypeConfig = async (fundTypeCode) => {
  try {
    const res = await getFundConfig(props.category, fundTypeCode)
    if (res.code === 0 || res.code === 200) {
      fundTypeConfig.value = res.data || {}
    }
  } catch (error) {
    console.error('加载币种配置失败:', error)
    ElMessage.error('加载币种配置失败')
  }
}

const handleScopeChange = () => {
  if (activeScope.value === 'global') {
    loadGlobalConfig()
  }
}

const handleEditFundType = async (fundType) => {
  editingFundType.value = fundType
  fundTypeDialogVisible.value = true
  await loadFundTypeConfig(fundType.code)
}

const handleSave = async (config) => {
  try {
    const res = await setFundConfig(props.category, 'global', config)
    if (res.code === 0 || res.code === 200) {
      ElMessage.success('保存成功')
      await loadGlobalConfig()
      emit('refresh')
    } else {
      ElMessage.error(res.message || '保存失败')
    }
  } catch (error) {
    console.error('保存配置失败:', error)
    ElMessage.error('保存配置失败')
  }
}

const handleSaveFundType = async (config) => {
  if (!editingFundType.value) return
  
  try {
    const res = await setFundConfig(props.category, editingFundType.value.code, config)
    if (res.code === 0 || res.code === 200) {
      ElMessage.success('保存成功')
      fundTypeDialogVisible.value = false
      emit('refresh')
    } else {
      ElMessage.error(res.message || '保存失败')
    }
  } catch (error) {
    console.error('保存配置失败:', error)
    ElMessage.error('保存配置失败')
  }
}

// 监听分类变化
watch(() => props.category, () => {
  if (activeScope.value === 'global') {
    loadGlobalConfig()
  }
}, { immediate: true })
</script>

<style scoped>
.config-content {
  padding: 20px 0;
}

.scope-tabs {
  margin-bottom: 20px;
}

.fund-type-list {
  margin-top: 20px;
}
</style>

