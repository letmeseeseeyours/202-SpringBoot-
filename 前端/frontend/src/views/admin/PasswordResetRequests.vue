<template>
  <div class="password-reset-requests-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>重置密码申请</span>
          <el-button type="primary" size="small" :loading="loading" @click="loadList">刷新</el-button>
        </div>
      </template>
      <p class="tip">用户忘记原密码时在「个人中心」提交的申请将在此显示，可为其重置为默认密码（123456）并标记已处理。</p>
      <el-table :data="list" stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="username" label="申请人" width="120" />
        <el-table-column prop="createTime" label="申请时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="备注" min-width="200">
          <template #default="{ row }">
            {{ row.reason || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" link @click="handleResetAndProcess(row)">
              重置密码并处理
            </el-button>
            <el-button type="info" size="small" link @click="handleDismiss(row)">
              仅标记已处理
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && list.length === 0" description="暂无待处理申请" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminApi } from '@/api/admin'
import { formatDateTime } from '@/utils/date'

const list = ref<any[]>([])
const loading = ref(false)

const loadList = async () => {
  loading.value = true
  try {
    const res = await adminApi.getPasswordResetRequests()
    list.value = (res?.data?.list ?? res?.list ?? []) || []
  } catch (e: any) {
    ElMessage.error(e?.message || '加载失败')
  } finally {
    loading.value = false
  }
}

const handleResetAndProcess = async (row: any) => {
  await ElMessageBox.confirm(
    `确认为用户「${row.username}」重置密码为默认密码（123456）并标记该申请已处理？`,
    '确认操作',
    { type: 'warning' }
  )
  try {
    await adminApi.resetAndProcessPasswordRequest(row.id)
    ElMessage.success('已重置密码并标记已处理')
    loadList()
  } catch (e: any) {
    ElMessage.error(e?.message || '操作失败')
  }
}

const handleDismiss = async (row: any) => {
  await ElMessageBox.confirm('仅标记该申请为已处理，不重置用户密码。确定？', '确认', { type: 'info' })
  try {
    await adminApi.dismissPasswordResetRequest(row.id)
    ElMessage.success('已标记为已处理')
    loadList()
  } catch (e: any) {
    ElMessage.error(e?.message || '操作失败')
  }
}

onMounted(() => {
  loadList()
})
</script>

<style scoped>
.password-reset-requests-container {
  padding: 0;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.tip {
  color: var(--el-text-color-secondary);
  font-size: 13px;
  margin: 0 0 16px 0;
}
</style>
