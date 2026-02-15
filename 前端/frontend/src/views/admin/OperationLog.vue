<template>
  <div class="operation-log-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>操作日志</span>
        </div>
      </template>

      <!-- 筛选条件 -->
      <el-form :model="queryParams" :inline="true" class="filter-form">
        <el-form-item label="操作员ID">
          <el-input
            v-model="queryParams.operatorId"
            placeholder="请输入操作员ID"
            clearable
            type="number"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        
        <el-form-item label="操作类型">
          <el-select v-model="queryParams.operationType" placeholder="选择操作类型" clearable style="min-width: 140px">
            <el-option label="全部" value="" />
            <el-option label="用户状态更新" value="USER_STATUS_UPDATE" />
            <el-option label="座位新增" value="SEAT_ADD" />
            <el-option label="座位更新" value="SEAT_UPDATE" />
            <el-option label="座位删除" value="SEAT_DELETE" />
            <el-option label="用户密码重置" value="USER_PASSWORD_RESET" />
            <el-option label="预约取消" value="RESERVATION_CANCEL" />
            <el-option label="配置更新" value="CONFIG_UPDATE" />
            <el-option label="违规记录" value="VIOLATION_ADD" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="模块">
          <el-select v-model="queryParams.module" placeholder="选择模块" clearable style="min-width: 120px">
            <el-option label="全部" value="" />
            <el-option label="用户管理" value="用户管理" />
            <el-option label="座位管理" value="座位管理" />
            <el-option label="预约管理" value="预约管理" />
            <el-option label="配置管理" value="配置管理" />
            <el-option label="违规管理" value="违规管理" />
            <el-option label="评价管理" value="评价管理" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="日期范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            @change="handleDateRangeChange"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 日志列表 -->
      <el-table :data="logList" stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="logId" label="ID" width="80" />
        <el-table-column prop="operatorName" label="操作员" width="120" />
        <el-table-column prop="module" label="模块" width="120" />
        <el-table-column prop="operationType" label="操作类型" width="160">
          <template #default="{ row }">
            <el-tag :type="getActionTagType(row.operationType)" size="small">
              {{ getActionLabel(row.operationType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operationDesc" label="操作描述" min-width="260" show-overflow-tooltip />
        <el-table-column prop="requestUrl" label="请求URL" min-width="260" show-overflow-tooltip />
        <el-table-column prop="ipAddress" label="IP地址" width="150" />
        <el-table-column prop="operationTime" label="操作时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.operationTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" link @click="handleViewDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 详情弹窗 -->
      <el-dialog v-model="detailVisible" title="操作日志详情" width="600px" destroy-on-close>
        <el-descriptions v-if="detailLog" :column="1" border>
          <el-descriptions-item label="日志ID">{{ detailLog.logId }}</el-descriptions-item>
          <el-descriptions-item label="操作员">{{ detailLog.operatorName }} (ID: {{ detailLog.operatorId }})</el-descriptions-item>
          <el-descriptions-item label="模块">{{ detailLog.module }}</el-descriptions-item>
          <el-descriptions-item label="操作类型">{{ getActionLabel(detailLog.operationType) }}</el-descriptions-item>
          <el-descriptions-item label="操作描述">{{ detailLog.operationDesc }}</el-descriptions-item>
          <el-descriptions-item label="请求方法">{{ detailLog.requestMethod }}</el-descriptions-item>
          <el-descriptions-item label="请求URL">{{ detailLog.requestUrl }}</el-descriptions-item>
          <el-descriptions-item label="请求参数"><pre class="log-params">{{ detailLog.requestParams || '-' }}</pre></el-descriptions-item>
          <el-descriptions-item label="IP地址">{{ detailLog.ipAddress || '-' }}</el-descriptions-item>
          <el-descriptions-item label="操作状态">
            <el-tag :type="detailLog.operationStatus === 1 ? 'success' : 'danger'" size="small">
              {{ detailLog.operationStatus === 1 ? '成功' : '失败' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item v-if="detailLog.errorMsg" label="错误信息">{{ detailLog.errorMsg }}</el-descriptions-item>
          <el-descriptions-item label="操作时间">{{ formatDateTime(detailLog.operationTime) }}</el-descriptions-item>
        </el-descriptions>
      </el-dialog>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="queryParams.page"
          v-model:page-size="queryParams.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { adminApi } from '@/api/admin'
import type { PageParams, PageResponse } from '@/types'
import { formatDateTime } from '@/utils/date'

const loading = ref(false)
const logList = ref<any[]>([])
const total = ref(0)
const dateRange = ref<[string, string] | null>(null)
const detailVisible = ref(false)
const detailLog = ref<any>(null)

const queryParams = reactive<PageParams & { operatorId?: number; operationType?: string; module?: string; startDate?: string; endDate?: string }>({
  page: 1,
  pageSize: 20,
  operatorId: undefined,
  operationType: '',
  module: '',
  startDate: '',
  endDate: ''
})

// 获取操作类型标签
const getActionLabel = (operationType: string): string => {
  const actionMap: Record<string, string> = {
    USER_STATUS_UPDATE: '用户状态更新',
    SEAT_ADD: '座位新增',
    SEAT_UPDATE: '座位更新',
    SEAT_DELETE: '座位删除',
    USER_PASSWORD_RESET: '用户密码重置',
    RESERVATION_CANCEL: '预约取消',
    CONFIG_UPDATE: '配置更新',
    CONFIG_ADD: '配置新增',
    CONFIG_DELETE: '配置删除',
    VIOLATION_ADD: '违规记录',
    VIOLATION_HANDLE: '违规处理',
    REVIEW_DELETE: '删除评价'
  }
  return actionMap[operationType] || operationType
}

// 获取操作类型标签颜色
const getActionTagType = (operationType: string): string => {
  const typeMap: Record<string, string> = {
    USER_STATUS_UPDATE: 'warning',
    SEAT_ADD: 'success',
    SEAT_UPDATE: 'primary',
    SEAT_DELETE: 'danger',
    USER_PASSWORD_RESET: 'info',
    RESERVATION_CANCEL: 'warning',
    CONFIG_UPDATE: 'primary',
    CONFIG_ADD: 'success',
    CONFIG_DELETE: 'danger',
    VIOLATION_ADD: 'danger',
    VIOLATION_HANDLE: 'warning',
    REVIEW_DELETE: 'danger'
  }
  return typeMap[operationType] || 'info'
}

// 加载日志列表
const loadLogs = async () => {
  loading.value = true
  try {
    const params = {
      ...queryParams
    }
    
    Object.keys(params).forEach(key => {
      if (params[key as keyof typeof params] === '' || params[key as keyof typeof params] === undefined) {
        delete params[key as keyof typeof params]
      }
    })

    const response = await adminApi.getOperationLogs(params)
    if (response.code === 200 && response.data) {
      logList.value = response.data.list || []
      total.value = response.data.total || 0
    }
  } catch (error: any) {
    ElMessage.error(error.message || '加载操作日志失败')
  } finally {
    loading.value = false
  }
}

// 查询
const handleSearch = () => {
  queryParams.page = 1
  loadLogs()
}

// 重置
const handleReset = () => {
  queryParams.operatorId = undefined
  queryParams.operationType = ''
  queryParams.module = ''
  queryParams.startDate = ''
  queryParams.endDate = ''
  dateRange.value = null
  handleSearch()
}

// 日期范围变化
const handleDateRangeChange = (range: [string, string] | null) => {
  if (range) {
    queryParams.startDate = range[0]
    queryParams.endDate = range[1]
  } else {
    queryParams.startDate = ''
    queryParams.endDate = ''
  }
}

// 分页变化
const handleSizeChange = (size: number) => {
  queryParams.pageSize = size
  queryParams.page = 1
  loadLogs()
}

const handlePageChange = (page: number) => {
  queryParams.page = page
  loadLogs()
}

// 查看详情
const handleViewDetail = async (row: any) => {
  try {
    const response = await adminApi.getOperationLogDetail(row.logId)
    if (response.code === 200 && response.data?.log) {
      detailLog.value = response.data.log
      detailVisible.value = true
    }
  } catch (e: any) {
    ElMessage.error(e.message || '获取详情失败')
  }
}

// 初始化
onMounted(() => {
  loadLogs()
})
</script>

<style scoped>
.operation-log-container {
  max-width: 1400px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.filter-form {
  margin-bottom: 20px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.log-params {
  margin: 0;
  font-size: 12px;
  max-height: 200px;
  overflow: auto;
  white-space: pre-wrap;
  word-break: break-all;
}
</style>


