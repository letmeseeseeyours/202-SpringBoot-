<template>
  <div class="statistics-container">
    <!-- 统计概览卡片 -->
    <el-row :gutter="20" class="overview-row">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-value">{{ overview.totalReservations }}</div>
            <div class="stat-label">总预约数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-value">{{ overview.totalUsers }}</div>
            <div class="stat-label">总用户数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-value">{{ overview.totalSeats }}</div>
            <div class="stat-label">总座位数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-value">{{ overview.checkinRate }}%</div>
            <div class="stat-label">签到率</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20">
      <!-- 预约趋势 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>预约趋势</span>
            </div>
          </template>
          <div ref="reservationTrendChart" style="width: 100%; height: 300px;"></div>
        </el-card>
      </el-col>

      <!-- 预约状态分布 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>预约状态分布</span>
            </div>
          </template>
          <div ref="statusDistributionChart" style="width: 100%; height: 300px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <!-- 热门座位 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>热门座位 Top 10</span>
            </div>
          </template>
          <div ref="popularSeatsChart" style="width: 100%; height: 300px;"></div>
        </el-card>
      </el-col>

      <!-- 区域使用率 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>区域使用率</span>
            </div>
          </template>
          <div ref="areaUsageChart" style="width: 100%; height: 300px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <!-- 用户注册趋势 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>用户注册趋势</span>
            </div>
          </template>
          <div ref="userRegistrationChart" style="width: 100%; height: 300px;"></div>
        </el-card>
      </el-col>

      <!-- 违规统计 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>违规统计（按类型）</span>
            </div>
          </template>
          <div ref="violationChart" style="width: 100%; height: 300px;"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import request from '@/api/request'
import type { ApiResponse } from '@/types'

const loading = ref(false)

// 统计概览
const overview = ref({
  totalReservations: 0, // 总预约数（将从预约统计接口获取）
  totalUsers: 0,
  totalSeats: 0,
  checkinRate: 0 // 签到率（将从签到率统计接口获取）
})

// 图表引用
const reservationTrendChart = ref<HTMLDivElement>()
const statusDistributionChart = ref<HTMLDivElement>()
const popularSeatsChart = ref<HTMLDivElement>()
const areaUsageChart = ref<HTMLDivElement>()
const userRegistrationChart = ref<HTMLDivElement>()
const violationChart = ref<HTMLDivElement>()

// 图表实例
let reservationTrendChartInstance: echarts.ECharts | null = null
let statusDistributionChartInstance: echarts.ECharts | null = null
let popularSeatsChartInstance: echarts.ECharts | null = null
let areaUsageChartInstance: echarts.ECharts | null = null
let userRegistrationChartInstance: echarts.ECharts | null = null
let violationChartInstance: echarts.ECharts | null = null

// 加载统计概览
const loadOverview = async () => {
  try {
    // 获取基础统计信息
    const overviewResponse = await request.get<any>('/admin/statistics/overview')
    if (overviewResponse.code === 200 && overviewResponse.data?.statistics) {
      const stats = overviewResponse.data.statistics
      overview.value.totalUsers = stats.totalUsers || 0
      overview.value.totalSeats = stats.totalSeats || 0
      
      // 尝试获取总预约数（从预约统计接口）
      try {
        const reservationResponse = await request.get<any>('/admin/statistics/reservations')
        if (reservationResponse.code === 200 && reservationResponse.data?.statistics) {
          const reservationStats = reservationResponse.data.statistics || []
          overview.value.totalReservations = reservationStats.reduce((sum: number, item: any) => {
            return sum + Number(item.count ?? item.countNum ?? 0)
          }, 0)
        }
      } catch (e) {
        // 如果获取失败，使用今日预约数作为占位
        overview.value.totalReservations = stats.todayReservations || 0
      }
      
      // 尝试获取签到率（后端字段可能为 check_in_rate）
      try {
        const checkinResponse = await request.get<any>('/admin/statistics/check-in-rate')
        if (checkinResponse.code === 200 && checkinResponse.data?.statistics) {
          const checkinStats = checkinResponse.data.statistics || []
          if (checkinStats.length > 0) {
            const totalRate = checkinStats.reduce((sum: number, item: any) => {
              return sum + (item.check_in_rate ?? item.checkinRate ?? item.rate ?? 0)
            }, 0)
            overview.value.checkinRate = Math.round((totalRate / checkinStats.length) * 100) / 100
          }
        }
      } catch (e) {
        // 如果获取失败，保持为0
        overview.value.checkinRate = 0
      }
    }
  } catch (error: any) {
    console.error('加载统计概览失败:', error)
  }
}

