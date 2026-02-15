<template>
  <div class="violation-management-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>违规管理</span>
        </div>
      </template>

      <el-tabs v-model="activeTab" @tab-change="onTabChange">
        <!-- 违规记录 -->
        <el-tab-pane label="违规记录" name="violation">
      <!-- 筛选条件 -->
      <el-form :model="queryParams" :inline="true" class="filter-form">
        <el-form-item label="用户ID">
          <el-input
            v-model="queryParams.userId"
            placeholder="请输入用户ID"
            clearable
            type="number"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        
        <el-form-item label="违规类型">
          <el-select v-model="queryParams.type" placeholder="选择类型" clearable style="min-width: 120px">
            <el-option label="全部" value="" />
            <el-option label="未签到" value="1" />
            <el-option label="超时占用" value="2" />
            <el-option label="其他" value="3" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="处理状态">
          <el-select v-model="queryParams.status" placeholder="选择状态" clearable style="min-width: 120px">
            <el-option label="全部" value="" />
            <el-option label="待处理" value="0" />
            <el-option label="已处理" value="1" />
          </el-select>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 违规列表 -->
      <el-table :data="violationList" stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="seatNumber" label="座位号" width="120" />
        <el-table-column prop="type" label="违规类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.type)" size="small">
              {{ getTypeLabel(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="违规描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" label="处理状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 0" type="warning" size="small">待处理</el-tag>
            <el-tag v-else type="success" size="small">已处理</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="违规时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="handleTime" label="处理时间" width="180">
          <template #default="{ row }">
            {{ row.handleTime ? formatDateTime(row.handleTime) : '-' }}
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
        </el-tab-pane>

        <!-- 黑名单列表 -->
        <el-tab-pane label="黑名单列表" name="blacklist">
      <el-table :data="blacklistList" stripe style="width: 100%" v-loading="blacklistLoading">
        <el-table-column prop="userId" label="用户ID" width="100" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="violationCount" label="违规次数" width="100" />
        <el-table-column prop="totalScore" label="累计扣分" width="100" />
        <el-table-column prop="blacklistReason" label="黑名单原因" min-width="200" show-overflow-tooltip />
        <el-table-column prop="blacklistTime" label="加入黑名单时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.blacklistTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleClearBlacklist(row)">解除黑名单</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="blacklistParams.page"
          v-model:page-size="blacklistParams.pageSize"
          :total="blacklistTotal"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleBlacklistSizeChange"
          @current-change="handleBlacklistPageChange"
        />
      </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminApi } from '@/api/admin'
import type { PageParams } from '@/types'
import { formatDateTime } from '@/utils/date'

const activeTab = ref<'violation' | 'blacklist'>('violation')
const loading = ref(false)
const violationList = ref<any[]>([])
const total = ref(0)

const blacklistLoading = ref(false)
const blacklistList = ref<any[]>([])
const blacklistTotal = ref(0)
const blacklistParams = reactive({ page: 1, pageSize: 20 })

const queryParams = reactive<PageParams & { userId?: number; type?: number | ''; status?: number | '' }>({
  page: 1,
  pageSize: 20,
  userId: undefined,
  type: '',
  status: ''
})

function onTabChange(name: string) {
  if (name === 'blacklist') loadBlacklist()
}

// 获取违规类型标签
const getTypeLabel = (type: number): string => {
  const typeMap: Record<number, string> = {
    1: '未签到',
    2: '超时占用',
    3: '其他'
  }
  return typeMap[type] || '未知'
}

// 获取违规类型标签颜色
const getTypeTagType = (type: number): string => {
  const typeMap: Record<number, string> = {
    1: 'warning',
    2: 'danger',
    3: 'info'
  }
  // Element Plus 不接受空字符串，这里默认用 'info'
  return typeMap[type] || 'info'
}

// 加载违规列表
const loadViolations = async () => {
  loading.value = true
  try {
    const params: any = { ...queryParams }
    if (params.type === '' || params.type === undefined) delete params.type
    else params.type = Number(params.type)
    if (params.status === '' || params.status === undefined) delete params.status
    else params.status = Number(params.status)
    if (params.userId === undefined) delete params.userId

    const response = await adminApi.getViolations(params)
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
  queryParams.userId = undefined
  queryParams.type = ''
  queryParams.status = ''
  handleSearch()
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

// 黑名单列表
const loadBlacklist = async () => {
  blacklistLoading.value = true
  try {
    const res = await adminApi.getBlacklist({
      page: blacklistParams.page,
      pageSize: blacklistParams.pageSize
    })
    if (res.code === 200 && res.data) {
      blacklistList.value = res.data.list || []
      blacklistTotal.value = res.data.total || 0
    }
  } catch (e: any) {
    ElMessage.error(e.message || '加载黑名单失败')
  } finally {
    blacklistLoading.value = false
  }
}

const handleBlacklistSizeChange = (size: number) => {
  blacklistParams.pageSize = size
  blacklistParams.page = 1
  loadBlacklist()
}

const handleBlacklistPageChange = (page: number) => {
  blacklistParams.page = page
  loadBlacklist()
}

const handleClearBlacklist = async (row: any) => {
  const userId = row.userId ?? row.user_id
  if (userId == null) {
    ElMessage.error('用户ID无效')
    return
  }
  try {
    await ElMessageBox.confirm('确定解除该用户的黑名单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await adminApi.clearBlacklist(Number(userId))
    if (res.code === 200) {
      ElMessage.success('已解除黑名单')
      loadBlacklist()
    } else {
      ElMessage.error(res.msg || '解除失败')
    }
  } catch (e: any) {
    if (e !== 'cancel') ElMessage.error(e.message || '操作失败')
  }
}

// 初始化
onMounted(() => {
  loadViolations()
})
</script>

<style scoped>
.violation-management-container {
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


