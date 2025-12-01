<template>
  <div class="log-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>日志管理</span>
        </div>
      </template>

      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <!-- 操作日志 -->
        <el-tab-pane label="操作日志" name="operate">
          <!-- 统计卡片（可折叠） -->
          <el-collapse v-model="operateStatisticsCollapse" class="statistics-collapse">
            <el-collapse-item name="operate">
              <template #title>
                <span style="font-weight: bold;">统计信息</span>
              </template>
              <div v-if="operateStatistics" class="statistics-cards">
            <el-row :gutter="20">
              <el-col :span="6">
                <el-card shadow="hover">
                  <el-statistic title="总日志数" :value="operateStatistics.totalCount || 0" />
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card shadow="hover">
                  <el-statistic title="成功数量" :value="operateStatistics.successCount || 0">
                    <template #suffix>
                      <el-tag type="success" size="small">成功</el-tag>
                    </template>
                  </el-statistic>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card shadow="hover">
                  <el-statistic title="失败数量" :value="operateStatistics.failureCount || 0">
                    <template #suffix>
                      <el-tag type="danger" size="small">失败</el-tag>
                    </template>
                  </el-statistic>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card shadow="hover">
                  <el-statistic title="今日日志" :value="operateStatistics.timeStatistics?.today || 0" />
                </el-card>
              </el-col>
            </el-row>
            <el-row :gutter="20" style="margin-top: 20px">
              <el-col :span="12">
                <el-card shadow="hover">
                  <template #header>
                    <span>按模块统计</span>
                  </template>
                  <div v-if="operateStatistics.moduleStatistics && operateStatistics.moduleStatistics.length > 0">
                    <el-tag
                      v-for="item in operateStatistics.moduleStatistics"
                      :key="item.module"
                      style="margin-right: 10px; margin-bottom: 10px"
                    >
                      {{ item.module }}: {{ item.count }}
                    </el-tag>
                  </div>
                  <el-empty v-else description="暂无数据" :image-size="80" />
                </el-card>
              </el-col>
              <el-col :span="12">
                <el-card shadow="hover">
                  <template #header>
                    <span>按操作类型统计</span>
                  </template>
                  <div v-if="operateStatistics.typeStatistics && operateStatistics.typeStatistics.length > 0">
                    <el-tag
                      v-for="item in operateStatistics.typeStatistics"
                      :key="item.operateType"
                      type="info"
                      style="margin-right: 10px; margin-bottom: 10px"
                    >
                      {{ item.operateType }}: {{ item.count }}
                    </el-tag>
                  </div>
                  <el-empty v-else description="暂无数据" :image-size="80" />
                </el-card>
              </el-col>
            </el-row>
            <el-row :gutter="20" style="margin-top: 20px">
              <el-col :span="24">
                <el-card shadow="hover">
                  <template #header>
                    <span>时间段统计</span>
                  </template>
                  <el-descriptions :column="3" border>
                    <el-descriptions-item label="今日">
                      <el-statistic :value="operateStatistics.timeStatistics?.today || 0" />
                    </el-descriptions-item>
                    <el-descriptions-item label="本周">
                      <el-statistic :value="operateStatistics.timeStatistics?.week || 0" />
                    </el-descriptions-item>
                    <el-descriptions-item label="本月">
                      <el-statistic :value="operateStatistics.timeStatistics?.month || 0" />
                    </el-descriptions-item>
                  </el-descriptions>
                </el-card>
              </el-col>
            </el-row>
              </div>
              <div v-else class="statistics-loading">
                <el-empty description="点击展开查看统计信息" :image-size="80" />
              </div>
            </el-collapse-item>
          </el-collapse>

          <el-form :inline="true" :model="operateSearchForm" class="search-form">
            <el-form-item>
              <el-button-group>
                <el-button 
                  v-permission="'system:log:delete'"
                  type="warning" 
                  size="small"
                  @click="handleQuickClean('operate', 7)"
                >
                  清理7天前
                </el-button>
                <el-button 
                  v-permission="'system:log:delete'"
                  type="warning" 
                  size="small"
                  @click="handleQuickClean('operate', 30)"
                >
                  清理30天前
                </el-button>
                <el-button 
                  v-permission="'system:log:delete'"
                  type="warning" 
                  size="small"
                  @click="handleQuickClean('operate', 90)"
                >
                  清理90天前
                </el-button>
              </el-button-group>
            </el-form-item>
            <el-form-item label="用户名">
              <el-input v-model="operateSearchForm.username" placeholder="请输入用户名" clearable />
            </el-form-item>
            <el-form-item label="操作模块">
              <el-input v-model="operateSearchForm.module" placeholder="请输入操作模块" clearable />
            </el-form-item>
            <el-form-item label="操作类型">
              <el-select v-model="operateSearchForm.operateType" placeholder="请选择操作类型" clearable>
                <el-option label="CREATE" value="CREATE" />
                <el-option label="UPDATE" value="UPDATE" />
                <el-option label="DELETE" value="DELETE" />
                <el-option label="QUERY" value="QUERY" />
                <el-option label="EXPORT" value="EXPORT" />
                <el-option label="IMPORT" value="IMPORT" />
              </el-select>
            </el-form-item>
            <el-form-item label="状态">
              <el-select v-model="operateSearchForm.status" placeholder="请选择状态" clearable>
                <el-option label="成功" :value="1" />
                <el-option label="失败" :value="0" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :icon="Search" @click="handleOperateSearch">查询</el-button>
              <el-button :icon="Refresh" @click="handleOperateReset">重置</el-button>
            </el-form-item>
          </el-form>

          <el-table 
            v-loading="operateLoading" 
            :data="operateLogList" 
            border 
            style="width: 100%"
            @selection-change="handleOperateSelectionChange"
          >
            <el-table-column type="selection" width="55" />
            <el-table-column type="index" label="序号" width="60" />
            <el-table-column prop="username" label="用户名" width="120" />
            <el-table-column prop="module" label="操作模块" width="120" />
            <el-table-column prop="operateType" label="操作类型" width="100" />
            <el-table-column prop="content" label="操作内容" min-width="150" show-overflow-tooltip />
            <el-table-column prop="method" label="请求方法" width="100" />
            <el-table-column prop="url" label="请求URL" min-width="200" show-overflow-tooltip />
            <el-table-column prop="executionTime" label="执行时间(ms)" width="120" />
            <el-table-column prop="ip" label="IP地址" width="130" />
            <el-table-column prop="status" label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
                  {{ row.status === 1 ? '成功' : '失败' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="180" />
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row }">
                <el-button 
                  v-permission="'system:log:query'"
                  type="primary" 
                  link 
                  size="small"
                  @click="handleViewOperateLog(row)"
                >
                  查看
                </el-button>
                <el-button 
                  v-permission="'system:log:delete'"
                  type="danger" 
                  link 
                  size="small"
                  @click="handleDeleteOperateLog(row)"
                >
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          
          <div class="pagination">
            <el-button 
              v-permission="'system:log:delete'"
              :disabled="operateSelectedRows.length === 0"
              type="danger"
              @click="handleBatchDeleteOperateLog"
            >
              批量删除
            </el-button>
            <el-pagination
              v-model:current-page="operatePagination.pageNo"
              v-model:page-size="operatePagination.pageSize"
              :page-sizes="[10, 20, 50, 100]"
              :total="operatePagination.total"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="handleOperateSizeChange"
              @current-change="handleOperatePageChange"
            />
          </div>
        </el-tab-pane>

        <!-- 访问日志 -->
        <el-tab-pane label="访问日志" name="access">
          <!-- 统计卡片（可折叠） -->
          <el-collapse v-model="accessStatisticsCollapse" class="statistics-collapse">
            <el-collapse-item name="access">
              <template #title>
                <span style="font-weight: bold;">统计信息</span>
              </template>
              <div v-if="accessStatistics" class="statistics-cards">
            <el-row :gutter="20">
              <el-col :span="6">
                <el-card shadow="hover">
                  <el-statistic title="总访问数" :value="accessStatistics.totalCount || 0" />
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card shadow="hover">
                  <el-statistic title="成功数量" :value="accessStatistics.successCount || 0">
                    <template #suffix>
                      <el-tag type="success" size="small">2xx</el-tag>
                    </template>
                  </el-statistic>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card shadow="hover">
                  <el-statistic title="失败数量" :value="accessStatistics.failureCount || 0">
                    <template #suffix>
                      <el-tag type="danger" size="small">4xx/5xx</el-tag>
                    </template>
                  </el-statistic>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card shadow="hover">
                  <el-statistic title="今日访问" :value="accessStatistics.timeStatistics?.today || 0" />
                </el-card>
              </el-col>
            </el-row>
            <el-row :gutter="20" style="margin-top: 20px">
              <el-col :span="12">
                <el-card shadow="hover">
                  <template #header>
                    <span>按请求方法统计</span>
                  </template>
                  <div v-if="accessStatistics.methodStatistics && accessStatistics.methodStatistics.length > 0">
                    <el-tag
                      v-for="item in accessStatistics.methodStatistics"
                      :key="item.method"
                      style="margin-right: 10px; margin-bottom: 10px"
                    >
                      {{ item.method }}: {{ item.count }}
                    </el-tag>
                  </div>
                  <el-empty v-else description="暂无数据" :image-size="80" />
                </el-card>
              </el-col>
              <el-col :span="12">
                <el-card shadow="hover">
                  <template #header>
                    <span>按状态码统计</span>
                  </template>
                  <div v-if="accessStatistics.statusStatistics && accessStatistics.statusStatistics.length > 0">
                    <el-tag
                      v-for="item in accessStatistics.statusStatistics"
                      :key="item.statusCategory"
                      type="info"
                      style="margin-right: 10px; margin-bottom: 10px"
                    >
                      {{ item.statusCategory }}: {{ item.count }}
                    </el-tag>
                  </div>
                  <el-empty v-else description="暂无数据" :image-size="80" />
                </el-card>
              </el-col>
            </el-row>
            <el-row :gutter="20" style="margin-top: 20px">
              <el-col :span="24">
                <el-card shadow="hover">
                  <template #header>
                    <span>时间段统计</span>
                  </template>
                  <el-descriptions :column="3" border>
                    <el-descriptions-item label="今日">
                      <el-statistic :value="accessStatistics.timeStatistics?.today || 0" />
                    </el-descriptions-item>
                    <el-descriptions-item label="本周">
                      <el-statistic :value="accessStatistics.timeStatistics?.week || 0" />
                    </el-descriptions-item>
                    <el-descriptions-item label="本月">
                      <el-statistic :value="accessStatistics.timeStatistics?.month || 0" />
                    </el-descriptions-item>
                  </el-descriptions>
                </el-card>
              </el-col>
            </el-row>
            <el-row :gutter="20" style="margin-top: 20px" v-if="accessStatistics.urlStatistics && accessStatistics.urlStatistics.length > 0">
              <el-col :span="24">
                <el-card shadow="hover">
                  <template #header>
                    <span>热门接口（Top 10）</span>
                  </template>
                  <el-table :data="accessStatistics.urlStatistics" border size="small">
                    <el-table-column prop="url" label="接口URL" min-width="300" show-overflow-tooltip />
                    <el-table-column prop="count" label="访问次数" width="120" />
                  </el-table>
                </el-card>
              </el-col>
            </el-row>
              </div>
              <div v-else class="statistics-loading">
                <el-empty description="点击展开查看统计信息" :image-size="80" />
              </div>
            </el-collapse-item>
          </el-collapse>

          <el-form :inline="true" :model="accessSearchForm" class="search-form">
            <el-form-item>
              <el-button-group>
                <el-button 
                  v-permission="'system:log:delete'"
                  type="warning" 
                  size="small"
                  @click="handleQuickClean('access', 7)"
                >
                  清理7天前
                </el-button>
                <el-button 
                  v-permission="'system:log:delete'"
                  type="warning" 
                  size="small"
                  @click="handleQuickClean('access', 30)"
                >
                  清理30天前
                </el-button>
                <el-button 
                  v-permission="'system:log:delete'"
                  type="warning" 
                  size="small"
                  @click="handleQuickClean('access', 90)"
                >
                  清理90天前
                </el-button>
              </el-button-group>
            </el-form-item>
            <el-form-item label="用户名">
              <el-input v-model="accessSearchForm.username" placeholder="请输入用户名" clearable />
            </el-form-item>
            <el-form-item label="请求方法">
              <el-select v-model="accessSearchForm.method" placeholder="请选择请求方法" clearable>
                <el-option label="GET" value="GET" />
                <el-option label="POST" value="POST" />
                <el-option label="PUT" value="PUT" />
                <el-option label="DELETE" value="DELETE" />
              </el-select>
            </el-form-item>
            <el-form-item label="URL">
              <el-input v-model="accessSearchForm.url" placeholder="请输入URL" clearable />
            </el-form-item>
            <el-form-item label="状态码">
              <el-input v-model="accessSearchForm.statusCode" placeholder="请输入状态码" clearable />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :icon="Search" @click="handleAccessSearch">查询</el-button>
              <el-button :icon="Refresh" @click="handleAccessReset">重置</el-button>
            </el-form-item>
          </el-form>

          <el-table 
            v-loading="accessLoading" 
            :data="accessLogList" 
            border 
            style="width: 100%"
            @selection-change="handleAccessSelectionChange"
          >
            <el-table-column type="selection" width="55" />
            <el-table-column type="index" label="序号" width="60" />
            <el-table-column prop="username" label="用户名" width="120" />
            <el-table-column prop="method" label="请求方法" width="100" />
            <el-table-column prop="url" label="请求URL" min-width="200" show-overflow-tooltip />
            <el-table-column prop="statusCode" label="状态码" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusCodeType(row.statusCode)" size="small">
                  {{ row.statusCode }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="executionTime" label="执行时间(ms)" width="120" />
            <el-table-column prop="ip" label="IP地址" width="130" />
            <el-table-column prop="createTime" label="创建时间" width="180" />
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row }">
                <el-button 
                  v-permission="'system:log:query'"
                  type="primary" 
                  link 
                  size="small"
                  @click="handleViewAccessLog(row)"
                >
                  查看
                </el-button>
                <el-button 
                  v-permission="'system:log:delete'"
                  type="danger" 
                  link 
                  size="small"
                  @click="handleDeleteAccessLog(row)"
                >
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          
          <div class="pagination">
            <el-button 
              v-permission="'system:log:delete'"
              :disabled="accessSelectedRows.length === 0"
              type="danger"
              @click="handleBatchDeleteAccessLog"
            >
              批量删除
            </el-button>
            <el-pagination
              v-model:current-page="accessPagination.pageNo"
              v-model:page-size="accessPagination.pageSize"
              :page-sizes="[10, 20, 50, 100]"
              :total="accessPagination.total"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="handleAccessSizeChange"
              @current-change="handleAccessPageChange"
            />
          </div>
        </el-tab-pane>

        <!-- 错误日志 -->
        <el-tab-pane label="错误日志" name="error">
          <!-- 统计卡片（可折叠） -->
          <el-collapse v-model="errorStatisticsCollapse" class="statistics-collapse">
            <el-collapse-item name="error">
              <template #title>
                <span style="font-weight: bold;">统计信息</span>
              </template>
              <div v-if="errorStatistics" class="statistics-cards">
            <el-row :gutter="20">
              <el-col :span="6">
                <el-card shadow="hover">
                  <el-statistic title="总错误数" :value="errorStatistics.totalCount || 0" />
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card shadow="hover">
                  <el-statistic title="已处理" :value="errorStatistics.handledCount || 0">
                    <template #suffix>
                      <el-tag type="success" size="small">已处理</el-tag>
                    </template>
                  </el-statistic>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card shadow="hover">
                  <el-statistic title="未处理" :value="errorStatistics.unhandledCount || 0">
                    <template #suffix>
                      <el-tag type="warning" size="small">未处理</el-tag>
                    </template>
                  </el-statistic>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card shadow="hover">
                  <el-statistic title="今日错误" :value="errorStatistics.timeStatistics?.today || 0" />
                </el-card>
              </el-col>
            </el-row>
            <el-row :gutter="20" style="margin-top: 20px">
              <el-col :span="12">
                <el-card shadow="hover">
                  <template #header>
                    <span>按错误类型统计</span>
                  </template>
                  <div v-if="errorStatistics.typeStatistics && errorStatistics.typeStatistics.length > 0">
                    <el-tag
                      v-for="item in errorStatistics.typeStatistics"
                      :key="item.errorType"
                      type="danger"
                      style="margin-right: 10px; margin-bottom: 10px"
                    >
                      {{ item.errorType }}: {{ item.count }}
                    </el-tag>
                  </div>
                  <el-empty v-else description="暂无数据" :image-size="80" />
                </el-card>
              </el-col>
              <el-col :span="12">
                <el-card shadow="hover">
                  <template #header>
                    <span>按处理状态统计</span>
                  </template>
                  <el-descriptions :column="2" border>
                    <el-descriptions-item label="已处理">
                      <el-statistic :value="errorStatistics.handleStatusStatistics?.handled || 0" />
                    </el-descriptions-item>
                    <el-descriptions-item label="未处理">
                      <el-statistic :value="errorStatistics.handleStatusStatistics?.unhandled || 0" />
                    </el-descriptions-item>
                  </el-descriptions>
                </el-card>
              </el-col>
            </el-row>
            <el-row :gutter="20" style="margin-top: 20px">
              <el-col :span="24">
                <el-card shadow="hover">
                  <template #header>
                    <span>时间段统计</span>
                  </template>
                  <el-descriptions :column="3" border>
                    <el-descriptions-item label="今日">
                      <el-statistic :value="errorStatistics.timeStatistics?.today || 0" />
                    </el-descriptions-item>
                    <el-descriptions-item label="本周">
                      <el-statistic :value="errorStatistics.timeStatistics?.week || 0" />
                    </el-descriptions-item>
                    <el-descriptions-item label="本月">
                      <el-statistic :value="errorStatistics.timeStatistics?.month || 0" />
                    </el-descriptions-item>
                  </el-descriptions>
                </el-card>
              </el-col>
            </el-row>
              </div>
              <div v-else class="statistics-loading">
                <el-empty description="点击展开查看统计信息" :image-size="80" />
              </div>
            </el-collapse-item>
          </el-collapse>

          <el-form :inline="true" :model="errorSearchForm" class="search-form">
            <el-form-item>
              <el-button-group>
                <el-button 
                  v-permission="'system:log:delete'"
                  type="warning" 
                  size="small"
                  @click="handleQuickClean('error', 7)"
                >
                  清理7天前
                </el-button>
                <el-button 
                  v-permission="'system:log:delete'"
                  type="warning" 
                  size="small"
                  @click="handleQuickClean('error', 30)"
                >
                  清理30天前
                </el-button>
                <el-button 
                  v-permission="'system:log:delete'"
                  type="warning" 
                  size="small"
                  @click="handleQuickClean('error', 90)"
                >
                  清理90天前
                </el-button>
              </el-button-group>
            </el-form-item>
            <el-form-item label="用户名">
              <el-input v-model="errorSearchForm.username" placeholder="请输入用户名" clearable />
            </el-form-item>
            <el-form-item label="错误类型">
              <el-input v-model="errorSearchForm.errorType" placeholder="请输入错误类型" clearable />
            </el-form-item>
            <el-form-item label="处理状态">
              <el-select v-model="errorSearchForm.handleStatus" placeholder="请选择处理状态" clearable>
                <el-option label="未处理" :value="0" />
                <el-option label="已处理" :value="1" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :icon="Search" @click="handleErrorSearch">查询</el-button>
              <el-button :icon="Refresh" @click="handleErrorReset">重置</el-button>
            </el-form-item>
          </el-form>

          <el-table 
            v-loading="errorLoading" 
            :data="errorLogList" 
            border 
            style="width: 100%"
            @selection-change="handleErrorSelectionChange"
          >
            <el-table-column type="selection" width="55" />
            <el-table-column type="index" label="序号" width="60" />
            <el-table-column prop="username" label="用户名" width="120" />
            <el-table-column prop="errorType" label="错误类型" width="150" />
            <el-table-column prop="errorMessage" label="错误消息" min-width="200" show-overflow-tooltip />
            <el-table-column prop="method" label="请求方法" width="100" />
            <el-table-column prop="url" label="请求URL" min-width="200" show-overflow-tooltip />
            <el-table-column prop="ip" label="IP地址" width="130" />
            <el-table-column prop="handleStatus" label="处理状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.handleStatus === 1 ? 'success' : 'warning'" size="small">
                  {{ row.handleStatus === 1 ? '已处理' : '未处理' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="handler" label="处理人" width="120" />
            <el-table-column prop="createTime" label="创建时间" width="180" />
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button 
                  v-permission="'system:log:query'"
                  type="primary" 
                  link 
                  size="small"
                  @click="handleViewErrorLog(row)"
                >
                  查看
                </el-button>
                <el-button 
                  v-permission="'system:log:edit'"
                  v-if="row.handleStatus === 0"
                  type="success" 
                  link 
                  size="small"
                  @click="handleHandleErrorLog(row)"
                >
                  处理
                </el-button>
                <el-button 
                  v-permission="'system:log:delete'"
                  type="danger" 
                  link 
                  size="small"
                  @click="handleDeleteErrorLog(row)"
                >
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          
          <div class="pagination">
            <el-button 
              v-permission="'system:log:delete'"
              :disabled="errorSelectedRows.length === 0"
              type="danger"
              @click="handleBatchDeleteErrorLog"
            >
              批量删除
            </el-button>
            <el-pagination
              v-model:current-page="errorPagination.pageNo"
              v-model:page-size="errorPagination.pageSize"
              :page-sizes="[10, 20, 50, 100]"
              :total="errorPagination.total"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="handleErrorSizeChange"
              @current-change="handleErrorPageChange"
            />
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 日志详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      :title="detailDialogTitle"
      width="800px"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="用户名">{{ currentLog.username || '-' }}</el-descriptions-item>
        <el-descriptions-item label="IP地址">{{ currentLog.ip || '-' }}</el-descriptions-item>
        <el-descriptions-item label="请求方法">{{ currentLog.method || '-' }}</el-descriptions-item>
        <el-descriptions-item label="请求URL">{{ currentLog.url || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">{{ currentLog.createTime || '-' }}</el-descriptions-item>
        <el-descriptions-item v-if="currentLog.params" label="请求参数" :span="2">
          <pre style="max-height: 200px; overflow: auto;">{{ formatJson(currentLog.params) }}</pre>
        </el-descriptions-item>
        <el-descriptions-item v-if="currentLog.result" label="返回结果" :span="2">
          <pre style="max-height: 200px; overflow: auto;">{{ formatJson(currentLog.result) }}</pre>
        </el-descriptions-item>
        <el-descriptions-item v-if="currentLog.errorMessage" label="错误消息" :span="2">
          {{ currentLog.errorMessage }}
        </el-descriptions-item>
        <el-descriptions-item v-if="currentLog.errorStack" label="错误堆栈" :span="2">
          <pre style="max-height: 300px; overflow: auto; font-size: 12px;">{{ currentLog.errorStack }}</pre>
        </el-descriptions-item>
        <el-descriptions-item v-if="currentLog.handleRemark" label="处理备注" :span="2">
          {{ currentLog.handleRemark }}
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 处理错误日志对话框 -->
    <el-dialog
      v-model="handleDialogVisible"
      title="处理错误日志"
      width="500px"
    >
      <el-form label-width="100px">
        <el-form-item label="处理备注">
          <el-input 
            v-model="handleRemark" 
            type="textarea"
            :rows="4"
            placeholder="请输入处理备注"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleHandleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import {
  getOperateLogList,
  deleteOperateLog,
  batchDeleteOperateLog,
  getAccessLogList,
  deleteAccessLog,
  batchDeleteAccessLog,
  getErrorLogList,
  handleErrorLog,
  deleteErrorLog,
  batchDeleteErrorLog,
  getOperateLogStatistics,
  getAccessLogStatistics,
  getErrorLogStatistics,
  cleanOperateLogs,
  cleanAccessLogs,
  cleanErrorLogs
} from '@/api/log'

const activeTab = ref('operate')

// 统计折叠状态（默认折叠，空数组表示折叠）
const operateStatisticsCollapse = ref([])
const accessStatisticsCollapse = ref([])
const errorStatisticsCollapse = ref([])

// 操作日志统计
const operateStatistics = ref(null)

// 访问日志统计
const accessStatistics = ref(null)

// 错误日志统计
const errorStatistics = ref(null)

// 操作日志
const operateLoading = ref(false)
const operateLogList = ref([])
const operateSelectedRows = ref([])
const operateSearchForm = reactive({
  username: '',
  module: '',
  operateType: '',
  status: null
})
const operatePagination = reactive({
  pageNo: 1,
  pageSize: 10,
  total: 0
})

// 访问日志
const accessLoading = ref(false)
const accessLogList = ref([])
const accessSelectedRows = ref([])
const accessSearchForm = reactive({
  username: '',
  method: '',
  url: '',
  statusCode: null
})
const accessPagination = reactive({
  pageNo: 1,
  pageSize: 10,
  total: 0
})

// 错误日志
const errorLoading = ref(false)
const errorLogList = ref([])
const errorSelectedRows = ref([])
const errorSearchForm = reactive({
  username: '',
  errorType: '',
  handleStatus: null
})
const errorPagination = reactive({
  pageNo: 1,
  pageSize: 10,
  total: 0
})

// 详情对话框
const detailDialogVisible = ref(false)
const detailDialogTitle = ref('')
const currentLog = ref({})

// 处理对话框
const handleDialogVisible = ref(false)
const handleRemark = ref('')
const currentErrorLogId = ref(null)

// 获取状态码类型
const getStatusCodeType = (statusCode) => {
  if (!statusCode) return 'info'
  if (statusCode >= 200 && statusCode < 300) return 'success'
  if (statusCode >= 300 && statusCode < 400) return 'info'
  if (statusCode >= 400 && statusCode < 500) return 'warning'
  return 'danger'
}

// 格式化JSON
const formatJson = (str) => {
  if (!str) return ''
  try {
    const obj = JSON.parse(str)
    return JSON.stringify(obj, null, 2)
  } catch (e) {
    return str
  }
}

// 标签切换
const handleTabChange = (tabName) => {
  if (tabName === 'operate') {
    fetchOperateLogList()
    // 如果统计面板已展开，则请求统计数据
    if (operateStatisticsCollapse.value.includes('operate')) {
      fetchOperateLogStatistics()
    }
  } else if (tabName === 'access') {
    fetchAccessLogList()
    // 如果统计面板已展开，则请求统计数据
    if (accessStatisticsCollapse.value.includes('access')) {
      fetchAccessLogStatistics()
    }
  } else if (tabName === 'error') {
    fetchErrorLogList()
    // 如果统计面板已展开，则请求统计数据
    if (errorStatisticsCollapse.value.includes('error')) {
      fetchErrorLogStatistics()
    }
  }
}

// 监听统计面板展开/折叠
const watchOperateStatisticsCollapse = () => {
  if (operateStatisticsCollapse.value.includes('operate') && !operateStatistics.value) {
    fetchOperateLogStatistics()
  }
}

const watchAccessStatisticsCollapse = () => {
  if (accessStatisticsCollapse.value.includes('access') && !accessStatistics.value) {
    fetchAccessLogStatistics()
  }
}

const watchErrorStatisticsCollapse = () => {
  if (errorStatisticsCollapse.value.includes('error') && !errorStatistics.value) {
    fetchErrorLogStatistics()
  }
}

// 获取操作日志统计
const fetchOperateLogStatistics = async () => {
  try {
    const res = await getOperateLogStatistics()
    if (res.code === 200) {
      operateStatistics.value = res.data
    }
  } catch (error) {
    console.error('获取操作日志统计失败', error)
  }
}

// 获取访问日志统计
const fetchAccessLogStatistics = async () => {
  try {
    const res = await getAccessLogStatistics()
    if (res.code === 200) {
      accessStatistics.value = res.data
    }
  } catch (error) {
    console.error('获取访问日志统计失败', error)
  }
}

// 获取错误日志统计
const fetchErrorLogStatistics = async () => {
  try {
    const res = await getErrorLogStatistics()
    if (res.code === 200) {
      errorStatistics.value = res.data
    }
  } catch (error) {
    console.error('获取错误日志统计失败', error)
  }
}

// 快速清理
const handleQuickClean = (type, days) => {
  const typeNames = {
    operate: '操作日志',
    access: '访问日志',
    error: '错误日志'
  }
  const typeName = typeNames[type] || '日志'
  
  ElMessageBox.confirm(
    `确定要清理${days}天前的${typeName}吗？此操作不可恢复！`,
    '确认清理',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      let res
      if (type === 'operate') {
        res = await cleanOperateLogs(days)
      } else if (type === 'access') {
        res = await cleanAccessLogs(days)
      } else if (type === 'error') {
        res = await cleanErrorLogs(days)
      }
      
      if (res.code === 200) {
        ElMessage.success(`清理成功，共删除 ${res.data.deletedCount || 0} 条记录`)
        // 刷新列表
        if (type === 'operate') {
          fetchOperateLogList()
          fetchOperateLogStatistics()
        } else if (type === 'access') {
          fetchAccessLogList()
          fetchAccessLogStatistics()
        } else if (type === 'error') {
          fetchErrorLogList()
          fetchErrorLogStatistics()
        }
      }
    } catch (error) {
      ElMessage.error('清理失败')
    }
  })
}

// 获取操作日志列表
const fetchOperateLogList = async () => {
  operateLoading.value = true
  try {
    const params = {
      pageNo: operatePagination.pageNo,
      pageSize: operatePagination.pageSize,
      ...operateSearchForm
    }
    const res = await getOperateLogList(params)
    if (res.code === 200) {
      operateLogList.value = res.data?.list || []
      operatePagination.total = res.data?.total || 0
    }
  } catch (error) {
    ElMessage.error('获取操作日志列表失败')
  } finally {
    operateLoading.value = false
  }
}

// 获取访问日志列表
const fetchAccessLogList = async () => {
  accessLoading.value = true
  try {
    const params = {
      pageNo: accessPagination.pageNo,
      pageSize: accessPagination.pageSize,
      ...accessSearchForm
    }
    const res = await getAccessLogList(params)
    if (res.code === 200) {
      accessLogList.value = res.data?.list || []
      accessPagination.total = res.data?.total || 0
    }
  } catch (error) {
    ElMessage.error('获取访问日志列表失败')
  } finally {
    accessLoading.value = false
  }
}

// 获取错误日志列表
const fetchErrorLogList = async () => {
  errorLoading.value = true
  try {
    const params = {
      pageNo: errorPagination.pageNo,
      pageSize: errorPagination.pageSize,
      ...errorSearchForm
    }
    const res = await getErrorLogList(params)
    if (res.code === 200) {
      errorLogList.value = res.data?.list || []
      errorPagination.total = res.data?.total || 0
    }
  } catch (error) {
    ElMessage.error('获取错误日志列表失败')
  } finally {
    errorLoading.value = false
  }
}

// 操作日志选择变化
const handleOperateSelectionChange = (selection) => {
  operateSelectedRows.value = selection
}

// 操作日志搜索
const handleOperateSearch = () => {
  operatePagination.pageNo = 1
  fetchOperateLogList()
}

// 操作日志重置
const handleOperateReset = () => {
  operateSearchForm.username = ''
  operateSearchForm.module = ''
  operateSearchForm.operateType = ''
  operateSearchForm.status = null
  fetchOperateLogList()
}

// 访问日志选择变化
const handleAccessSelectionChange = (selection) => {
  accessSelectedRows.value = selection
}

// 访问日志搜索
const handleAccessSearch = () => {
  accessPagination.pageNo = 1
  fetchAccessLogList()
}

// 访问日志重置
const handleAccessReset = () => {
  accessSearchForm.username = ''
  accessSearchForm.method = ''
  accessSearchForm.url = ''
  accessSearchForm.statusCode = null
  fetchAccessLogList()
}

// 错误日志选择变化
const handleErrorSelectionChange = (selection) => {
  errorSelectedRows.value = selection
}

// 错误日志搜索
const handleErrorSearch = () => {
  errorPagination.pageNo = 1
  fetchErrorLogList()
}

// 错误日志重置
const handleErrorReset = () => {
  errorSearchForm.username = ''
  errorSearchForm.errorType = ''
  errorSearchForm.handleStatus = null
  fetchErrorLogList()
}

// 查看操作日志
const handleViewOperateLog = (row) => {
  currentLog.value = row
  detailDialogTitle.value = '操作日志详情'
  detailDialogVisible.value = true
}

// 删除操作日志
const handleDeleteOperateLog = (row) => {
  ElMessageBox.confirm('确定要删除该操作日志吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteOperateLog(row.id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        fetchOperateLogList()
      }
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

// 查看访问日志
const handleViewAccessLog = (row) => {
  currentLog.value = row
  detailDialogTitle.value = '访问日志详情'
  detailDialogVisible.value = true
}

// 删除访问日志
const handleDeleteAccessLog = (row) => {
  ElMessageBox.confirm('确定要删除该访问日志吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteAccessLog(row.id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        fetchAccessLogList()
      }
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

// 查看错误日志
const handleViewErrorLog = (row) => {
  currentLog.value = row
  detailDialogTitle.value = '错误日志详情'
  detailDialogVisible.value = true
}

// 处理错误日志
const handleHandleErrorLog = (row) => {
  currentErrorLogId.value = row.id
  handleRemark.value = ''
  handleDialogVisible.value = true
}

// 提交处理
const handleHandleSubmit = async () => {
  try {
    const res = await handleErrorLog(currentErrorLogId.value, handleRemark.value)
    if (res.code === 200) {
      ElMessage.success('处理成功')
      handleDialogVisible.value = false
      fetchErrorLogList()
    }
  } catch (error) {
    ElMessage.error('处理失败')
  }
}

// 删除错误日志
const handleDeleteErrorLog = (row) => {
  ElMessageBox.confirm('确定要删除该错误日志吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteErrorLog(row.id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        fetchErrorLogList()
      }
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

// 批量删除操作日志
const handleBatchDeleteOperateLog = () => {
  if (operateSelectedRows.value.length === 0) {
    ElMessage.warning('请选择要删除的日志')
    return
  }
  ElMessageBox.confirm(`确定要删除选中的 ${operateSelectedRows.value.length} 条操作日志吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const ids = operateSelectedRows.value.map(row => row.id)
      const res = await batchDeleteOperateLog(ids)
      if (res.code === 200) {
        ElMessage.success('批量删除成功')
        operateSelectedRows.value = []
        fetchOperateLogList()
      }
    } catch (error) {
      ElMessage.error('批量删除失败')
    }
  })
}

// 批量删除访问日志
const handleBatchDeleteAccessLog = () => {
  if (accessSelectedRows.value.length === 0) {
    ElMessage.warning('请选择要删除的日志')
    return
  }
  ElMessageBox.confirm(`确定要删除选中的 ${accessSelectedRows.value.length} 条访问日志吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const ids = accessSelectedRows.value.map(row => row.id)
      const res = await batchDeleteAccessLog(ids)
      if (res.code === 200) {
        ElMessage.success('批量删除成功')
        accessSelectedRows.value = []
        fetchAccessLogList()
      }
    } catch (error) {
      ElMessage.error('批量删除失败')
    }
  })
}

// 批量删除错误日志
const handleBatchDeleteErrorLog = () => {
  if (errorSelectedRows.value.length === 0) {
    ElMessage.warning('请选择要删除的日志')
    return
  }
  ElMessageBox.confirm(`确定要删除选中的 ${errorSelectedRows.value.length} 条错误日志吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const ids = errorSelectedRows.value.map(row => row.id)
      const res = await batchDeleteErrorLog(ids)
      if (res.code === 200) {
        ElMessage.success('批量删除成功')
        errorSelectedRows.value = []
        fetchErrorLogList()
      }
    } catch (error) {
      ElMessage.error('批量删除失败')
    }
  })
}

// 操作日志分页
const handleOperateSizeChange = () => {
  fetchOperateLogList()
}

const handleOperatePageChange = () => {
  fetchOperateLogList()
}

// 访问日志分页
const handleAccessSizeChange = () => {
  fetchAccessLogList()
}

const handleAccessPageChange = () => {
  fetchAccessLogList()
}

// 错误日志分页
const handleErrorSizeChange = () => {
  fetchErrorLogList()
}

const handleErrorPageChange = () => {
  fetchErrorLogList()
}

// 监听折叠面板状态变化
watch(operateStatisticsCollapse, () => {
  watchOperateStatisticsCollapse()
})

watch(accessStatisticsCollapse, () => {
  watchAccessStatisticsCollapse()
})

watch(errorStatisticsCollapse, () => {
  watchErrorStatisticsCollapse()
})

onMounted(() => {
  fetchOperateLogList()
  // 默认不请求统计数据，只有展开统计面板时才请求
})
</script>

<style scoped>
.log-management {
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
  justify-content: space-between;
  align-items: center;
}

pre {
  margin: 0;
  white-space: pre-wrap;
  word-wrap: break-word;
}

.statistics-collapse {
  margin-bottom: 20px;
}

.statistics-cards {
  margin-bottom: 20px;
}

.statistics-loading {
  padding: 20px;
  text-align: center;
}
</style>

