<template>
  <div class="my-violation-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的违规记录</span>
        </div>
      </template>

      <!-- 违规统计 -->
      <el-row :gutter="20" class="summary-section" v-if="summary">
        <el-col :span="8">
          <el-statistic title="累计扣分" :value="summary.totalScore">
            <template #suffix>
              <span style="color: #f56c6c;">分</span>
            </template>
          </el-statistic>
        </el-col>
        <el-col :span="8">
          <el-statistic title="违规次数" :value="summary.violationCount">
            <template #suffix>
              <span style="color: #e6a23c;">次</span>
            </template>
          </el-statistic>
        </el-col>
        <el-col :span="8">
          <div class="statistic-block">
            <div class="statistic-title">黑名单状态</div>
            <div class="statistic-content">
              <el-tag v-if="summary.isBlacklisted === 1" type="danger" size="large">已被加入黑名单</el-tag>
              <el-tag v-else type="success" size="large">正常</el-tag>
            </div>
          </div>
        </el-col>
      </el-row>

      <!-- 筛选条件 -->
      <el-form :model="queryParams" :inline="true" class="filter-form">
        <el-form-item label="违规类型">
          <el-select
            v-model="queryParams.violationType"
            placeholder="选择类型"
            clearable
            style="width: 140px"
          >
            <el-option
              v-for="item in violationTypeOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 违规列表 -->
      <el-table :data="violationList" stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="violationId" label="ID" width="80" />
        <el-table-column prop="seatNumber" label="座位号" width="120" />
        <el-table-column prop="violationType" label="违规类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.violationType)" size="small">
              {{ getTypeLabel(row.violationType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="score" label="扣分" width="80">
          <template #default="{ row }">
            <span style="color: #f56c6c;">-{{ row.score }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="违规描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="createTime" label="违规时间" width="180">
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
import { violationApi } from '@/api/violation'
import type { ViolationRecord, ViolationSummary, PageParams, PageResponse } from '@/api/violation'
import { formatDateTime } from '@/utils/date'

const loading = ref(false)
const violationList = ref<ViolationRecord[]>([])
const total = ref(0)
const summary = ref<ViolationSummary | null>(null)

const queryParams = reactive<PageParams & { violationType?: string }>({
  page: 1,
  pageSize: 10,
  violationType: 'all'
})

// 违规类型下拉选项（全部用 value='all' 避免空串导致选项不显示）
const violationTypeOptions = [
  { label: '全部', value: 'all' },
  { label: '未签到', value: '1' },
  { label: '频繁取消', value: '2' },
  { label: '恶意占用', value: '3' },
  { label: '其他', value: '4' }
]

// 获取违规类型标签
const getTypeLabel = (type: number): string => {
  const typeMap: Record<number, string> = {
    1: '未签到',
    2: '频繁取消',
    3: '恶意占用',
    4: '其他'
  }
  return typeMap[type] || '未知'
}

// 获取违规类型标签颜色
const getTypeTagType = (type: number): string => {
  const typeMap: Record<number, string> = {
    1: 'warning',
    2: 'danger',
    3: 'danger',
    4: 'info'
  }
  return typeMap[type] || ''
}

// 加载违规统计
const loadSummary = async () => {
  try {
    const response = await violationApi.getMyViolationSummary()
    if (response.code === 200 && response.data) {
      summary.value = response.data.summary || response.data
    }
  } catch (error: any) {
    console.error('加载违规统计失败:', error)
  }
}

// 加载违规列表
const loadViolations = async () => {
  loading.value = true
  try {
    const params: Record<string, unknown> = {
      ...queryParams
    }
    // 违规类型：'all' 或空表示不筛选，其它转为数字传给后端
    if (params.violationType === 'all' || params.violationType === '' || params.violationType === undefined) {
      delete params.violationType
    } else {
      params.violationType = Number(params.violationType)
    }
    // 移除其它空值
    Object.keys(params).forEach(key => {
      if (params[key] === '' || params[key] === undefined) {
        delete params[key]
      }
    })

    const response = await violationApi.getMyViolations(params as Parameters<typeof violationApi.getMyViolations>[0])
    if (response.code === 200 && response.data) {
      violationList.value = response.data.list || []
      total.value = response.data.total || 0
    }
  } catch (error: any) {
    ElMessage.error(error.message || '加载违规列表失败')
  } finally {
    loading.value = false
  }
}

// 查询
const handleSearch = () => {
  queryParams.page = 1
  loadViolations()
}

// 重置
const handleReset = () => {
  queryParams.violationType = 'all'
  queryParams.page = 1
  loadViolations()
}

// 分页变化
const handleSizeChange = (size: number) => {
  queryParams.pageSize = size
  queryParams.page = 1
  loadViolations()
}

const handlePageChange = (page: number) => {
  queryParams.page = page
  loadViolations()
}

// 初始化
onMounted(() => {
  loadSummary()
  loadViolations()
})
</script>

<style scoped>
.my-violation-container {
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

.summary-section {
  margin-bottom: 20px;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 4px;
}

/* 黑名单状态块：与 el-statistic 同高同风格，不显示无意义数字 */
.statistic-block {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.statistic-title {
  font-size: 14px;
  color: var(--el-text-color-secondary);
  line-height: 1.5;
}
.statistic-content {
  font-size: 24px;
  font-weight: 600;
  line-height: 1.2;
}
.statistic-content .el-tag {
  font-size: 16px;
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
