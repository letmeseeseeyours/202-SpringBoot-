<template>
  <div class="admin-dashboard">
    <el-card shadow="never" class="welcome-card">
      <template #header>
        <div class="card-header">
          <span>欢迎，{{ userStore.nickname }}</span>
          <el-tag type="success">管理员</el-tag>
        </div>
      </template>
      <p class="welcome-text">欢迎使用智能自习室管理系统管理后台</p>
    </el-card>

    <el-row :gutter="20" class="statistics-row">
      <!-- 座位统计 -->
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: #409eff;">
              <el-icon :size="32"><Grid /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.seatTotal || 0 }}</div>
              <div class="stat-label">总座位数</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 用户统计 -->
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: #67c23a;">
              <el-icon :size="32"><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.userTotal || 0 }}</div>
              <div class="stat-label">总用户数</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 今日预约 -->
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: #e6a23c;">
              <el-icon :size="32"><Calendar /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.todayReservations || 0 }}</div>
              <div class="stat-label">今日预约</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 空闲座位 -->
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: #f56c6c;">
              <el-icon :size="32"><OfficeBuilding /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.availableSeats || 0 }}</div>
              <div class="stat-label">空闲座位</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 快捷操作 -->
    <el-card shadow="never" class="quick-actions-card">
      <template #header>
        <span>快捷操作</span>
      </template>
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="8" :lg="6">
          <el-button 
            type="primary" 
            size="large" 
            style="width: 100%; margin-bottom: 10px;"
            @click="$router.push('/admin/seats')"
          >
            <el-icon><Grid /></el-icon>
            座位管理
          </el-button>
        </el-col>
        <el-col :xs="24" :sm="12" :md="8" :lg="6">
          <el-button 
            type="success" 
            size="large" 
            style="width: 100%; margin-bottom: 10px;"
            @click="$router.push('/admin/reservations')"
          >
            <el-icon><Calendar /></el-icon>
            预约管理
          </el-button>
        </el-col>
        <el-col :xs="24" :sm="12" :md="8" :lg="6">
          <el-button 
            type="warning" 
            size="large" 
            style="width: 100%; margin-bottom: 10px;"
            @click="$router.push('/admin/users')"
          >
            <el-icon><User /></el-icon>
            用户管理
          </el-button>
        </el-col>
        <el-col :xs="24" :sm="12" :md="8" :lg="6">
          <el-button 
            type="info" 
            size="large" 
            style="width: 100%; margin-bottom: 10px;"
            @click="$router.push('/admin/statistics')"
          >
            <el-icon><DataAnalysis /></el-icon>
            数据统计
          </el-button>
        </el-col>
        <el-col :xs="24" :sm="12" :md="8" :lg="6">
          <el-button 
            size="large" 
            style="width: 100%; margin-bottom: 10px;"
            @click="$router.push('/admin/violations')"
          >
            <el-icon><Warning /></el-icon>
            违规管理
          </el-button>
        </el-col>
        <el-col :xs="24" :sm="12" :md="8" :lg="6">
          <el-button 
            size="large" 
            style="width: 100%; margin-bottom: 10px;"
            @click="$router.push('/admin/reviews')"
          >
            <el-icon><Star /></el-icon>
            评价管理
          </el-button>
        </el-col>
        <el-col :xs="24" :sm="12" :md="8" :lg="6">
          <el-button 
            size="large" 
            style="width: 100%; margin-bottom: 10px;"
            @click="$router.push('/admin/operation-logs')"
          >
            <el-icon><Document /></el-icon>
            操作日志
          </el-button>
        </el-col>
        <el-col :xs="24" :sm="12" :md="8" :lg="6">
          <el-button 
            size="large" 
            style="width: 100%; margin-bottom: 10px;"
            @click="$router.push('/admin/config')"
          >
            <el-icon><Setting /></el-icon>
            配置管理
          </el-button>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import {
  Grid,
  User,
  Calendar,
  OfficeBuilding,
  DataAnalysis,
  Warning,
  Star,
  Document,
  Setting
} from '@element-plus/icons-vue'
import { adminApi } from '@/api/admin'

const userStore = useUserStore()

const statistics = ref({
  seatTotal: 0,
  userTotal: 0,
  todayReservations: 0,
  availableSeats: 0
})

const loadStatistics = async () => {
  try {
    // 获取座位总数
    const seatResponse = await adminApi.getSeats({ page: 1, pageSize: 1 })
    if (seatResponse.code === 200 && seatResponse.data?.total !== undefined) {
      statistics.value.seatTotal = seatResponse.data.total
    }

    // 获取用户总数（需要后端提供统计接口，这里先占位）
    // const userResponse = await adminApi.getUsers({ page: 1, pageSize: 1 })
    // if (userResponse.code === 200 && userResponse.data?.total !== undefined) {
    //   statistics.value.userTotal = userResponse.data.total
    // }

    // 获取今日预约数（需要后端提供统计接口，这里先占位）
    // const reservationResponse = await adminApi.getReservations({ page: 1, pageSize: 1, startDate: new Date().toISOString().split('T')[0] })
    // if (reservationResponse.code === 200 && reservationResponse.data?.total !== undefined) {
    //   statistics.value.todayReservations = reservationResponse.data.total
    // }

    // 获取空闲座位数（需要后端提供统计接口，这里先占位）
    const availableSeatResponse = await adminApi.getSeats({ page: 1, pageSize: 1, status: 0 })
    if (availableSeatResponse.code === 200 && availableSeatResponse.data?.total !== undefined) {
      statistics.value.availableSeats = availableSeatResponse.data.total
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

onMounted(() => {
  loadStatistics()
})
</script>

<style scoped>
.admin-dashboard {
  padding: 20px;
}

.welcome-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 18px;
  font-weight: 600;
}

.welcome-text {
  margin: 0;
  color: #666;
  font-size: 14px;
}

.statistics-row {
  margin-bottom: 20px;
}

.stat-card {
  height: 100%;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 20px;
}

.stat-icon {
  width: 64px;
  height: 64px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  flex-shrink: 0;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 32px;
  font-weight: 600;
  color: #303133;
  line-height: 1;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.quick-actions-card {
  margin-top: 20px;
}

.quick-actions-card :deep(.el-button) {
  height: 50px;
}
</style>

















































