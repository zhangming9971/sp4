<template>
  <div class="translate-message-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>翻译消息管理</span>
          <el-button 
            v-permission="'system:translate:add'"
            type="primary" 
            :icon="Plus" 
            @click="handleAdd"
          >
            新增翻译
          </el-button>
        </div>
      </template>

      <!-- 搜索表单 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="错误码">
          <el-input-number v-model="searchForm.errorCode" :min="0" placeholder="请输入错误码" clearable />
        </el-form-item>
        <el-form-item label="消息Key">
          <el-input v-model="searchForm.messageKey" placeholder="请输入消息Key" clearable />
        </el-form-item>
        <el-form-item label="源语言">
          <el-input v-model="searchForm.sourceLanguage" placeholder="如：zh_CN" clearable />
        </el-form-item>
        <el-form-item label="目标语言">
          <el-input v-model="searchForm.targetLanguage" placeholder="如：en_US" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 翻译消息表格 -->
      <el-table 
        v-loading="loading" 
        :data="tableData" 
        border 
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="errorCode" label="错误码" width="100" />
        <el-table-column prop="messageKey" label="消息Key" width="200" show-overflow-tooltip />
        <el-table-column prop="sourceLanguage" label="源语言" width="100" />
        <el-table-column prop="targetLanguage" label="目标语言" width="100" />
        <el-table-column prop="sourceText" label="源文本" width="200" show-overflow-tooltip />
        <el-table-column prop="translatedText" label="翻译文本" width="200" show-overflow-tooltip />
        <el-table-column prop="translationProvider" label="翻译服务" width="120" />
        <el-table-column prop="isAutoTranslated" label="自动翻译" width="100">
          <template #default="{ row }">
            <el-tag :type="row.isAutoTranslated === 1 ? 'success' : 'info'">
              {{ row.isAutoTranslated === 1 ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button 
              v-permission="'system:translate:edit'"
              type="primary" 
              link 
              :icon="Edit" 
              @click="handleEdit(row)"
            >
              编辑
            </el-button>
            <el-button 
              v-permission="'system:translate:delete'"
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

    <!-- 翻译消息表单对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="700px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
      >
        <el-form-item label="错误码" prop="errorCode">
          <el-input-number v-model="formData.errorCode" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="消息Key" prop="messageKey">
          <el-input v-model="formData.messageKey" />
        </el-form-item>
        <el-form-item label="源文本" prop="sourceText">
          <el-input v-model="formData.sourceText" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="源语言" prop="sourceLanguage">
          <el-input v-model="formData.sourceLanguage" placeholder="如：zh_CN" />
        </el-form-item>
        <el-form-item label="目标语言" prop="targetLanguage">
          <el-input v-model="formData.targetLanguage" placeholder="如：en_US" />
        </el-form-item>
        <el-form-item label="翻译文本" prop="translatedText">
          <el-input v-model="formData.translatedText" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="翻译服务" prop="translationProvider">
          <el-input v-model="formData.translationProvider" placeholder="如：google, baidu" />
        </el-form-item>
        <el-form-item label="自动翻译" prop="isAutoTranslated">
          <el-radio-group v-model="formData.isAutoTranslated">
            <el-radio :label="0">手动</el-radio>
            <el-radio :label="1">自动</el-radio>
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh, Edit, Delete } from '@element-plus/icons-vue'
import {
  getTranslateMessageList,
  getTranslateMessageById,
  createTranslateMessage,
  updateTranslateMessage,
  deleteTranslateMessage,
  batchDeleteTranslateMessages
} from '@/api/translateMessage'

// 搜索表单
const searchForm = reactive({
  errorCode: null,
  messageKey: '',
  sourceLanguage: '',
  targetLanguage: ''
})

// 表格数据
const tableData = ref([])
const loading = ref(false)
const selectedRows = ref([])

// 分页
const pagination = reactive({
  pageNo: 1,
  pageSize: 10,
  total: 0
})

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('新增翻译消息')
const isEdit = ref(false)

// 表单引用
const formRef = ref(null)

// 表单数据
const formData = reactive({
  errorCode: null,
  messageKey: '',
  sourceText: '',
  sourceLanguage: 'zh_CN',
  targetLanguage: '',
  translatedText: '',
  translationProvider: '',
  isAutoTranslated: 0
})

// 表单验证规则
const formRules = {
  errorCode: [
    { required: true, message: '请输入错误码', trigger: 'blur' }
  ],
  messageKey: [
    { required: true, message: '请输入消息Key', trigger: 'blur' }
  ],
  sourceText: [
    { required: true, message: '请输入源文本', trigger: 'blur' }
  ],
  sourceLanguage: [
    { required: true, message: '请输入源语言', trigger: 'blur' }
  ],
  targetLanguage: [
    { required: true, message: '请输入目标语言', trigger: 'blur' }
  ],
  translatedText: [
    { required: true, message: '请输入翻译文本', trigger: 'blur' }
  ]
}

// 获取列表数据
const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      pageNo: pagination.pageNo,
      pageSize: pagination.pageSize,
      errorCode: searchForm.errorCode || undefined,
      messageKey: searchForm.messageKey || undefined,
      sourceLanguage: searchForm.sourceLanguage || undefined,
      targetLanguage: searchForm.targetLanguage || undefined
    }
    const res = await getTranslateMessageList(params)
    if (res.code === 200) {
      tableData.value = res.data.records || res.data.list || []
      pagination.total = res.data.total || 0
    } else {
      ElMessage.error(res.message || '获取数据失败')
    }
  } catch (error) {
    ElMessage.error('获取数据失败：' + error.message)
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.pageNo = 1
  fetchData()
}

