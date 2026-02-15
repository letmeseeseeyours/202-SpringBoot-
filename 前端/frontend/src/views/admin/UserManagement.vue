<template>
  <div class="user-management-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>用户管理</span>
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
        
        <el-form-item label="角色">
          <el-select v-model="queryParams.role" placeholder="选择角色" clearable style="min-width: 120px">
            <el-option label="全部" value="" />
            <el-option label="普通用户" value="0" />
            <el-option label="管理员" value="1" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="选择状态" clearable style="min-width: 120px">
            <el-option label="全部" value="" />
            <el-option label="正常" value="1" />
            <el-option label="禁用" value="0" />
          </el-select>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 用户列表 -->
      <el-table :data="userList" stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="username" label="用户名" width="150" />
        <el-table-column prop="nickname" label="昵称" width="150" />
        <el-table-column prop="email" label="邮箱" width="200" />
        <el-table-column prop="phone" label="手机号" width="150" />
        <el-table-column prop="role" label="角色" width="100">
          <template #default="{ row }">
            <el-tag v-if="Number(row.role) === 1" type="danger">管理员</el-tag>
            <el-tag v-else type="success">普通用户</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="success">正常</el-tag>
            <el-tag v-else type="danger">禁用</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="violationCount" label="违规次数" width="100" align="center">
          <template #default="{ row }">
            {{ row.violationCount ?? 0 }}
          </template>
        </el-table-column>
        <el-table-column label="黑名单" width="90" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.isBlacklisted === 1 || row.isBlacklisted === true" type="danger" size="small">黑名单</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              size="small"
              link
              @click="handleResetPassword(row)"
            >
              重置密码
            </el-button>
            <el-button
              :type="row.status === 1 ? 'warning' : 'success'"
              size="small"
              link
              @click="handleToggleStatus(row)"
            >
              {{ row.status === 1 ? '禁用' : '启用' }}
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
import type { User, AdminUserQueryParams } from '@/api/admin'
import { formatDateTime } from '@/utils/date'

const loading = ref(false)
const userList = ref<User[]>([])
const total = ref(0)

const queryParams = reactive<AdminUserQueryParams>({
  page: 1,
  pageSize: 20,
  username: '',
  role: '' as any,
  status: '' as any
})

// 加载用户列表
const loadUsers = async () => {
  loading.value = true
  try {
    const params: any = { ...queryParams }
    if (params.role === '' || params.role === undefined) delete params.role
    else params.role = Number(params.role)
    if (params.status === '' || params.status === undefined) delete params.status
    else params.status = Number(params.status)
    if (params.username === '') delete params.username

    const response = await adminApi.getUsers(params)
    if (response.code === 200 && response.data) {
      userList.value = response.data.list || []
      total.value = response.data.total || 0
    }
  } catch (error: any) {
    ElMessage.error(error.message || '加载用户列表失败')
  } finally {
    loading.value = false
  }
}

// 查询
const handleSearch = () => {
  queryParams.page = 1
  loadUsers()
}

// 重置
const handleReset = () => {
  queryParams.username = ''
  queryParams.role = '' as any
  queryParams.status = '' as any
  handleSearch()
}

// 重置密码
const handleResetPassword = (row: User) => {
  ElMessageBox.confirm(
    `确定要重置用户 ${row.username} 的密码吗？重置后密码将变为默认密码。`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const response = await adminApi.resetPassword(row.id!)
      if (response.code === 200) {
        ElMessage.success('密码重置成功，默认密码已发送到用户邮箱')
      }
    } catch (error: any) {
      ElMessage.error(error.message || '重置密码失败')
    }
  })
}

// 切换状态
const handleToggleStatus = (row: User) => {
  const action = row.status === 1 ? '禁用' : '启用'
  ElMessageBox.confirm(
    `确定要${action}用户 ${row.username} 吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const newStatus = row.status === 1 ? 0 : 1
      const response = await adminApi.updateUserStatus(row.id!, newStatus)
      if (response.code === 200) {
        ElMessage.success(`${action}成功`)
        loadUsers()
      }
    } catch (error: any) {
      ElMessage.error(error.message || `${action}失败`)
    }
  })
}

// 分页变化
const handleSizeChange = (size: number) => {
  queryParams.pageSize = size
  queryParams.page = 1
  loadUsers()
}

const handlePageChange = (page: number) => {
  queryParams.page = page
  loadUsers()
}

// 初始化
onMounted(() => {
  loadUsers()
})
</script>

<style scoped>
.user-management-container {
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