// 加载预约趋势数据（使用按日期统计）
const loadReservationTrend = async () => {
  try {
    const response = await request.get<any>('/admin/statistics/reservations')
    if (response.code === 200 && response.data?.statistics && reservationTrendChart.value) {
      const statistics = response.data.statistics || []
      const dates = statistics.map((item: any) => item.date ?? item.dateStr ?? '')
      const counts = statistics.map((item: any) => Number(item.count ?? item.countNum ?? 0))
      
      const option = {
        tooltip: {
          trigger: 'axis'
        },
        xAxis: {
          type: 'category',
          data: dates
        },
        yAxis: {
          type: 'value'
        },
        series: [
          {
            data: counts,
            type: 'line',
            smooth: true,
            areaStyle: {}
          }
        ]
      }
      reservationTrendChartInstance?.setOption(option)
    }
  } catch (error: any) {
    console.error('加载预约趋势失败:', error)
  }
}

// 加载状态分布数据
const loadStatusDistribution = async () => {
  try {
    const response = await request.get<any>('/admin/statistics/status-distribution')
    if (response.code === 200 && response.data?.statistics && statusDistributionChart.value) {
      // 后端返回格式：List<Map<String, Object>>，需要转换为 { name, value } 格式
      const statistics = response.data.statistics || []
      const statusNames: Record<number, string> = {
        0: '正常',
        1: '已取消',
        2: '已完成',
        3: '已过期'
      }
      const data = statistics.map((item: any) => ({
        name: statusNames[item.status] ?? `状态${item.status}`,
        value: Number(item.count ?? item.countNum ?? 0)
      }))
      
      const option = {
        tooltip: {
          trigger: 'item'
        },
        series: [
          {
            type: 'pie',
            radius: '60%',
            data: data,
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.5)'
              }
            }
          }
        ]
      }
      statusDistributionChartInstance?.setOption(option)
    }
  } catch (error: any) {
    console.error('加载状态分布失败:', error)
  }
}

// 加载热门座位数据（后端返回 seat_number, area, seat_id, reservation_count）
const loadPopularSeats = async () => {
  try {
    const response = await request.get<any>('/admin/statistics/popular-seats', { params: { limit: 10 } })
    if (response.code === 200 && response.data?.statistics && popularSeatsChart.value) {
      const statistics = response.data.statistics || []
      const seatNumbers = statistics.map((item: any) => (item.seat_number ?? item.seatNumber ?? `${item.area ?? ''}-${item.seat_id ?? item.seatId ?? ''}`.replace(/^-/, '')) || '未知')
      const counts = statistics.map((item: any) => Number(item.reservation_count ?? item.reservationCount ?? item.count ?? 0))
      
      const option = {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          }
        },
        xAxis: {
          type: 'value'
        },
        yAxis: {
          type: 'category',
          data: seatNumbers
        },
        series: [
          {
            data: counts,
            type: 'bar',
            itemStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
                { offset: 0, color: '#83bff6' },
                { offset: 0.5, color: '#188df0' },
                { offset: 1, color: '#188df0' }
              ])
            }
          }
        ]
      }
      popularSeatsChartInstance?.setOption(option)
    }
  } catch (error: any) {
    console.error('加载热门座位失败:', error)
  }
}

// 加载区域使用数据（后端返回 area, reservation_count, user_count，无 usageRate）
const loadAreaUsage = async () => {
  try {
    const response = await request.get<any>('/admin/statistics/area-usage')
    if (response.code === 200 && response.data?.statistics && areaUsageChart.value) {
      const statistics = response.data.statistics || []
      const data = statistics.map((item: any) => ({
        value: Number(item.reservation_count ?? item.reservationCount ?? item.usageRate ?? 0),
        name: item.area ?? '未知区域'
      }))
      const option = {
        tooltip: { trigger: 'item' },
        series: [
          {
            type: 'pie',
            radius: ['40%', '70%'],
            avoidLabelOverlap: false,
            itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
            label: { show: true, formatter: '{b}: {c}（预约数）' },
            data
          }
        ]
      }
      areaUsageChartInstance?.setOption(option)
    }
  } catch (error: any) {
    console.error('加载区域使用失败:', error)
  }
}

