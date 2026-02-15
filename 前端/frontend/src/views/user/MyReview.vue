<template>
  <div class="my-review-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的评价</span>
        </div>
      </template>

      <!-- 筛选条件 -->
      <el-form :model="queryParams" :inline="true" class="filter-form">
        <el-form-item label="座位号">
          <el-input
            v-model="queryParams.seatNumber"
            placeholder="输入座位号模糊查询"
            clearable
            style="width: 160px"
          />
        </el-form-item>
        <el-form-item label="评分">
          <el-select v-model="queryParams.rating" placeholder="全部" clearable style="width: 120px">
            <el-option label="全部" value="" />
            <el-option v-for="n in 5" :key="n" :label="`${n}星`" :value="String(n)" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 评价列表 -->
      <el-table :data="reviewList" stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="seatNumber" label="座位号" width="120" />
        <el-table-column prop="rating" label="评分" width="140" align="left">
          <template #default="{ row }">
            <span class="rating-stars" :title="`${ratingValue(row.rating)}星`">
              {{ ratingStars(row.rating) }} {{ ratingValue(row.rating) }}星
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="评价内容" min-width="200" show-overflow-tooltip />
        <el-table-column prop="createTime" label="评价时间" width="180">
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
import type { SeatReview, PageParams, PageResponse } from '@/api/seatReview'
import { formatDateTime } from '@/utils/date'

const loading = ref(false)
const reviewList = ref<SeatReview[]>([])
const total = ref(0)

const queryParams = reactive<PageParams & { seatNumber?: string; rating?: string }>({
  page: 1,
  pageSize: 10,
  seatNumber: '',
  rating: ''
})

// 评分 1-5 的数值（避免表格列挤压导致显示不完整）
const ratingValue = (v: unknown) => Math.min(5, Math.max(1, Number(v) || 0))
const ratingStars = (v: unknown) => {
  const n = ratingValue(v)
  return '★'.repeat(n) + '☆'.repeat(5 - n)
}

// 加载评价列表
const loadReviews = async () => {
  loading.value = true
  try {
    const params: Record<string, unknown> = { ...queryParams }
    if (params.seatNumber === '') delete params.seatNumber
    if (params.rating === '' || params.rating === undefined) delete params.rating
    else params.rating = Number(params.rating)
    const response = await seatReviewApi.getMyReviews(params as Parameters<typeof seatReviewApi.getMyReviews>[0])
    if (response.code === 200 && response.data) {
      reviewList.value = response.data.list || []
      total.value = response.data.total || 0
    }
  } catch (error: any) {
    ElMessage.error(error.message || '加载评价列表失败')
  } finally {
    loading.value = false
  }
}

// 查询
const handleSearch = () => {
  queryParams.page = 1
  loadReviews()
}

// 重置
const handleReset = () => {
  queryParams.seatNumber = ''
  queryParams.rating = ''
  queryParams.page = 1
  loadReviews()
}

// 分页变化
const handleSizeChange = (size: number) => {
  queryParams.pageSize = size
  queryParams.page = 1
  loadReviews()
}

const handlePageChange = (page: number) => {
  queryParams.page = page
  loadReviews()
}

// 初始化
onMounted(() => {
  loadReviews()
})
</script>

<style scoped>
.my-review-container {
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

.rating-stars {
  color: #f7ba2a;
  letter-spacing: 1px;
}
</style>
