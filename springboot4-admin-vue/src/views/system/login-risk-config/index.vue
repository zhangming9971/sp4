<template>
  <div class="login-risk-config-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>登录风险配置管理</span>
          <div>
            <el-button 
              v-permission="'system:risk-config:create'"
              type="primary" 
              :icon="Plus" 
              @click="handleAdd"
            >
              新增配置
            </el-button>
          </div>
        </div>
      </template>

      <!-- 搜索表单 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="配置键">
          <el-input v-model="searchForm.configKey" placeholder="请输入配置键" clearable />
        </el-form-item>
        <el-form-item label="配置类型">
          <el-select v-model="searchForm.configType" placeholder="请选择" clearable>
            <el-option label="阈值" value="threshold" />
            <el-option label="列表" value="list" />
            <el-option label="开关" value="switch" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择" clearable>
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 配置表格 -->
      <el-table 
        v-loading="loading" 
        :data="tableData" 
        border 
        style="width: 100%"
      >
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="configKey" label="配置键" width="200" />
        <el-table-column prop="configValue" label="配置值" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <span v-if="row.configType === 'list'">
              <el-tag v-for="(item, index) in parseListValue(row.configValue)" :key="index" style="margin-right: 5px;">
                {{ item }}
              </el-tag>
            </span>
            <span v-else>{{ row.configValue }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="配置描述" width="250" show-overflow-tooltip />
        <el-table-column prop="configType" label="配置类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.configType === 'threshold' ? 'success' : row.configType === 'list' ? 'warning' : 'info'">
              {{ getConfigTypeText(row.configType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button 
              v-permission="'system:risk-config:update'"
              type="primary" 
              link 
              :icon="Edit" 
              @click="handleEdit(row)"
            >
              编辑
            </el-button>
            <el-button 
              v-permission="'system:risk-config:delete'"
              type="danger" 
              link 
              :icon="Delete" 
              @click="handleDelete(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.pageNo"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="700px"
    >
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="120px">
        <el-form-item label="配置键" prop="configKey">
          <el-input 
            v-model="formData.configKey" 
            placeholder="请输入配置键"
            :disabled="isEdit"
          />
        </el-form-item>
        <el-form-item label="配置值" prop="configValue">
          <el-input
            v-if="formData.configType !== 'list'"
            v-model="formData.configValue"
            type="textarea"
            :rows="3"
            placeholder="请输入配置值"
          />
          <div v-else>
            <el-tag
              v-for="(item, index) in listValue"
              :key="index"
              closable
              @close="removeListItem(index)"
              style="margin-right: 10px; margin-bottom: 10px;"
            >
              {{ item }}
            </el-tag>
            <el-input
              v-if="listInputVisible"
              ref="listInputRef"
              v-model="listInputValue"
              size="small"
              style="width: 150px;"
              @keyup.enter="addListItem"
              @blur="addListItem"
            />
            <el-button v-else size="small" @click="showListInput">+ 添加</el-button>
          </div>
        </el-form-item>
        <el-form-item label="配置描述" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="2"
            placeholder="请输入配置描述"
          />
        </el-form-item>
        <el-form-item label="配置类型" prop="configType">
          <el-select v-model="formData.configType" placeholder="请选择配置类型">
            <el-option label="阈值" value="threshold" />
            <el-option label="列表" value="list" />
            <el-option label="开关" value="switch" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Edit, Delete, Plus } from '@element-plus/icons-vue'
import {
  getRiskConfigList,
  getRiskConfigById,
  createRiskConfig,
  updateRiskConfig,
  deleteRiskConfig
} from '@/api/loginRiskConfig'

// 响应式数据
const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('新增配置')
const isEdit = ref(false)
const formRef = ref(null)
const listInputRef = ref(null)
const listInputVisible = ref(false)
const listInputValue = ref('')
const listValue = ref([])

// 搜索表单
const searchForm = reactive({
  configKey: '',
  configType: '',
  status: null
})

// 分页
const pagination = reactive({
  pageNo: 1,
  pageSize: 20,
  total: 0
})

// 表单数据
const formData = reactive({
  id: null,
  configKey: '',
  configValue: '',
  description: '',
  configType: 'threshold',
  status: 1
})

// 表单验证规则
const formRules = {
  configKey: [
    { required: true, message: '请输入配置键', trigger: 'blur' }
  ],
  configValue: [
    { required: true, message: '请输入配置值', trigger: 'blur' }
  ],
  configType: [
    { required: true, message: '请选择配置类型', trigger: 'change' }
  ]
}

// 获取配置类型文本
const getConfigTypeText = (type) => {
  const map = {
    'threshold': '阈值',
    'list': '列表',
    'switch': '开关'
  }
  return map[type] || type || '未知'
}

// 解析列表值
const parseListValue = (value) => {
  if (!value) return []
  try {
    return JSON.parse(value)
  } catch (e) {
    return []
  }
}

// 显示列表输入框
const showListInput = () => {
  listInputVisible.value = true
  nextTick(() => {
    listInputRef.value?.focus()
  })
}

// 添加列表项
const addListItem = () => {
  if (listInputValue.value && !listValue.value.includes(listInputValue.value)) {
    listValue.value.push(listInputValue.value)
    listInputValue.value = ''
  }
  listInputVisible.value = false
}

// 移除列表项
const removeListItem = (index) => {
  listValue.value.splice(index, 1)
}

// 获取配置列表
const fetchConfigList = async () => {
  loading.value = true
  try {
    const params = {
      pageNo: pagination.pageNo,
      pageSize: pagination.pageSize,
      ...searchForm
    }
    const response = await getRiskConfigList(params)
    if (response.code === 200) {
      tableData.value = response.data.list || []
      pagination.total = response.data.total || 0
    } else {
      ElMessage.error(response.message || '获取配置列表失败')
    }
  } catch (error) {
    console.error('获取配置列表失败:', error)
    ElMessage.error('获取配置列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.pageNo = 1
  fetchConfigList()
}

// 重置
const handleReset = () => {
  Object.assign(searchForm, {
    configKey: '',
    configType: '',
    status: null
  })
  handleSearch()
}

// 新增
const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增配置'
  Object.assign(formData, {
    id: null,
    configKey: '',
    configValue: '',
    description: '',
    configType: 'threshold',
    status: 1
  })
  listValue.value = []
  dialogVisible.value = true
}

// 编辑
const handleEdit = async (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑配置'
  try {
    const response = await getRiskConfigById(row.id)
    if (response.code === 200) {
      Object.assign(formData, response.data)
      if (formData.configType === 'list') {
        listValue.value = parseListValue(formData.configValue)
      } else {
        listValue.value = []
      }
      dialogVisible.value = true
    } else {
      ElMessage.error(response.message || '获取配置详情失败')
    }
  } catch (error) {
    console.error('获取配置详情失败:', error)
    ElMessage.error('获取配置详情失败')
  }
}

// 提交
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        // 如果是列表类型，需要将数组转换为JSON字符串
        if (formData.configType === 'list') {
          formData.configValue = JSON.stringify(listValue.value)
        }
        
        if (isEdit.value) {
          await updateRiskConfig(formData.id, formData)
          ElMessage.success('更新成功')
        } else {
          await createRiskConfig(formData)
          ElMessage.success('创建成功')
        }
        dialogVisible.value = false
        fetchConfigList()
      } catch (error) {
        console.error('保存失败:', error)
        ElMessage.error('保存失败')
      }
    }
  })
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这条配置吗？', '提示', {
      type: 'warning'
    })
    await deleteRiskConfig(row.id)
    ElMessage.success('删除成功')
    fetchConfigList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

// 分页变化
const handleSizeChange = () => {
  pagination.pageNo = 1
  fetchConfigList()
}

const handlePageChange = () => {
  fetchConfigList()
}

// 监听配置类型变化
import { watch } from 'vue'
watch(() => formData.configType, (newType) => {
  if (newType === 'list') {
    if (!formData.configValue) {
      listValue.value = []
    } else {
      listValue.value = parseListValue(formData.configValue)
    }
  } else {
    listValue.value = []
  }
})

// 初始化
onMounted(() => {
  fetchConfigList()
})
</script>

<style scoped>
.login-risk-config-management {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>