// 重置
const handleReset = () => {
  searchForm.errorCode = null
  searchForm.messageKey = ''
  searchForm.sourceLanguage = ''
  searchForm.targetLanguage = ''
  handleSearch()
}

// 分页大小改变
const handleSizeChange = (size) => {
  pagination.pageSize = size
  pagination.pageNo = 1
  fetchData()
}

// 页码改变
const handlePageChange = (page) => {
  pagination.pageNo = page
  fetchData()
}

// 选择改变
const handleSelectionChange = (selection) => {
  selectedRows.value = selection
}

// 新增
const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增翻译消息'
  resetForm()
  dialogVisible.value = true
}

// 编辑
const handleEdit = async (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑翻译消息'
  try {
    const res = await getTranslateMessageById(row.id)
    if (res.code === 200) {
      Object.assign(formData, res.data)
      dialogVisible.value = true
    } else {
      ElMessage.error(res.message || '获取数据失败')
    }
  } catch (error) {
    ElMessage.error('获取数据失败：' + error.message)
  }
}

// 删除
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该翻译消息吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteTranslateMessage(row.id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        fetchData()
      } else {
        ElMessage.error(res.message || '删除失败')
      }
    } catch (error) {
      ElMessage.error('删除失败：' + error.message)
    }
  }).catch(() => {})
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate((valid) => {
    if (valid) {
      if (isEdit.value) {
        updateData()
      } else {
        createData()
      }
    }
  })
}

// 创建
const createData = async () => {
  try {
    const res = await createTranslateMessage(formData)
    if (res.code === 200) {
      ElMessage.success('创建成功')
      dialogVisible.value = false
      fetchData()
    } else {
      ElMessage.error(res.message || '创建失败')
    }
  } catch (error) {
    ElMessage.error('创建失败：' + error.message)
  }
}

// 更新
const updateData = async () => {
  try {
    const res = await updateTranslateMessage(formData.id, formData)
    if (res.code === 200) {
      ElMessage.success('更新成功')
      dialogVisible.value = false
      fetchData()
    } else {
      ElMessage.error(res.message || '更新失败')
    }
  } catch (error) {
    ElMessage.error('更新失败：' + error.message)
  }
}

// 重置表单
const resetForm = () => {
  Object.assign(formData, {
    errorCode: null,
    messageKey: '',
    sourceText: '',
    sourceLanguage: 'zh_CN',
    targetLanguage: '',
    translatedText: '',
    translationProvider: '',
    isAutoTranslated: 0
  })
  if (formRef.value) {
    formRef.value.clearValidate()
  }
}

// 对话框关闭
const handleDialogClose = () => {
  resetForm()
}

// 初始化
onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.translate-message-management {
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

