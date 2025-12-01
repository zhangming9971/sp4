<template>
  <div class="dict-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>字典管理</span>
          <el-button 
            v-permission="'system:dict:add'"
            type="primary" 
            :icon="Plus" 
            @click="handleAddDict"
          >
            新增字典类型
          </el-button>
        </div>
      </template>

      <!-- 搜索表单 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="字典名称">
          <el-input v-model="dictSearchKeyword" placeholder="请输入字典名称或编码" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 字典类型表格 -->
      <el-table
        v-loading="dictLoading"
        :data="filteredDictList"
        border
        style="width: 100%"
      >
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="name" label="字典名称" />
        <el-table-column prop="code" label="编码" width="150" />
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button 
              v-permission="'system:dict:edit'"
              type="primary" 
              link 
              size="small"
              :icon="Edit" 
              @click="handleEditDict(row)"
            >
              编辑
            </el-button>
            <el-button 
              type="info" 
              link 
              size="small"
              :icon="List"
              @click="handleManageDictItems(row)"
            >
              字典项
            </el-button>
            <el-button 
              v-permission="'system:dict:delete'"
              type="danger" 
              link 
              size="small"
              :icon="Delete" 
              @click="handleDeleteDict(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 字典类型表单对话框 -->
    <el-dialog
      v-model="dictDialogVisible"
      :title="dictDialogTitle"
      width="600px"
      @close="resetDictForm"
    >
      <el-form
        ref="dictFormRef"
        :model="dictFormData"
        :rules="dictFormRules"
        label-width="100px"
      >
        <el-form-item label="字典名称" prop="name">
          <el-input v-model="dictFormData.name" placeholder="请输入字典名称" />
        </el-form-item>
        <el-form-item label="字典编码" prop="code">
          <el-input 
            v-model="dictFormData.code" 
            placeholder="请输入字典编码（唯一）"
            :disabled="isEditDict"
          />
        </el-form-item>
        <el-form-item label="字典描述" prop="description">
          <el-input 
            v-model="dictFormData.description" 
            type="textarea"
            :rows="3"
            placeholder="请输入字典描述"
          />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="dictFormData.sort" :min="0" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="dictFormData.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input 
            v-model="dictFormData.remark" 
            type="textarea"
            :rows="2"
            placeholder="请输入备注"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dictDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleDictSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 字典项管理对话框 -->
    <el-dialog
      v-model="dictItemDialogVisible"
      :title="dictItemDialogTitle"
      width="900px"
      @close="resetDictItemForm"
    >
      <div v-if="currentDict">
        <div style="margin-bottom: 15px; display: flex; justify-content: space-between; align-items: center;">
          <span style="font-weight: 500;">字典类型：{{ currentDict.name }}（{{ currentDict.code }}）</span>
          <el-button 
            v-permission="'system:dict:add'"
            type="primary" 
            size="small"
            :icon="Plus" 
            @click="handleAddDictItem"
          >
            新增字典项
          </el-button>
        </div>
        
        <el-table
          v-loading="dictItemLoading"
          :data="dictItemList"
          border
          style="width: 100%"
        >
          <el-table-column type="index" label="序号" width="60" />
          <el-table-column prop="label" label="标签" width="150" />
          <el-table-column prop="value" label="值" width="150" />
          <el-table-column prop="sort" label="排序" width="80" />
          <el-table-column prop="status" label="状态" width="80">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
                {{ row.status === 1 ? '启用' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="color" label="颜色" width="100">
            <template #default="{ row }">
              <el-tag v-if="row.color" :type="row.color" size="small">
                {{ row.color }}
              </el-tag>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column prop="remark" label="备注" show-overflow-tooltip />
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button 
                v-permission="'system:dict:edit'"
                type="primary" 
                link 
                size="small"
                :icon="Edit" 
                @click="handleEditDictItem(row)"
              >
                编辑
              </el-button>
              <el-button 
                v-permission="'system:dict:delete'"
                type="danger" 
                link 
                size="small"
                :icon="Delete" 
                @click="handleDeleteDictItem(row)"
              >
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>

    <!-- 字典项表单对话框 -->
    <el-dialog
      v-model="dictItemFormDialogVisible"
      :title="dictItemFormDialogTitle"
      width="600px"
      @close="resetDictItemForm"
    >
      <el-form
        ref="dictItemFormRef"
        :model="dictItemFormData"
        :rules="dictItemFormRules"
        label-width="100px"
      >
        <el-form-item label="字典类型" prop="dictCode">
          <el-input 
            v-model="dictItemFormData.dictCode" 
            placeholder="字典编码"
            disabled
          />
        </el-form-item>
        <el-form-item label="标签" prop="label">
          <el-input v-model="dictItemFormData.label" placeholder="请输入标签（显示文本）" />
        </el-form-item>
        <el-form-item label="值" prop="value">
          <el-input v-model="dictItemFormData.value" placeholder="请输入值" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="dictItemFormData.sort" :min="0" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="dictItemFormData.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="颜色" prop="color">
          <el-select v-model="dictItemFormData.color" placeholder="请选择颜色" clearable>
            <el-option label="success" value="success" />
            <el-option label="warning" value="warning" />
            <el-option label="danger" value="danger" />
            <el-option label="info" value="info" />
          </el-select>
        </el-form-item>
        <el-form-item label="CSS类名" prop="cssClass">
          <el-input v-model="dictItemFormData.cssClass" placeholder="请输入CSS类名" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input 
            v-model="dictItemFormData.remark" 
            type="textarea"
            :rows="2"
            placeholder="请输入备注"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dictItemFormDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleDictItemSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete, Search, Refresh, List } from '@element-plus/icons-vue'
import {
  getDictList,
  createDict,
  updateDict,
  deleteDict,
  getDictItemsByDictId,
  createDictItem,
  updateDictItem,
  deleteDictItem
} from '@/api/dict'

// 字典类型相关
const dictLoading = ref(false)
const dictList = ref([])
const dictSearchKeyword = ref('')
const currentDict = ref(null)
const dictDialogVisible = ref(false)
const isEditDict = ref(false)
const dictFormRef = ref(null)
const dictFormData = reactive({
  name: '',
  code: '',
  description: '',
  sort: 0,
  status: 1,
  remark: ''
})

const dictFormRules = {
  name: [{ required: true, message: '请输入字典名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入字典编码', trigger: 'blur' }]
}

const dictDialogTitle = computed(() => isEditDict.value ? '编辑字典类型' : '新增字典类型')

const filteredDictList = computed(() => {
  if (!dictSearchKeyword.value) {
    return dictList.value
  }
  const keyword = dictSearchKeyword.value.toLowerCase()
  return dictList.value.filter(dict => 
    dict.name.toLowerCase().includes(keyword) || 
    dict.code.toLowerCase().includes(keyword)
  )
})

// 字典项相关
const dictItemLoading = ref(false)
const dictItemList = ref([])
const dictItemDialogVisible = ref(false)
const dictItemFormDialogVisible = ref(false)
const isEditDictItem = ref(false)
const dictItemFormRef = ref(null)
const dictItemFormData = reactive({
  id: null,
  dictId: null,
  dictCode: '',
  label: '',
  value: '',
  sort: 0,
  status: 1,
  color: '',
  cssClass: '',
  remark: ''
})

const dictItemFormRules = {
  label: [{ required: true, message: '请输入标签', trigger: 'blur' }],
  value: [{ required: true, message: '请输入值', trigger: 'blur' }]
}

const dictItemDialogTitle = computed(() => {
  if (currentDict.value) {
    return `字典项管理 - ${currentDict.value.name}`
  }
  return '字典项管理'
})

const dictItemFormDialogTitle = computed(() => isEditDictItem.value ? '编辑字典项' : '新增字典项')

// 获取字典类型列表
const fetchDictList = async () => {
  dictLoading.value = true
  try {
    const res = await getDictList()
    if (res.code === 200) {
      dictList.value = res.data || []
    }
  } catch (error) {
    ElMessage.error('获取字典类型列表失败')
  } finally {
    dictLoading.value = false
  }
}

// 获取字典项列表
const fetchDictItemList = async (dictId) => {
  if (!dictId) {
    dictItemList.value = []
    return
  }
  dictItemLoading.value = true
  try {
    const res = await getDictItemsByDictId(dictId)
    if (res.code === 200) {
      dictItemList.value = res.data || []
    }
  } catch (error) {
    ElMessage.error('获取字典项列表失败')
  } finally {
    dictItemLoading.value = false
  }
}

// 搜索
const searchForm = reactive({
  keyword: ''
})

const handleSearch = () => {
  // 搜索逻辑已在 computed 中实现
}

const handleReset = () => {
  dictSearchKeyword.value = ''
}

// 管理字典项（打开弹窗）
const handleManageDictItems = (row) => {
  currentDict.value = row
  dictItemDialogVisible.value = true
  fetchDictItemList(row.id)
}

// 新增字典类型
const handleAddDict = () => {
  isEditDict.value = false
  dictDialogVisible.value = true
  resetDictForm()
}

// 编辑字典类型
const handleEditDict = (row) => {
  isEditDict.value = true
  Object.assign(dictFormData, {
    name: row.name,
    code: row.code,
    description: row.description || '',
    sort: row.sort || 0,
    status: row.status,
    remark: row.remark || ''
  })
  dictDialogVisible.value = true
}

// 删除字典类型
const handleDeleteDict = (row) => {
  ElMessageBox.confirm('确定要删除该字典类型吗？删除后其下的所有字典项也会被删除。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteDict(row.id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        fetchDictList()
        if (currentDict.value && currentDict.value.id === row.id) {
          currentDict.value = null
          dictItemList.value = []
        }
      }
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

// 提交字典类型表单
const handleDictSubmit = async () => {
  if (!dictFormRef.value) return
  
  await dictFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (isEditDict.value) {
          const res = await updateDict(currentDict.value.id, dictFormData)
          if (res.code === 200) {
            ElMessage.success('更新成功')
            dictDialogVisible.value = false
            fetchDictList()
          }
        } else {
          const res = await createDict(dictFormData)
          if (res.code === 200) {
            ElMessage.success('创建成功')
            dictDialogVisible.value = false
            fetchDictList()
          }
        }
      } catch (error) {
        ElMessage.error(isEditDict.value ? '更新失败' : '创建失败')
      }
    }
  })
}

