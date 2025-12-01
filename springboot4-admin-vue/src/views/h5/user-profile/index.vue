<template>
  <div class="h5-user-profile-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>H5用户详情管理</span>
          <el-button 
            v-permission="'h5:user:add'"
            type="primary" 
            :icon="Plus" 
            @click="handleAdd"
          >
            新增详情
          </el-button>
        </div>
      </template>

      <!-- 搜索表单 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="用户ID">
          <el-input v-model="searchForm.userId" placeholder="请输入用户ID" clearable />
        </el-form-item>
        <el-form-item label="真实姓名">
          <el-input v-model="searchForm.realName" placeholder="请输入真实姓名" clearable />
        </el-form-item>
        <el-form-item label="身份证号">
          <el-input v-model="searchForm.idCard" placeholder="请输入身份证号" clearable />
        </el-form-item>
        <el-form-item label="身份证验证">
          <el-select v-model="searchForm.idCardVerified" placeholder="请选择状态" clearable>
            <el-option label="未认证" :value="0" />
            <el-option label="已认证" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 用户详情表格 -->
      <el-table 
        v-loading="loading" 
        :data="tableData" 
        border 
        style="width: 100%"
      >
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="userId" label="用户ID" width="100" />
        <el-table-column prop="realName" label="真实姓名" width="120" />
        <el-table-column prop="idCard" label="身份证号" width="180" />
        <el-table-column prop="idCardVerified" label="身份证验证" width="120">
          <template #default="{ row }">
            <el-tag :type="row.idCardVerified === 1 ? 'success' : 'info'">
              {{ row.idCardVerified === 1 ? '已认证' : '未认证' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="emailVerified" label="邮箱验证" width="100">
          <template #default="{ row }">
            <el-tag :type="row.emailVerified === 1 ? 'success' : 'info'" size="small">
              {{ row.emailVerified === 1 ? '已验证' : '未验证' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="phoneVerified" label="手机验证" width="100">
          <template #default="{ row }">
            <el-tag :type="row.phoneVerified === 1 ? 'success' : 'info'" size="small">
              {{ row.phoneVerified === 1 ? '已验证' : '未验证' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="userLevel" label="用户等级" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.userLevel === 0" type="info">普通用户</el-tag>
            <el-tag v-else-if="row.userLevel === 1" type="success">VIP</el-tag>
            <el-tag v-else-if="row.userLevel === 2" type="warning">SVIP</el-tag>
            <el-tag v-else-if="row.userLevel === 3" type="danger">超级VIP</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="points" label="积分" width="100" />
        <el-table-column prop="memberLevel" label="会员等级" width="120" />
        <el-table-column prop="agentName" label="代理名称" width="150" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button 
              v-permission="'h5:user:query'"
              type="primary" 
              link 
              :icon="View" 
              @click="handleView(row)"
            >
              详情
            </el-button>
            <el-button 
              v-permission="'h5:user:edit'"
              type="primary" 
              link 
              :icon="Edit" 
              @click="handleEdit(row)"
            >
              编辑
            </el-button>
            <el-button 
              v-permission="'h5:user:delete'"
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

    <!-- 用户详情表单对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="800px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="用户ID" prop="userId">
              <el-input v-model="formData.userId" :disabled="isEdit" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="真实姓名" prop="realName">
              <el-input v-model="formData.realName" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="身份证号" prop="idCard">
              <el-input v-model="formData.idCard" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="身份证验证" prop="idCardVerified">
              <el-radio-group v-model="formData.idCardVerified">
                <el-radio :label="0">未认证</el-radio>
                <el-radio :label="1">已认证</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="邮箱验证" prop="emailVerified">
              <el-radio-group v-model="formData.emailVerified">
                <el-radio :label="0">未验证</el-radio>
                <el-radio :label="1">已验证</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="手机验证" prop="phoneVerified">
              <el-radio-group v-model="formData.phoneVerified">
                <el-radio :label="0">未验证</el-radio>
                <el-radio :label="1">已验证</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-divider content-position="left">地址信息</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="国家" prop="country">
              <el-input v-model="formData.country" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="省份" prop="province">
              <el-input v-model="formData.province" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="城市" prop="city">
              <el-input v-model="formData.city" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="区县" prop="district">
              <el-input v-model="formData.district" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="详细地址" prop="address">
          <el-input v-model="formData.address" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="邮政编码" prop="zipCode">
              <el-input v-model="formData.zipCode" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-divider content-position="left">其他信息</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="职业" prop="occupation">
              <el-input v-model="formData.occupation" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="公司/单位" prop="company">
              <el-input v-model="formData.company" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="学历" prop="education">
              <el-select v-model="formData.education" placeholder="请选择学历" style="width: 100%">
                <el-option label="未知" :value="0" />
                <el-option label="小学" :value="1" />
                <el-option label="初中" :value="2" />
                <el-option label="高中" :value="3" />
                <el-option label="大专" :value="4" />
                <el-option label="本科" :value="5" />
                <el-option label="硕士" :value="6" />
                <el-option label="博士" :value="7" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="用户等级" prop="userLevel">
              <el-select v-model="formData.userLevel" placeholder="请选择用户等级" style="width: 100%">
                <el-option label="普通用户" :value="0" />
                <el-option label="VIP" :value="1" />
                <el-option label="SVIP" :value="2" />
                <el-option label="超级VIP" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="积分" prop="points">
              <el-input-number v-model="formData.points" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="会员等级" prop="memberLevel">
              <el-input v-model="formData.memberLevel" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="个人简介" prop="bio">
          <el-input v-model="formData.bio" type="textarea" :rows="3" />
        </el-form-item>
        <el-divider content-position="left">紧急联系人</el-divider>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="联系人姓名" prop="emergencyContactName">
              <el-input v-model="formData.emergencyContactName" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="联系人电话" prop="emergencyContactPhone">
              <el-input v-model="formData.emergencyContactPhone" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="联系人关系" prop="emergencyContactRelation">
              <el-input v-model="formData.emergencyContactRelation" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-divider content-position="left">代理信息</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="代理ID" prop="agentId">
              <el-input-number v-model="formData.agentId" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="代理名称" prop="agentName">
              <el-input v-model="formData.agentName" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="formData.remark" type="textarea" :rows="3" />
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
      title="用户详情"
      width="800px"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="用户ID">{{ viewData.userId }}</el-descriptions-item>
        <el-descriptions-item label="真实姓名">{{ viewData.realName }}</el-descriptions-item>
        <el-descriptions-item label="身份证号">{{ viewData.idCard }}</el-descriptions-item>
        <el-descriptions-item label="身份证验证">
          <el-tag :type="viewData.idCardVerified === 1 ? 'success' : 'info'">
            {{ viewData.idCardVerified === 1 ? '已认证' : '未认证' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="邮箱验证">
          <el-tag :type="viewData.emailVerified === 1 ? 'success' : 'info'">
            {{ viewData.emailVerified === 1 ? '已验证' : '未验证' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="手机验证">
          <el-tag :type="viewData.phoneVerified === 1 ? 'success' : 'info'">
            {{ viewData.phoneVerified === 1 ? '已验证' : '未验证' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="用户等级">
          <el-tag v-if="viewData.userLevel === 0" type="info">普通用户</el-tag>
          <el-tag v-else-if="viewData.userLevel === 1" type="success">VIP</el-tag>
          <el-tag v-else-if="viewData.userLevel === 2" type="warning">SVIP</el-tag>
          <el-tag v-else-if="viewData.userLevel === 3" type="danger">超级VIP</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="积分">{{ viewData.points }}</el-descriptions-item>
        <el-descriptions-item label="会员等级">{{ viewData.memberLevel }}</el-descriptions-item>
        <el-descriptions-item label="会员到期时间">{{ viewData.memberExpireTime }}</el-descriptions-item>
        <el-descriptions-item label="代理名称">{{ viewData.agentName }}</el-descriptions-item>
        <el-descriptions-item label="代理编码">{{ viewData.agentCode }}</el-descriptions-item>
        <el-descriptions-item label="国家">{{ viewData.country }}</el-descriptions-item>
        <el-descriptions-item label="省份">{{ viewData.province }}</el-descriptions-item>
        <el-descriptions-item label="城市">{{ viewData.city }}</el-descriptions-item>
        <el-descriptions-item label="区县">{{ viewData.district }}</el-descriptions-item>
        <el-descriptions-item label="详细地址" :span="2">{{ viewData.address }}</el-descriptions-item>
        <el-descriptions-item label="邮政编码">{{ viewData.zipCode }}</el-descriptions-item>
        <el-descriptions-item label="职业">{{ viewData.occupation }}</el-descriptions-item>
        <el-descriptions-item label="公司/单位">{{ viewData.company }}</el-descriptions-item>
        <el-descriptions-item label="学历">
          <span v-if="viewData.education === 0">未知</span>
          <span v-else-if="viewData.education === 1">小学</span>
          <span v-else-if="viewData.education === 2">初中</span>
          <span v-else-if="viewData.education === 3">高中</span>
          <span v-else-if="viewData.education === 4">大专</span>
          <span v-else-if="viewData.education === 5">本科</span>
          <span v-else-if="viewData.education === 6">硕士</span>
          <span v-else-if="viewData.education === 7">博士</span>
        </el-descriptions-item>
        <el-descriptions-item label="个人简介" :span="2">{{ viewData.bio }}</el-descriptions-item>
        <el-descriptions-item label="紧急联系人姓名">{{ viewData.emergencyContactName }}</el-descriptions-item>
        <el-descriptions-item label="紧急联系人电话">{{ viewData.emergencyContactPhone }}</el-descriptions-item>
        <el-descriptions-item label="紧急联系人关系" :span="2">{{ viewData.emergencyContactRelation }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ viewData.createTime }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ viewData.updateTime }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ viewData.remark }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh, View, Edit, Delete } from '@element-plus/icons-vue'
import {
  getH5UserProfileList,
  getH5UserProfileById,
  createH5UserProfile,
  updateH5UserProfile,
  deleteH5UserProfile
} from '@/api/h5UserProfile'

// 搜索表单
const searchForm = reactive({
  userId: null,
  realName: '',
  idCard: '',
  idCardVerified: null
})

// 表格数据
const tableData = ref([])
const loading = ref(false)

// 分页
const pagination = reactive({
  pageNo: 1,
  pageSize: 10,
  total: 0
})

// 对话框
const dialogVisible = ref(false)
const viewDialogVisible = ref(false)
const dialogTitle = ref('新增用户详情')
const isEdit = ref(false)

// 表单引用
const formRef = ref(null)

// 表单数据
const formData = reactive({
  userId: null,
  realName: '',
  idCard: '',
  idCardVerified: 0,
  emailVerified: 0,
  phoneVerified: 0,
  country: '',
  province: '',
  city: '',
  district: '',
  address: '',
  zipCode: '',
  occupation: '',
  company: '',
  education: 0,
  bio: '',
  userLevel: 0,
  points: 0,
  memberLevel: '',
  memberExpireTime: null,
  agentId: null,
  agentName: '',
  agentCode: '',
  emergencyContactName: '',
  emergencyContactPhone: '',
  emergencyContactRelation: '',
  remark: ''
})

// 查看数据
const viewData = ref({})

// 表单验证规则
const formRules = {
  userId: [
    { required: true, message: '请输入用户ID', trigger: 'blur' }
  ]
}

// 获取列表数据
const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      pageNo: pagination.pageNo,
      pageSize: pagination.pageSize,
      userId: searchForm.userId || undefined,
      realName: searchForm.realName || undefined,
      idCard: searchForm.idCard || undefined,
      idCardVerified: searchForm.idCardVerified !== null ? searchForm.idCardVerified : undefined
    }
    const res = await getH5UserProfileList(params)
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
  searchForm.userId = null
  searchForm.realName = ''
  searchForm.idCard = ''
  searchForm.idCardVerified = null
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

// 新增
const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增用户详情'
  resetForm()
  dialogVisible.value = true
}

// 编辑
const handleEdit = async (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑用户详情'
  try {
    const res = await getH5UserProfileById(row.id)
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

// 查看详情
const handleView = async (row) => {
  try {
    const res = await getH5UserProfileById(row.id)
    if (res.code === 200) {
      viewData.value = res.data
      viewDialogVisible.value = true
    } else {
      ElMessage.error(res.message || '获取数据失败')
    }
  } catch (error) {
    ElMessage.error('获取数据失败：' + error.message)
  }
}

// 删除
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该用户详情吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteH5UserProfile(row.id)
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
    const res = await createH5UserProfile(formData)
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
    const res = await updateH5UserProfile(formData.id || formData.userId, formData)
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
    userId: null,
    realName: '',
    idCard: '',
    idCardVerified: 0,
    emailVerified: 0,
    phoneVerified: 0,
    country: '',
    province: '',
    city: '',
    district: '',
    address: '',
    zipCode: '',
    occupation: '',
    company: '',
    education: 0,
    bio: '',
    userLevel: 0,
    points: 0,
    memberLevel: '',
    memberExpireTime: null,
    agentId: null,
    agentName: '',
    agentCode: '',
    emergencyContactName: '',
    emergencyContactPhone: '',
    emergencyContactRelation: '',
    remark: ''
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
.h5-user-profile-management {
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

