<template>
  <div class="config-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>配置管理</span>
          <el-button 
            v-permission="'system:config:add'"
            type="primary" 
            :icon="Plus" 
            @click="handleAdd"
          >
            新增配置
          </el-button>
        </div>
      </template>

      <!-- 搜索表单 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="配置键">
          <el-input v-model="searchForm.configKey" placeholder="请输入配置键" clearable />
        </el-form-item>
        <el-form-item label="配置分组">
          <el-select v-model="searchForm.configGroup" placeholder="请选择配置分组" clearable>
            <el-option label="系统配置" value="system" />
            <el-option label="上传配置" value="upload" />
            <el-option label="验证码配置" value="captcha" />
            <el-option label="JWT配置" value="jwt" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 配置表格（按分组显示） -->
      <el-collapse v-model="activeGroups" class="config-collapse">
        <el-collapse-item 
          v-for="group in groupedConfigs" 
          :key="group.groupName" 
          :name="group.groupName"
        >
          <template #title>
            <div class="group-header">
              <span class="group-name">{{ group.groupName || '未分组' }}</span>
              <el-tag size="small" type="info">{{ group.configs.length }} 项</el-tag>
            </div>
          </template>
          <el-table 
            :data="group.configs" 
            border 
            style="width: 100%"
            @selection-change="handleSelectionChange"
          >
            <el-table-column type="selection" width="55" />
            <el-table-column type="index" label="序号" width="60" />
            <el-table-column prop="name" label="配置名称" width="150" />
            <el-table-column prop="configKey" label="配置键" width="200" />
            <el-table-column prop="configValue" label="配置值" min-width="200">
              <template #default="{ row }">
                <div class="config-value-cell">
                  <span class="config-value-text" :title="row.configValue">
                    {{ formatConfigValue(row.configValue, row.configType) }}
                  </span>
                  <el-button
                    link
                    type="primary"
                    size="small"
                    :icon="DocumentCopy"
                    @click="handleCopyValue(row.configValue)"
                    style="margin-left: 8px"
                  >
                    复制
                  </el-button>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="configType" label="类型" width="100">
              <template #default="{ row }">
                <el-tag size="small">
                  {{ getConfigTypeLabel(row.configType) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="configGroup" label="分组" width="120" />
            <el-table-column prop="isSystem" label="系统配置" width="100">
              <template #default="{ row }">
                <el-tag :type="row.isSystem === 1 ? 'warning' : 'info'" size="small">
                  {{ row.isSystem === 1 ? '是' : '否' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="isEncrypted" label="加密" width="80">
              <template #default="{ row }">
                <el-tag :type="row.isEncrypted === 1 ? 'success' : 'info'" size="small">
                  {{ row.isEncrypted === 1 ? '是' : '否' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
                  {{ row.status === 1 ? '启用' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="sort" label="排序" width="80" />
            <el-table-column prop="remark" label="备注" min-width="150" show-overflow-tooltip />
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button 
                  v-permission="'system:config:edit'"
                  type="primary" 
                  link 
                  :icon="Edit" 
                  @click="handleEdit(row)"
                >
                  编辑
                </el-button>
                <el-button 
                  v-permission="'system:config:edit'"
                  type="primary" 
                  link 
                  :icon="Setting" 
                  @click="handleQuickEdit(row)"
                >
                  快速编辑
                </el-button>
                <el-button 
                  v-permission="'system:config:delete'"
                  type="danger" 
                  link 
                  :icon="Delete" 
                  :disabled="row.isSystem === 1"
                  @click="handleDelete(row)"
                >
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-collapse-item>
      </el-collapse>

      <!-- 批量操作 -->
      <div v-if="selectedRows.length > 0" class="batch-actions">
        <el-button 
          v-permission="'system:config:edit'"
          type="primary" 
          :icon="Check"
          @click="handleBatchEnable"
        >
          批量启用
        </el-button>
        <el-button 
          v-permission="'system:config:edit'"
          type="warning" 
          :icon="Close"
          @click="handleBatchDisable"
        >
          批量禁用
        </el-button>
        <el-button 
          v-permission="'system:config:delete'"
          type="danger" 
          :icon="Delete"
          @click="handleBatchDelete"
        >
          批量删除
        </el-button>
      </div>

      <!-- 分页 -->
      <div class="pagination">
        <el-button-group>
          <el-button 
            v-permission="'system:config:add'"
            :icon="Upload"
            @click="handleImport"
          >
            导入
          </el-button>
          <el-button 
            v-permission="'system:config:query'"
            :icon="Download"
            @click="handleExport"
          >
            导出
          </el-button>
        </el-button-group>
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

    <!-- 配置表单对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="700px"
      @close="resetForm"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
      >
        <el-form-item label="配置名称" prop="name">
          <el-input v-model="formData.name" placeholder="请输入配置名称" />
        </el-form-item>
        <el-form-item label="配置键" prop="configKey">
          <el-input 
            v-model="formData.configKey" 
            placeholder="请输入配置键（唯一）"
            :disabled="isEdit"
          />
        </el-form-item>
        <el-form-item label="配置值" prop="configValue">
          <el-input 
            v-model="formData.configValue" 
            type="textarea"
            :rows="4"
            placeholder="请输入配置值"
          />
        </el-form-item>
        <el-form-item label="配置类型" prop="configType">
          <el-select v-model="formData.configType" placeholder="请选择配置类型">
            <el-option label="字符串" :value="1" />
            <el-option label="数字" :value="2" />
            <el-option label="布尔值" :value="3" />
            <el-option label="JSON" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="配置分组" prop="configGroup">
          <el-input v-model="formData.configGroup" placeholder="请输入配置分组" />
        </el-form-item>
        <el-form-item label="是否系统配置" prop="isSystem">
          <el-radio-group v-model="formData.isSystem">
            <el-radio :label="1">是</el-radio>
            <el-radio :label="0">否</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="是否加密" prop="isEncrypted">
          <el-radio-group v-model="formData.isEncrypted">
            <el-radio :label="1">是</el-radio>
            <el-radio :label="0">否</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="formData.sort" :min="0" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input 
            v-model="formData.remark" 
            type="textarea"
            :rows="2"
            placeholder="请输入备注"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 快速编辑对话框 -->
    <el-dialog
      v-model="quickEditDialogVisible"
      title="快速编辑配置值"
      width="500px"
    >
      <el-form label-width="100px">
        <el-form-item label="配置键">
          <el-input v-model="quickEditFormData.configKey" disabled />
        </el-form-item>
        <el-form-item label="配置值">
          <el-input 
            v-model="quickEditFormData.configValue" 
            type="textarea"
            :rows="4"
            placeholder="请输入配置值"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="quickEditDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleQuickEditSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete, Search, Refresh, Setting, DocumentCopy, Check, Close, Upload, Download } from '@element-plus/icons-vue'
import {
  getConfigList,
  getConfigById,
  createConfig,
  updateConfig,
  updateConfigValue,
  deleteConfig,
  batchDeleteConfigs,
  batchEnableConfigs,
  batchDisableConfigs
} from '@/api/config'

const loading = ref(false)
const tableData = ref([])
const selectedRows = ref([])
const dialogVisible = ref(false)
const quickEditDialogVisible = ref(false)
const isEdit = ref(false)
const currentConfigId = ref(null)
const formRef = ref(null)
const activeGroups = ref([]) // 展开的分组

const searchForm = reactive({
  configKey: '',
  configGroup: '',
  status: null
})

const pagination = reactive({
  pageNo: 1,
  pageSize: 10,
  total: 0
})

const formData = reactive({
  name: '',
  configKey: '',
  configValue: '',
  configType: 1,
  configGroup: '',
  isSystem: 0,
  isEncrypted: 0,
  sort: 0,
  status: 1,
  remark: ''
})

const quickEditFormData = reactive({
  configKey: '',
  configValue: ''
})

const formRules = {
  name: [{ required: true, message: '请输入配置名称', trigger: 'blur' }],
  configKey: [{ required: true, message: '请输入配置键', trigger: 'blur' }],
  configValue: [{ required: true, message: '请输入配置值', trigger: 'blur' }],
  configType: [{ required: true, message: '请选择配置类型', trigger: 'change' }]
}

const dialogTitle = computed(() => isEdit.value ? '编辑配置' : '新增配置')

// 按分组组织配置数据
const groupedConfigs = computed(() => {
  const groups = new Map()
  
  // 将所有配置按分组分类
  tableData.value.forEach(config => {
    const groupName = config.configGroup || '未分组'
    if (!groups.has(groupName)) {
      groups.set(groupName, {
        groupName: groupName,
        configs: []
      })
    }
    groups.get(groupName).configs.push(config)
  })
  
  // 转换为数组并排序
  const result = Array.from(groups.values())
  result.sort((a, b) => {
    // 未分组排在最后
    if (a.groupName === '未分组') return 1
    if (b.groupName === '未分组') return -1
    return a.groupName.localeCompare(b.groupName)
  })
  
  // 默认展开所有分组
  if (activeGroups.value.length === 0) {
    activeGroups.value = result.map(g => g.groupName)
  }
  
  return result
})

// 获取配置类型标签
const getConfigTypeLabel = (type) => {
  const typeMap = {
    1: '字符串',
    2: '数字',
    3: '布尔值',
    4: 'JSON'
  }
  return typeMap[type] || '未知'
}

// 格式化配置值显示
const formatConfigValue = (value, type) => {
  if (!value) return '-'
  if (type === 4) {
    // JSON类型，尝试格式化
    try {
      const obj = JSON.parse(value)
      return JSON.stringify(obj, null, 2)
    } catch (e) {
      return value
    }
  }
  // 字符串过长时截断
  if (value.length > 50) {
    return value.substring(0, 50) + '...'
  }
  return value
}

// 复制配置值
const handleCopyValue = async (value) => {
  try {
    await navigator.clipboard.writeText(value)
    ElMessage.success('复制成功')
  } catch (error) {
    // 降级方案
    const textarea = document.createElement('textarea')
    textarea.value = value
    document.body.appendChild(textarea)
    textarea.select()
    document.execCommand('copy')
    document.body.removeChild(textarea)
    ElMessage.success('复制成功')
  }
}

// 选择变化
const handleSelectionChange = (selection) => {
  selectedRows.value = selection
}

// 批量启用
const handleBatchEnable = () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要启用的配置')
    return
  }
  ElMessageBox.confirm(`确定要启用选中的 ${selectedRows.value.length} 条配置吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const ids = selectedRows.value.map(row => row.id)
      const res = await batchEnableConfigs(ids)
      if (res.code === 200) {
        ElMessage.success('批量启用成功')
        selectedRows.value = []
        fetchConfigList()
      }
    } catch (error) {
      ElMessage.error('批量启用失败')
    }
  })
}

// 批量禁用
const handleBatchDisable = () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要禁用的配置')
    return
  }
  ElMessageBox.confirm(`确定要禁用选中的 ${selectedRows.value.length} 条配置吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const ids = selectedRows.value.map(row => row.id)
      const res = await batchDisableConfigs(ids)
      if (res.code === 200) {
        ElMessage.success('批量禁用成功')
        selectedRows.value = []
        fetchConfigList()
      }
    } catch (error) {
      ElMessage.error('批量禁用失败')
    }
  })
}

// 批量删除
const handleBatchDelete = () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要删除的配置')
    return
  }
  // 检查是否有系统配置
  const systemConfigs = selectedRows.value.filter(row => row.isSystem === 1)
  if (systemConfigs.length > 0) {
    ElMessage.warning('选中的配置中包含系统配置，系统配置不可删除')
    return
  }
  ElMessageBox.confirm(`确定要删除选中的 ${selectedRows.value.length} 条配置吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const ids = selectedRows.value.map(row => row.id)
      const res = await batchDeleteConfigs(ids)
      if (res.code === 200) {
        ElMessage.success('批量删除成功')
        selectedRows.value = []
        fetchConfigList()
      }
    } catch (error) {
      ElMessage.error(error.response?.data?.message || '批量删除失败')
    }
  })
}

// 导入配置
const handleImport = () => {
  ElMessage.info('导入功能开发中...')
  // TODO: 实现导入功能
}

// 导出配置
const handleExport = async () => {
  try {
    const res = await getConfigList({ pageNo: 1, pageSize: 10000 })
    if (res.code === 200) {
      let data = []
      if (Array.isArray(res.data)) {
        data = res.data
      } else if (res.data?.list) {
        data = res.data.list
      } else if (res.data?.records) {
        data = res.data.records
      }
      const jsonStr = JSON.stringify(data, null, 2)
      const blob = new Blob([jsonStr], { type: 'application/json' })
      const url = URL.createObjectURL(blob)
      const link = document.createElement('a')
      link.href = url
      link.download = `configs_${new Date().getTime()}.json`
      document.body.appendChild(link)
      link.click()
      document.body.removeChild(link)
      URL.revokeObjectURL(url)
      ElMessage.success('导出成功')
    }
  } catch (error) {
    ElMessage.error('导出失败')
  }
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
    const res = await getConfigList(params)
    if (res.code === 200) {
      // 兼容不同的数据结构
      if (Array.isArray(res.data)) {
        tableData.value = res.data
        pagination.total = res.data.length
      } else if (res.data?.list) {
        tableData.value = res.data.list
        pagination.total = res.data.total || 0
      } else if (res.data?.records) {
        tableData.value = res.data.records
        pagination.total = res.data.total || 0
      } else {
        tableData.value = []
        pagination.total = 0
      }
      
      // 如果有搜索条件，只展开匹配的分组
      if (searchForm.configGroup) {
        activeGroups.value = [searchForm.configGroup]
      } else if (searchForm.configKey || searchForm.status !== null) {
        // 有搜索条件时，展开所有包含匹配项的分组
        const matchedGroups = new Set()
        tableData.value.forEach(config => {
          matchedGroups.add(config.configGroup || '未分组')
        })
        activeGroups.value = Array.from(matchedGroups)
      } else {
        // 无搜索条件时，展开所有分组
        const allGroups = new Set()
        tableData.value.forEach(config => {
          allGroups.add(config.configGroup || '未分组')
        })
        activeGroups.value = Array.from(allGroups)
      }
    }
  } catch (error) {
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
  searchForm.configKey = ''
  searchForm.configGroup = ''
  searchForm.status = null
  handleSearch()
}

// 新增
const handleAdd = () => {
  isEdit.value = false
  dialogVisible.value = true
  resetForm()
}

// 编辑
const handleEdit = async (row) => {
  isEdit.value = true
  currentConfigId.value = row.id
  try {
    const res = await getConfigById(row.id)
    if (res.code === 200) {
      Object.assign(formData, {
        name: res.data.name,
        configKey: res.data.configKey,
        configValue: res.data.configValue,
        configType: res.data.configType,
        configGroup: res.data.configGroup || '',
        isSystem: res.data.isSystem,
        isEncrypted: res.data.isEncrypted,
        sort: res.data.sort || 0,
        status: res.data.status,
        remark: res.data.remark || ''
      })
      dialogVisible.value = true
    }
  } catch (error) {
    ElMessage.error('获取配置详情失败')
  }
}

// 快速编辑
const handleQuickEdit = (row) => {
  quickEditFormData.configKey = row.configKey
  quickEditFormData.configValue = row.configValue
  quickEditDialogVisible.value = true
}

// 删除
const handleDelete = (row) => {
  if (row.isSystem === 1) {
    ElMessage.warning('系统配置不可删除')
    return
  }
  ElMessageBox.confirm('确定要删除该配置吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteConfig(row.id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        fetchConfigList()
      }
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (isEdit.value) {
          const res = await updateConfig(currentConfigId.value, formData)
          if (res.code === 200) {
            ElMessage.success('更新成功')
            dialogVisible.value = false
            fetchConfigList()
          }
        } else {
          const res = await createConfig(formData)
          if (res.code === 200) {
            ElMessage.success('创建成功')
            dialogVisible.value = false
            fetchConfigList()
          }
        }
      } catch (error) {
        ElMessage.error(isEdit.value ? '更新失败' : '创建失败')
      }
    }
  })
}

// 快速编辑提交
const handleQuickEditSubmit = async () => {
  try {
    const res = await updateConfigValue(
      quickEditFormData.configKey,
      quickEditFormData.configValue
    )
    if (res.code === 200) {
      ElMessage.success('更新成功')
      quickEditDialogVisible.value = false
      fetchConfigList()
    }
  } catch (error) {
    ElMessage.error('更新失败')
  }
}

// 重置表单
const resetForm = () => {
  Object.assign(formData, {
    name: '',
    configKey: '',
    configValue: '',
    configType: 1,
    configGroup: '',
    isSystem: 0,
    isEncrypted: 0,
    sort: 0,
    status: 1,
    remark: ''
  })
  formRef.value?.resetFields()
}

// 分页
const handleSizeChange = () => {
  fetchConfigList()
}

const handlePageChange = () => {
  fetchConfigList()
}

onMounted(() => {
  fetchConfigList()
})
</script>

<style scoped>
.config-management {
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

.batch-actions {
  margin-top: 20px;
  margin-bottom: 10px;
}

.batch-actions .el-button {
  margin-right: 10px;
}

.config-value-cell {
  display: flex;
  align-items: center;
}

.config-value-text {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.config-collapse {
  margin-bottom: 20px;
}

.group-header {
  display: flex;
  align-items: center;
  gap: 10px;
}

.group-name {
  font-weight: 500;
  font-size: 14px;
}
</style>

