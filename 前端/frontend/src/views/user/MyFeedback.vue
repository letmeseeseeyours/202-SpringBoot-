<template>
  <div class="my-feedback-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的反馈</span>
        </div>
      </template>

      <!-- 筛选条件（value 用 all/字符串，便于选中后显示文案；请求时转为数字） -->
      <el-form :model="queryParams" :inline="true" class="filter-form">
        <el-form-item label="反馈类型">
          <el-select v-model="queryParams.type" placeholder="选择类型" clearable style="width: 120px">
            <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="处理状态">
          <el-select v-model="queryParams.status" placeholder="选择状态" clearable style="width: 120px">
            <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 反馈列表 -->
      <el-table :data="feedbackList" stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="seatNumber" label="座位号" width="120" />
        <el-table-column prop="feedbackType" label="反馈类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.feedbackType ?? row.type)" size="small">
              {{ getTypeLabel(row.feedbackType ?? row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="反馈内容" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" label="处理状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 0" type="warning" size="small">待处理</el-tag>
            <el-tag v-else-if="row.status === 1" type="info" size="small">处理中</el-tag>
            <el-tag v-else-if="row.status === 2" type="success" size="small">已处理</el-tag>
            <el-tag v-else type="info" size="small">未知</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="反馈时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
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
import { ElMessage } from 'element-plus'
import { seatReviewApi } from '@/api/seatReview'
import type { SeatFeedback, PageParams, PageResponse } from '@/api/seatReview'
import { formatDateTime } from '@/utils/date'

const loading = ref(false)
const feedbackList = ref<SeatFeedback[]>([])
const total = ref(0)

const queryParams = reactive<PageParams & { type?: string; status?: string }>({
  page: 1,
  pageSize: 10,
  type: 'all',
  status: 'all'
})

const typeOptions = [
  { label: '全部', value: 'all' },
  { label: '设备故障', value: '1' },
  { label: '环境问题', value: '2' },
  { label: '其他', value: '3' }
]
const statusOptions = [
  { label: '全部', value: 'all' },
  { label: '待处理', value: '0' },
  { label: '处理中', value: '1' },
  { label: '已处理', value: '2' }
]

// 获取反馈类型标签
const getTypeLabel = (type: number): string => {
  const typeMap: Record<number, string> = {
    1: '设备故障',
    2: '环境问题',
    3: '其他'
  }
  return typeMap[type] || '未知'
}

// 获取反馈类型标签颜色
const getTypeTagType = (type: number): string => {
  const typeMap: Record<number, string> = {
    1: 'danger',
    2: 'warning',
    3: 'info'
  }
  return typeMap[type] || ''
}

// 加载反馈列表
const loadFeedbacks = async () => {
  loading.value = true
  try {
    // 构建请求参数（ plain object 避免 axios 序列化异常）
    const params: Record<string, number | string> = {
      page: queryParams.page,
      pageSize: queryParams.pageSize
    }
    const t = queryParams.type
    const s = queryParams.status
    if (t && t !== 'all') params.type = Number(t)
    if (s && s !== 'all') params.status = Number(s)
    const response = await seatReviewApi.getMyFeedbacks(params as any)
    if (response.code === 200 && response.data) {
      feedbackList.value = response.data.list || []
      total.value = response.data.total || 0
    }
  } catch (error: any) {
    ElMessage.error(error.message || '加载反馈列表失败')
  } finally {
    loading.value = false
  }
}

// 查询
const handleSearch = () => {
  queryParams.page = 1
  loadFeedbacks()
}

// 重置
const handleReset = () => {
  queryParams.type = 'all'
  queryParams.status = 'all'
  queryParams.page = 1
  loadFeedbacks()
}

// 分页变化
const handleSizeChange = (size: number) => {
  queryParams.pageSize = size
  queryParams.page = 1
  loadFeedbacks()
}

const handlePageChange = (page: number) => {
  queryParams.page = page
  loadFeedbacks()
}

// 初始化
onMounted(() => {
  loadFeedbacks()
})
</script>

<style scoped>
.my-feedback-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 18px;
  font-weight: bold;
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
