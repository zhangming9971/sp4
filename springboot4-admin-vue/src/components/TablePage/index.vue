<template>
  <div class="table-page">
    <el-card>
      <template v-if="showHeader" #header>
        <div class="card-header">
          <span>{{ title }}</span>
          <slot name="header-extra"></slot>
        </div>
      </template>

      <!-- 搜索表单 -->
      <slot name="search">
        <el-form
          v-if="showSearch"
          :inline="true"
          :model="searchForm"
          class="search-form"
        >
          <slot name="search-form"></slot>
          <el-form-item>
            <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
            <el-button :icon="Refresh" @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </slot>

      <!-- 操作栏 -->
      <div v-if="$slots.toolbar" class="toolbar">
        <slot name="toolbar"></slot>
      </div>

      <!-- 表格 -->
      <el-table
        v-loading="loading"
        :data="tableData"
        border
        style="width: 100%"
        v-bind="$attrs"
      >
        <slot></slot>
      </el-table>

      <!-- 分页 -->
      <div v-if="showPagination" class="pagination">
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
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { Search, Refresh } from '@element-plus/icons-vue'

const props = defineProps({
  title: {
    type: String,
    default: ''
  },
  showHeader: {
    type: Boolean,
    default: true
  },
  showSearch: {
    type: Boolean,
    default: true
  },
  showPagination: {
    type: Boolean,
    default: true
  },
  loading: {
    type: Boolean,
    default: false
  },
  tableData: {
    type: Array,
    default: () => []
  },
  searchForm: {
    type: Object,
    default: () => ({})
  }
})

const emit = defineEmits(['search', 'reset', 'size-change', 'page-change'])

const pagination = reactive({
  pageNo: 1,
  pageSize: 10,
  total: 0
})

const handleSearch = () => {
  pagination.pageNo = 1
  emit('search')
}

const handleReset = () => {
  emit('reset')
}

const handleSizeChange = () => {
  emit('size-change', pagination.pageSize)
}

const handlePageChange = () => {
  emit('page-change', pagination.pageNo)
}

defineExpose({
  pagination
})
</script>

<style lang="scss" scoped>
.table-page {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .search-form {
    margin-bottom: 20px;
  }

  .toolbar {
    margin-bottom: 20px;
  }

  .pagination {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>