// 重置字典类型表单
const resetDictForm = () => {
  Object.assign(dictFormData, {
    name: '',
    code: '',
    description: '',
    sort: 0,
    status: 1,
    remark: ''
  })
  dictFormRef.value?.resetFields()
}

// 新增字典项
const handleAddDictItem = () => {
  if (!currentDict.value) {
    ElMessage.warning('请先选择字典类型')
    return
  }
  isEditDictItem.value = false
  dictItemFormData.dictId = currentDict.value.id
  dictItemFormData.dictCode = currentDict.value.code
  dictItemFormDialogVisible.value = true
  resetDictItemForm()
}

// 编辑字典项
const handleEditDictItem = (row) => {
  isEditDictItem.value = true
  dictItemFormData.id = row.id
  Object.assign(dictItemFormData, {
    dictId: row.dictId,
    dictCode: row.dictCode,
    label: row.label,
    value: row.value,
    sort: row.sort || 0,
    status: row.status,
    color: row.color || '',
    cssClass: row.cssClass || '',
    remark: row.remark || ''
  })
  dictItemFormDialogVisible.value = true
}

// 删除字典项
const handleDeleteDictItem = (row) => {
  ElMessageBox.confirm('确定要删除该字典项吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteDictItem(row.id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        fetchDictItemList(currentDict.value.id)
      }
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

// 提交字典项表单
const handleDictItemSubmit = async () => {
  if (!dictItemFormRef.value) return
  
  await dictItemFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (isEditDictItem.value) {
          const res = await updateDictItem(dictItemFormData.id, dictItemFormData)
          if (res.code === 200) {
            ElMessage.success('更新成功')
            dictItemFormDialogVisible.value = false
            fetchDictItemList(currentDict.value.id)
          }
        } else {
          const res = await createDictItem(dictItemFormData)
          if (res.code === 200) {
            ElMessage.success('创建成功')
            dictItemFormDialogVisible.value = false
            fetchDictItemList(currentDict.value.id)
          }
        }
      } catch (error) {
        ElMessage.error(isEditDictItem.value ? '更新失败' : '创建失败')
      }
    }
  })
}

// 重置字典项表单
const resetDictItemForm = () => {
  if (dictItemFormDialogVisible.value) {
    // 只重置表单对话框
    if (!isEditDictItem.value) {
      Object.assign(dictItemFormData, {
        id: null,
        dictId: currentDict.value?.id || null,
        dictCode: currentDict.value?.code || '',
        label: '',
        value: '',
        sort: 0,
        status: 1,
        color: '',
        cssClass: '',
        remark: ''
      })
    }
    dictItemFormRef.value?.resetFields()
  } else if (!dictItemDialogVisible.value) {
    // 关闭字典项管理对话框时，清空当前字典
    currentDict.value = null
    dictItemList.value = []
  }
}

onMounted(() => {
  fetchDictList()
})
</script>

<style scoped>
.dict-management {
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
</style>

