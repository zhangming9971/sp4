<template>
  <div class="user-ip-limit-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>用户IP登录限制管理</span>
          <div>
            <el-button 
              v-permission="'system:ip-limit:create'"
              type="primary" 
              :icon="Plus" 
              @click="handleAdd"
            >
              新增限制
            </el-button>
          </div>
        </div>
      </template>

      <!-- 搜索表单 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="用户名">
          <el-input v-model="searchForm.username" placeholder="请输入用户名" clearable />
        </el-form-item>
        <el-form-item label="限制类型">
          <el-select v-model="searchForm.limitType" placeholder="请选择" clearable>
            <el-option label="白名单" :value="0" />
            <el-option label="黑名单" :value="1" />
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

      <!-- 限制表格 -->
      <el-table 
        v-loading="loading" 
        :data="tableData" 
        border 
        style="width: 100%"
      >
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="allowedIps" label="IP地址列表" min-width="300" show-overflow-tooltip>
          <template #default="{ row }">
            <el-tag 
              v-for="(ip, index) in parseIpList(row.allowedIps)" 
              :key="index" 
              style="margin-right: 5px; margin-bottom: 5px;"
            >
              {{ ip }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="limitType" label="限制类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.limitType === 0 ? 'success' : 'danger'">
              {{ row.limitType === 0 ? '白名单' : '黑名单' }}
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
        <el-table-column prop="remark" label="备注" width="200" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button 
              v-permission="'system:ip-limit:query'"
              type="primary" 
              link 
              :icon="View" 
              @click="handleView(row)"
            >
              详情
            </el-button>
            <el-button 
              v-permission="'system:ip-limit:update'"
              type="primary" 
              link 
              :icon="Edit" 
              @click="handleEdit(row)"
            >
              编辑
            </el-button>
            <el-button 
              v-permission="'system:ip-limit:delete'"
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
        <el-form-item label="用户ID" prop="userId">
          <el-input-number 
            v-model="formData.userId" 
            :min="1"
            placeholder="请输入用户ID"
            :disabled="isEdit"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="用户名" prop="username">
          <el-input 
            v-model="formData.username" 
            placeholder="请输入用户名"
            :disabled="isEdit"
          />
        </el-form-item>
        <el-form-item label="IP地址列表" prop="allowedIps">
          <el-input
            v-model="formData.allowedIps"
            type="textarea"
            :rows="4"
            placeholder="请输入IP地址，多个IP用逗号分隔，支持CIDR格式（如：192.168.1.1,192.168.1.0/24）"
          />
          <div style="margin-top: 5px; color: #909399; font-size: 12px;">
            支持格式：单个IP（192.168.1.1）、CIDR（192.168.1.0/24）、多个IP用逗号分隔
          </div>
        </el-form-item>
        <el-form-item label="限制类型" prop="limitType">
          <el-radio-group v-model="formData.limitType">
            <el-radio :label="0">白名单（仅允许列表中的IP）</el-radio>
            <el-radio :label="1">黑名单（禁止列表中的IP）</el-radio>
          </el-radio-group>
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

    <!-- 详情查看对话框 -->
    <el-dialog
      v-model="viewDialogVisible"
      title="IP限制详情"
      width="700px"
    >
      <el-descriptions :column="1" border>
        <el-descriptions-item label="用户ID">{{ viewData.userId }}</el-descriptions-item>
        <el-descriptions-item label="用户名">{{ viewData.username }}</el-descriptions-item>
        <el-descriptions-item label="IP地址列表">
          <el-tag 
            v-for="(ip, index) in parseIpList(viewData.allowedIps)" 
            :key="index" 
            style="margin-right: 5px; margin-bottom: 5px;"
          >
            {{ ip }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="限制类型">
          <el-tag :type="viewData.limitType === 0 ? 'success' : 'danger'">
            {{ viewData.limitType === 0 ? '白名单' : '黑名单' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="viewData.status === 1 ? 'success' : 'danger'">
            {{ viewData.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="备注">{{ viewData.remark || '无' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ viewData.createTime }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ viewData.updateTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Edit, Delete, Plus, View } from '@element-plus/icons-vue'
import {
  getIpLimitList,
  getIpLimitById,
  createIpLimit,
  updateIpLimit,
  deleteIpLimit
} from '@/api/userIpLimit'

// 响应式数据
const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('新增限制')
const isEdit = ref(false)
const formRef = ref(null)
const viewDialogVisible = ref(false)
const viewData = ref({})

// 搜索表单
const searchForm = reactive({
  username: '',
  limitType: null,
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
  userId: null,
  username: '',
  allowedIps: '',
  limitType: 0,
  status: 1,
  remark: ''
})

// 表单验证规则
const formRules = {
  userId: [
    { required: true, message: '请输入用户ID', trigger: 'blur' }
  ],
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  allowedIps: [
    { required: true, message: '请输入IP地址列表', trigger: 'blur' }
  ],
  limitType: [
    { required: true, message: '请选择限制类型', trigger: 'change' }
  ]
}

// 解析IP列表
const parseIpList = (ips) => {
  if (!ips) return []
  return ips.split(',').map(ip => ip.trim()).filter(ip => ip.length > 0)
}

// 获取限制列表
const fetchLimitList = async () => {
  loading.value = true
  try {
    const params = {
      pageNo: pagination.pageNo,
      pageSize: pagination.pageSize,
      ...searchForm
    }
    const response = await getIpLimitList(params)
    if (response.code === 200) {
      tableData.value = response.data.list || []
      pagination.total = response.data.total || 0
    } else {
      ElMessage.error(response.message || '获取限制列表失败')
    }
  } catch (error) {
    console.error('获取限制列表失败:', error)
    ElMessage.error('获取限制列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.pageNo = 1
  fetchLimitList()
}

// 重置
const handleReset = () => {
  Object.assign(searchForm, {
    username: '',
    limitType: null,
    status: null
  })
  handleSearch()
}

// 新增
const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增限制'
  Object.assign(formData, {
    id: null,
    userId: null,
    username: '',
    allowedIps: '',
    limitType: 0,
    status: 1,
    remark: ''
  })
  dialogVisible.value = true
}

// 编辑
const handleEdit = async (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑限制'
  try {
    const response = await getIpLimitById(row.id)
    if (response.code === 200) {
      Object.assign(formData, response.data)
      dialogVisible.value = true
    } else {
      ElMessage.error(response.message || '获取限制详情失败')
    }
  } catch (error) {
    console.error('获取限制详情失败:', error)
    ElMessage.error('获取限制详情失败')
  }
}

// 查看详情
const handleView = async (row) => {
  try {
    const response = await getIpLimitById(row.id)
    if (response.code === 200) {
      viewData.value = response.data
      viewDialogVisible.value = true
    } else {
      ElMessage.error(response.message || '获取限制详情失败')
    }
  } catch (error) {
    console.error('获取限制详情失败:', error)
    ElMessage.error('获取限制详情失败')
  }
}

// 提交
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (isEdit.value) {
          await updateIpLimit(formData.id, formData)
          ElMessage.success('更新成功')
        } else {
          await createIpLimit(formData)
          ElMessage.success('创建成功')
        }
        dialogVisible.value = false
        fetchLimitList()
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
    await ElMessageBox.confirm('确定要删除这条限制吗？', '提示', {
      type: 'warning'
    })
    await deleteIpLimit(row.id)
    ElMessage.success('删除成功')
    fetchLimitList()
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
  fetchLimitList()
}

const handlePageChange = () => {
  fetchLimitList()
}

// 初始化
onMounted(() => {
  fetchLimitList()
})
</script>

<style scoped>
.user-ip-limit-management {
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

