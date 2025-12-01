<template>
  <div class="fund-type-config">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>资金类型配置</span>
          <div>
            <el-button 
              v-permission="'fund:type-config:add'"
              type="success" 
              :icon="Refresh" 
              @click="handleInitDefault"
              style="margin-right: 10px"
            >
              初始化预设币种
            </el-button>
            <el-button 
              v-permission="'fund:type-config:add'"
              type="primary" 
              :icon="Plus" 
              @click="handleAdd"
            >
              新增类型
            </el-button>
          </div>
        </div>
      </template>

      <!-- 搜索表单 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="分类">
          <el-select v-model="searchForm.category" placeholder="请选择分类" clearable>
            <el-option label="加密货币" value="crypto" />
            <el-option label="法币" value="fiat" />
            <el-option label="代币" value="token" />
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

      <!-- 表格 -->
      <el-table v-loading="loading" :data="tableData" border style="width: 100%">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="code" label="类型编码" width="120" />
        <el-table-column prop="name" label="类型名称" width="150" />
        <el-table-column prop="unit" label="单位" width="80" />
        <el-table-column prop="precision" label="精度" width="80" />
        <el-table-column prop="category" label="分类" width="100">
          <template #default="{ row }">
            <el-tag :type="row.category === 'crypto' ? 'success' : row.category === 'fiat' ? 'warning' : 'info'">
              {{ row.category === 'crypto' ? '加密货币' : row.category === 'fiat' ? '法币' : '代币' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="displayDecimals" label="显示小数位" width="100" />
        <el-table-column prop="visible" label="前端显示" width="100">
          <template #default="{ row }">
            <el-tag :type="row.visible === 1 ? 'success' : 'info'" size="small">
              {{ row.visible === 1 ? '显示' : '隐藏' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button 
              v-permission="'fund:type-config:edit'"
              type="primary" 
              link 
              :icon="Edit" 
              @click="handleEdit(row)"
            >
              编辑
            </el-button>
            <el-button 
              v-permission="'fund:type-config:delete'"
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

    <!-- 表单对话框 -->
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
        label-width="140px"
      >
        <el-form-item label="类型编码" prop="code">
          <el-input v-model="formData.code" placeholder="请输入类型编码（如BTC/USD/TOKEN）" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="类型名称" prop="name">
          <el-input v-model="formData.name" placeholder="请输入类型名称" />
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="formData.category" placeholder="请选择分类" style="width: 100%">
            <el-option label="加密货币" value="crypto" />
            <el-option label="法币" value="fiat" />
            <el-option label="代币" value="token" />
          </el-select>
        </el-form-item>
        <el-form-item label="图标URL" prop="icon">
          <el-input v-model="formData.icon" placeholder="请输入图标URL" />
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
        
        <el-divider>币种基础配置</el-divider>
        <el-form-item label="精度（小数位数）" prop="precision">
          <el-input-number v-model="formData.precision" :min="0" :max="18" style="width: 100%" />
          <span class="ml-2 text-gray-500">用于数据库存储和计算的小数位数</span>
        </el-form-item>
        <el-form-item label="单位/符号" prop="unit">
          <el-input v-model="formData.unit" placeholder="如$、¥、BTC" />
        </el-form-item>
        <el-form-item label="单位符号位置" v-if="formData.unit">
          <el-radio-group v-model="formData.unitPosition">
            <el-radio :label="0">数字前</el-radio>
            <el-radio :label="1">数字后</el-radio>
          </el-radio-group>
          <span class="ml-2 text-gray-500">
            {{ formData.unitPosition === 0 ? `示例：${formData.unit || '$'}1,000.00` : `示例：1,000.00${formData.unit || '$'}` }}
          </span>
        </el-form-item>
        <el-form-item label="显示名称" prop="displayName">
          <el-input v-model="formData.displayName" placeholder="用于前端显示的名称（支持多语言）" />
        </el-form-item>
        <el-form-item label="显示小数位数" prop="displayDecimals">
          <el-input-number v-model="formData.displayDecimals" :min="0" :max="18" style="width: 100%" />
          <span class="ml-2 text-gray-500">前端显示时保留的小数位数</span>
        </el-form-item>
        <el-form-item label="显示格式">
          <el-select v-model="formData.displayFormat" style="width: 100%">
            <el-option label="标准格式" :value="0" />
            <el-option label="千分位格式" :value="1" />
            <el-option label="科学计数法" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="使用千分位分隔符">
          <el-switch v-model="formData.useThousandSeparator" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="千分位分隔符样式" v-if="formData.useThousandSeparator === 1">
          <el-select v-model="formData.thousandSeparatorStyle" style="width: 100%">
            <el-option label="逗号 (,)" :value="0" />
            <el-option label="空格 ( )" :value="1" />
            <el-option label="点 (.)" :value="2" />
            <el-option label="下划线 (_)" :value="3" />
          </el-select>
          <span class="ml-2 text-gray-500">示例：1,000.00 或 1 000.00</span>
        </el-form-item>
        <el-form-item label="小数位分隔符样式">
          <el-select v-model="formData.decimalSeparatorStyle" style="width: 100%">
            <el-option label="点 (.) - 示例：1,000.00" :value="0" />
            <el-option label="逗号 (,) - 示例：1.000,00（欧洲风格）" :value="1" />
          </el-select>
          <span class="ml-2 text-gray-500">用于分隔整数部分和小数部分</span>
        </el-form-item>
        <el-form-item label="精度显示方式">
          <el-select v-model="formData.displayRoundingMode" style="width: 100%">
            <el-option label="四舍五入" :value="0" />
            <el-option label="向上取整" :value="1" />
            <el-option label="向下取整" :value="2" />
            <el-option label="截断" :value="3" />
            <el-option label="向零取整" :value="4" />
          </el-select>
          <span class="ml-2 text-gray-500">用于前端显示时的精度处理方式</span>
        </el-form-item>
        <el-form-item label="精度计算保留方式">
          <el-select v-model="formData.calculationRoundingMode" style="width: 100%">
            <el-option label="四舍五入" :value="0" />
            <el-option label="向上取整" :value="1" />
            <el-option label="向下取整" :value="2" />
            <el-option label="截断" :value="3" />
            <el-option label="向零取整" :value="4" />
          </el-select>
          <span class="ml-2 text-gray-500">用于计算时的精度处理方式</span>
        </el-form-item>
        <el-form-item label="最小单位名称">
          <el-input v-model="formData.minUnitName" placeholder="如satoshi、wei等" />
        </el-form-item>
        <el-form-item label="最小单位换算比例">
          <el-input-number 
            v-model="formData.minUnitRatio" 
            :precision="0" 
            :min="1" 
            style="width: 100%"
            placeholder="如1 BTC = 100000000 satoshi"
          />
        </el-form-item>
        <el-form-item label="显示最小单位">
          <el-switch v-model="formData.showMinUnit" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="前端显示">
          <el-switch v-model="formData.visible" :active-value="1" :inactive-value="0" />
          <span class="ml-2 text-gray-500">是否在前端页面显示该币种</span>
        </el-form-item>
        <el-form-item label="币种描述">
          <el-input v-model="formData.description" type="textarea" :rows="2" placeholder="币种描述信息" />
        </el-form-item>
        <el-form-item label="官网URL">
          <el-input v-model="formData.website" placeholder="币种官网地址" />
        </el-form-item>
        <el-form-item label="白皮书URL">
          <el-input v-model="formData.whitepaper" placeholder="币种白皮书地址" />
        </el-form-item>
        <el-form-item label="区块浏览器URL">
          <el-input v-model="formData.explorer" placeholder="区块浏览器地址" />
        </el-form-item>
        
        <el-form-item label="备注" prop="remark">
          <el-input v-model="formData.remark" type="textarea" :rows="3" placeholder="请输入备注" />
        </el-form-item>
        
        <el-divider>提示</el-divider>
        <el-alert
          type="info"
          :closable="false"
          show-icon
        >
          <template #title>
            <div>
              <p><strong>重要提示：</strong>划转、充值、提现相关配置已迁移到"资金配置管理"页面进行统一管理。</p>
              <p>请前往 <strong>"资金管理" -> "资金配置管理"</strong> 进行相关配置。</p>
            </div>
          </template>
        </el-alert>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh, Edit, Delete } from '@element-plus/icons-vue'
import { getFundTypeConfigList, createFundTypeConfig, updateFundTypeConfig, deleteFundTypeConfig, initDefaultCurrencies } from '@/api/fundTypeConfig'

const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const searchForm = reactive({
  category: '',
  status: null
})

const pagination = reactive({
  pageNo: 1,
  pageSize: 10,
  total: 0
})

const tableData = ref([])

const formData = reactive({
  id: null,
  code: '',
  name: '',
  displayName: '',
  category: '',
  icon: '',
  sort: 0,
  status: 1,
  precision: 8,
  unit: '',
  unitPosition: 0,
  displayDecimals: 2,
  displayFormat: 0,
  useThousandSeparator: 1,
  thousandSeparatorStyle: 0,
  decimalSeparatorStyle: 0,
  displayRoundingMode: 0,
  calculationRoundingMode: 0,
  minUnitName: '',
  minUnitRatio: null,
  showMinUnit: 0,
  visible: 1,
  description: '',
  website: '',
  whitepaper: '',
  explorer: '',
  remark: ''
})

const formRules = {
  code: [{ required: true, message: '请输入类型编码', trigger: 'blur' }],
  name: [{ required: true, message: '请输入类型名称', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }]
}

const dialogTitle = computed(() => isEdit.value ? '编辑资金类型' : '新增资金类型')

const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      pageNo: pagination.pageNo,
      pageSize: pagination.pageSize,
      ...searchForm
    }
    const res = await getFundTypeConfigList(params)
    if (res.code === 0 || res.code === 200) {
      tableData.value = res.data.list || res.data.records || []
      pagination.total = res.data.total || 0
    }
  } catch (error) {
    console.error('获取数据失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.pageNo = 1
  fetchData()
}

const handleReset = () => {
  searchForm.category = ''
  searchForm.status = null
  handleSearch()
}

const handleInitDefault = async () => {
  try {
    await ElMessageBox.confirm('确定要初始化预设币种数据吗？已存在的币种将被跳过。', '提示', {
      type: 'warning'
    })
    const res = await initDefaultCurrencies()
    if (res.code === 0 || res.code === 200) {
      ElMessage.success(res.data.message || `成功初始化 ${res.data.count || 0} 个币种`)
      fetchData()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('初始化失败：' + (error.message || '未知错误'))
    }
  }
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(formData, {
    id: null,
    code: '',
    name: '',
    displayName: '',
    category: '',
    icon: '',
    sort: 0,
    status: 1,
    precision: 8,
    unit: '',
    displayDecimals: 2,
    displayFormat: 0,
    useThousandSeparator: 1,
    thousandSeparatorStyle: 0,
    decimalSeparatorStyle: 0,
    displayRoundingMode: 0,
    calculationRoundingMode: 0,
    minUnitName: '',
    minUnitRatio: null,
    showMinUnit: 0,
    visible: 1,
    description: '',
    website: '',
    whitepaper: '',
    explorer: '',
    remark: ''
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  // 只复制基础配置字段，移除已废弃的配置字段
  formData.id = row.id
  formData.code = row.code || ''
  formData.name = row.name || ''
  formData.displayName = row.displayName || row.name || ''
  formData.category = row.category || ''
  formData.icon = row.icon || ''
  formData.sort = row.sort || 0
  formData.status = row.status !== undefined ? row.status : 1
  formData.precision = row.precision !== undefined ? row.precision : 8
  formData.unit = row.unit || ''
  formData.unitPosition = row.unitPosition !== undefined ? row.unitPosition : 0
  formData.displayDecimals = row.displayDecimals !== undefined ? row.displayDecimals : 2
  formData.displayFormat = row.displayFormat !== undefined ? row.displayFormat : 0
  formData.useThousandSeparator = row.useThousandSeparator !== undefined ? row.useThousandSeparator : 1
  formData.thousandSeparatorStyle = row.thousandSeparatorStyle !== undefined ? row.thousandSeparatorStyle : 0
  formData.decimalSeparatorStyle = row.decimalSeparatorStyle !== undefined ? row.decimalSeparatorStyle : 0
  formData.displayRoundingMode = row.displayRoundingMode !== undefined ? row.displayRoundingMode : 0
  formData.calculationRoundingMode = row.calculationRoundingMode !== undefined ? row.calculationRoundingMode : 0
  formData.minUnitName = row.minUnitName || ''
  formData.minUnitRatio = row.minUnitRatio || null
  formData.showMinUnit = row.showMinUnit !== undefined ? row.showMinUnit : 0
  formData.visible = row.visible !== undefined ? row.visible : 1
  formData.description = row.description || ''
  formData.website = row.website || ''
  formData.whitepaper = row.whitepaper || ''
  formData.explorer = row.explorer || ''
  formData.remark = row.remark || ''
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该资金类型吗？', '提示', {
      type: 'warning'
    })
    await deleteFundTypeConfig(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    if (isEdit.value) {
      await updateFundTypeConfig(formData.id, formData)
      ElMessage.success('更新成功')
    } else {
      await createFundTypeConfig(formData)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error('提交失败:', error)
  }
}

const handleDialogClose = () => {
  formRef.value?.resetFields()
}

const handleSizeChange = () => {
  fetchData()
}

const handlePageChange = () => {
  fetchData()
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.fund-type-config {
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

.ml-1 {
  margin-left: 4px;
}
</style>

