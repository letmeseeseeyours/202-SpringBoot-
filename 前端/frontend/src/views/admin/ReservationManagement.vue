<template>
  <div class="reservation-management-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>预约管理</span>
        </div>
      </template>

      <!-- 筛选条件 -->
      <el-form :model="queryParams" :inline="true" class="filter-form">
        <el-form-item label="用户名">
          <el-input
            v-model="queryParams.username"
            placeholder="请输入用户名"
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        
        <el-form-item label="座位号">
          <el-input
            v-model="queryParams.seatId"
            placeholder="请输入座位ID"
            clearable
            type="number"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        
        <el-form-item label="预约状态">
          <el-select v-model="queryParams.status" placeholder="选择状态" clearable style="min-width: 120px">
            <el-option label="全部" value="" />
            <el-option label="正常" value="0" />
            <el-option label="已取消" value="1" />
            <el-option label="已过期" value="2" />
            <el-option label="已签到" value="3" />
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

      <!-- 预约列表 -->
      <el-table :data="reservationList" stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="seatNumber" label="座位号" width="120" />
        <el-table-column prop="area" label="区域" width="150" />
        <el-table-column prop="date" label="预约日期" width="120">
          <template #default="{ row }">
            {{ formatDate(row.date) }}
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="150">
          <template #default="{ row }">
            {{ formatTime(row.startTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="endTime" label="结束时间" width="150">
          <template #default="{ row }">
            {{ formatTime(row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 0" type="success" size="small">正常</el-tag>
            <el-tag v-else-if="row.status === 1" type="info" size="small">已取消</el-tag>
            <el-tag v-else-if="row.status === 2" type="warning" size="small">已过期</el-tag>
            <el-tag v-else-if="row.status === 3" type="success" size="small">已签到</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="checkinTime" label="签到时间" width="150">
          <template #default="{ row }">
            {{ row.checkinTime ? formatDateTime(row.checkinTime) : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="150">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 0"
              type="danger"
              size="small"
              link
              @click="handleCancel(row)"
            >
              取消预约
            </el-button>
            <span v-else style="color: #909399;">-</span>
          </template>
        </el-table-column>
      </el-table>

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
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminApi } from '@/api/admin'
import type { Reservation, AdminReservationQueryParams } from '@/api/admin'
import { formatDate, formatDateTime, formatTime } from '@/utils/date'

const loading = ref(false)
const reservationList = ref<Reservation[]>([])
const total = ref(0)
const dateRange = ref<[string, string] | null>(null)

const queryParams = reactive<AdminReservationQueryParams>({
  page: 1,
  pageSize: 20,
  username: '',
  seatId: undefined,
  status: '' as any,
  startDate: '',
  endDate: ''
})

// 加载预约列表
const loadReservations = async () => {
  loading.value = true
  try {
    const params: any = { ...queryParams }
    if (params.status === '' || params.status === undefined) delete params.status
    else params.status = Number(params.status)
    if (params.seatId === '' || params.seatId === undefined) delete params.seatId
    else params.seatId = Number(params.seatId)
    if (params.username === '') delete params.username
    if (params.startDate === '') delete params.startDate
    if (params.endDate === '') delete params.endDate

    const response = await adminApi.getReservations(params)
    if (response.code === 200 && response.data) {
      reservationList.value = response.data.list || []
      total.value = response.data.total || 0
    }
  } catch (error: any) {
    ElMessage.error(error.message || '加载预约列表失败')
  } finally {
    loading.value = false
  }
}

// 查询
const handleSearch = () => {
  queryParams.page = 1
  loadReservations()
}

// 重置
const handleReset = () => {
  queryParams.username = ''
  queryParams.seatId = undefined
  queryParams.status = '' as any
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

// 取消预约
const handleCancel = (row: Reservation) => {
  ElMessageBox.confirm(
    `确定要取消用户 ${row.username} 的预约吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const response = await adminApi.cancelReservation(row.id!)
      if (response.code === 200) {
        ElMessage.success('取消预约成功')
        loadReservations()
      }
    } catch (error: any) {
      ElMessage.error(error.message || '取消预约失败')
    }
  })
}

// 分页变化
const handleSizeChange = (size: number) => {
  queryParams.pageSize = size
  queryParams.page = 1
  loadReservations()
}

const handlePageChange = (page: number) => {
  queryParams.page = page
  loadReservations()
}

// 初始化
onMounted(() => {
  loadReservations()
})
</script>

<style scoped>
.reservation-management-container {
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
</style>