// 加载用户注册趋势（后端返回 date + count，键可能为 snake_case）
const loadUserRegistrationTrend = async () => {
  try {
    const response = await request.get<any>('/admin/statistics/user-registration')
    if (response.code === 200 && response.data?.statistics && userRegistrationChart.value) {
      const statistics = response.data.statistics || []
      const dates = statistics.map((item: any) => item.date ?? item.dateStr ?? '')
      const counts = statistics.map((item: any) => Number(item.count ?? item.countNum ?? 0))
      const option = {
        tooltip: { trigger: 'axis' },
        xAxis: { type: 'category', data: dates },
        yAxis: { type: 'value' },
        series: [{ data: counts, type: 'line', smooth: true, areaStyle: { opacity: 0.3 } }]
      }
      userRegistrationChartInstance?.setOption(option)
    }
  } catch (error: any) {
    console.error('加载用户注册趋势失败:', error)
  }
}

// 加载违规统计（后端返回 violation_type + count + total_score，键可能为 snake_case）
const loadViolationStatistics = async () => {
  try {
    const response = await request.get<any>('/admin/statistics/violation')
    if (response.code === 200 && response.data?.statistics && violationChart.value) {
      const statistics = response.data.statistics || []
      const typeNames: Record<number, string> = { 1: '未签到', 2: '超时占用', 3: '其他' }
      const typeKey = (item: any) => item.violation_type ?? item.violationType
      const data = statistics.map((item: any) => ({
        name: typeNames[typeKey(item)] ?? `类型${typeKey(item)}`,
        value: Number(item.count ?? item.countNum ?? 0)
      }))
      const option = {
        tooltip: { trigger: 'item' },
        series: [{ type: 'pie', radius: '60%', data }]
      }
      violationChartInstance?.setOption(option)
    }
  } catch (error: any) {
    console.error('加载违规统计失败:', error)
  }
}

// 初始化图表
const initCharts = async () => {
  await nextTick()
  
  if (reservationTrendChart.value) {
    reservationTrendChartInstance = echarts.init(reservationTrendChart.value)
  }
  if (statusDistributionChart.value) {
    statusDistributionChartInstance = echarts.init(statusDistributionChart.value)
  }
  if (popularSeatsChart.value) {
    popularSeatsChartInstance = echarts.init(popularSeatsChart.value)
  }
  if (areaUsageChart.value) {
    areaUsageChartInstance = echarts.init(areaUsageChart.value)
  }
  if (userRegistrationChart.value) {
    userRegistrationChartInstance = echarts.init(userRegistrationChart.value)
  }
  if (violationChart.value) {
    violationChartInstance = echarts.init(violationChart.value)
  }

  // 加载数据
  loadReservationTrend()
  loadStatusDistribution()
  loadPopularSeats()
  loadAreaUsage()
  loadUserRegistrationTrend()
  loadViolationStatistics()
}

// 窗口大小变化时调整图表
const handleResize = () => {
  reservationTrendChartInstance?.resize()
  statusDistributionChartInstance?.resize()
  popularSeatsChartInstance?.resize()
  areaUsageChartInstance?.resize()
  userRegistrationChartInstance?.resize()
  violationChartInstance?.resize()
}

// 初始化
onMounted(() => {
  loadOverview()
  initCharts()
  window.addEventListener('resize', handleResize)
})

// 清理
onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  reservationTrendChartInstance?.dispose()
  statusDistributionChartInstance?.dispose()
  popularSeatsChartInstance?.dispose()
  areaUsageChartInstance?.dispose()
  userRegistrationChartInstance?.dispose()
  violationChartInstance?.dispose()
})
</script>

<style scoped>
.statistics-container {
  max-width: 1400px;
  margin: 0 auto;
}

.overview-row {
  margin-bottom: 20px;
}

.stat-card {
  text-align: center;
}

.stat-item {
  padding: 20px 0;
}

.stat-value {
  font-size: 32px;
  font-weight: 600;
  color: #409eff;
  margin-bottom: 10px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.card-header {
  font-weight: 600;
  font-size: 16px;
}
</style>
