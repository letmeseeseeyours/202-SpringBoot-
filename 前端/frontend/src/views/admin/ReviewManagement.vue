<template>
  <div class="review-management-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>座位评价管理</span>
        </div>
      </template>

      <!-- 筛选条件 -->
      <el-form :model="queryParams" :inline="true" class="filter-form">
        <el-form-item label="座位ID">
          <el-input
            v-model="queryParams.seatId"
            placeholder="请输入座位ID"
            clearable
            type="number"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        
        <el-form-item label="评分">
          <el-select v-model="queryParams.rating" placeholder="选择评分" clearable style="min-width: 120px">
            <el-option label="全部" value="" />
            <el-option label="1星" value="1" />
            <el-option label="2星" value="2" />
            <el-option label="3星" value="3" />
            <el-option label="4星" value="4" />
            <el-option label="5星" value="5" />
          </el-select>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 评价列表 -->
      <el-table :data="reviewList" stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="seatNumber" label="座位号" width="120" />
        <el-table-column prop="rating" label="评分" width="120">
          <template #default="{ row }">
            <el-rate v-model="row.rating" disabled show-score />
          </template>
        </el-table-column>
        <el-table-column prop="comment" label="评价内容" min-width="300" show-overflow-tooltip />
        <el-table-column prop="images" label="图片" width="100">
          <template #default="{ row }">
            <el-image
              v-if="row.images && row.images.length > 0"
              :src="row.images[0]"
              :preview-src-list="row.images"
              style="width: 50px; height: 50px; cursor: pointer;"
              fit="cover"
            />
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="评价时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button
              type="danger"
              size="small"
              link
              @click="handleDelete(row)"
            >
              删除
            </el-button>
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
import type { PageParams, PageResponse } from '@/types'
import { formatDateTime } from '@/utils/date'

const loading = ref(false)
const reviewList = ref<any[]>([])
const total = ref(0)

const queryParams = reactive<PageParams & { seatId?: number; rating?: number | '' }>({
  page: 1,
  pageSize: 20,
  seatId: undefined,
  rating: ''
})

// 加载评价列表
const loadReviews = async () => {
  loading.value = true
  try {
    const params: any = { ...queryParams }
    if (params.rating === '' || params.rating === undefined) delete params.rating
    else params.rating = Number(params.rating)
    if (params.seatId === undefined) delete params.seatId

    const response = await adminApi.getReviews(params)
    if (response.code === 200 && response.data) {
      const rawList = response.data.list || []
      // 字段映射：后端 reviewId/content，前端表格使用 id/comment；无 images 时留空
      reviewList.value = rawList.map((r: any) => ({
        ...r,
        id: r.reviewId ?? r.id,
        comment: r.content ?? r.comment,
        images: r.images ?? (r.imageUrls ? (Array.isArray(r.imageUrls) ? r.imageUrls : r.imageUrls.split(',').filter(Boolean)) : [])
      }))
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
  queryParams.seatId = undefined
  queryParams.rating = ''
  handleSearch()
}

// 删除评价
const handleDelete = (row: any) => {
  ElMessageBox.confirm(
    `确定要删除用户 ${row.username} 对座位 ${row.seatNumber} 的评价吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const response = await adminApi.deleteReview(row.id)
      if (response.code === 200) {
        ElMessage.success('删除成功')
        loadReviews()
      }
    } catch (error: any) {
      ElMessage.error(error.message || '删除失败')
    }
  })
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
.review-management-container {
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


