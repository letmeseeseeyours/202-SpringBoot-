<template>
  <div class="seat-list-container">
    <el-card class="filter-card">
      <template #header>
        <div class="card-header">
          <span>座位查询</span>
        </div>
      </template>
      
      <el-form :inline="true" class="filter-form">
        <el-form-item label="预约日期">
          <el-date-picker
            v-model="queryParams.date"
            type="date"
            placeholder="选择预约日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            :disabled-date="disablePastDates"
            @change="handleDateChange"
          />
        </el-form-item>
        
        <el-form-item label="区域">
          <el-select v-model="filterArea" placeholder="选择区域" style="width: 120px">
            <el-option
              v-for="opt in areaOptions"
              :key="opt.value"
              :label="opt.label"
              :value="opt.value"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="楼层">
          <el-select v-model="filterFloor" placeholder="选择楼层" style="width: 120px">
            <el-option
              v-for="opt in floorOptions"
              :key="opt.value"
              :label="opt.label"
              :value="opt.value"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="座位状态">
          <el-select v-model="filterStatus" placeholder="选择状态" style="width: 120px">
            <el-option
              v-for="opt in statusOptions"
              :key="opt.value"
              :label="opt.label"
              :value="opt.value"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="座位类型">
          <el-select v-model="filterType" placeholder="选择类型" style="width: 120px">
            <el-option
              v-for="opt in typeOptions"
              :key="opt.value"
              :label="opt.label"
              :value="opt.value"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="时间段">
          <el-time-picker
            :key="timeRangeKey"
            v-model="timeRange"
            is-range
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            format="HH:mm"
            value-format="HH:mm:ss"
            @change="handleTimeRangeChange"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 个性化预约时段推荐（座位查询与座位列表之间，可关闭） -->
    <div v-if="recommendation && !recommendationClosed" class="recommendation-bar">
      <el-alert
        type="info"
        :closable="true"
        show-icon
        class="recommendation-alert"
        @close="recommendationClosed = true"
      >
        <template #default>
          <div class="recommendation-content">
            <span class="recommendation-text">{{ recommendation.message }}</span>
            <el-button
              v-if="recommendation.slot && !recommendation.full"
              type="primary"
              size="default"
              class="recommendation-btn"
              @click="applyRecommendation"
            >
              一键选择
            </el-button>
          </div>
        </template>
      </el-alert>
    </div>

    <el-card class="seat-card">
      <template #header>
        <div class="card-header">
          <span>座位列表</span>
          <div class="header-actions">
            <el-radio-group v-model="viewMode" size="small">
              <el-radio-button label="grid">
                <el-icon><Grid /></el-icon> 网格
              </el-radio-button>
              <el-radio-button label="list">
                <el-icon><List /></el-icon> 列表
              </el-radio-button>
            </el-radio-group>
          </div>
        </div>
      </template>

      <!-- 座位状态说明 -->
      <div class="seat-legend">
        <div class="legend-item">
          <div class="legend-color seat-free"></div>
          <span>空闲</span>
        </div>
        <div class="legend-item">
          <div class="legend-color seat-occupied"></div>
          <span>已预约</span>
        </div>
        <div class="legend-item">
          <div class="legend-color seat-maintenance"></div>
          <span>维护中</span>
        </div>
        <div class="legend-item">
          <div class="legend-color seat-selected"></div>
          <span>已选择</span>
        </div>
        <div class="legend-item" v-if="queryParams.area">
          <el-tag
            :type="wsStatus === WebSocketStatus.CONNECTED ? 'success' : 'info'"
            size="small"
          >
            <el-icon style="margin-right: 4px;">
              <Connection v-if="wsStatus === WebSocketStatus.CONNECTED" />
              <Close v-else />
            </el-icon>
            {{ wsStatus === WebSocketStatus.CONNECTED ? '实时更新已连接' : '实时更新未连接' }}
          </el-tag>
        </div>
      </div>

      <!-- 加载状态 -->
      <div v-if="loading" class="loading-container">
        <el-skeleton :rows="5" animated />
      </div>

      <!-- 座位网格视图 -->
      <div v-else-if="viewMode === 'grid'" class="seat-grid">
        <div
          v-for="seat in seatList"
          :key="seat.seatId ?? seat.id"
          class="seat-item"
          :class="{
            'seat-free': seat.status === 0,
            'seat-occupied': seat.status === 1,
            'seat-maintenance': seat.status === 2,
            'seat-selected': (selectedSeat?.seatId ?? selectedSeat?.id) === (seat.seatId ?? seat.id)
          }"
          @click="handleSelectSeat(seat)"
        >
          <div class="seat-number">{{ seat.seatNumber }}</div>
          <div class="seat-info">
            <div class="seat-meta">
              <div class="seat-area">{{ seat.area }}</div>
              <div class="seat-type">{{ seat.description || getSeatTypeLabel(seat.seatType) }}</div>
            </div>
            <div class="seat-status">
              <el-tag v-if="seat.status === 0" type="success" size="small">空闲</el-tag>
              <el-tag v-else-if="seat.status === 1" type="danger" size="small">已预约</el-tag>
              <el-tag v-else-if="seat.status === 2" type="info" size="small">维护中</el-tag>
            </div>
          </div>
        </div>
      </div>

      <!-- 座位列表视图 -->
      <el-table v-else :data="seatList" stripe style="width: 100%">
        <el-table-column prop="seatNumber" label="座位号" width="120" />
        <el-table-column prop="area" label="区域" width="150" />
        <el-table-column prop="floor" label="楼层" width="100">
          <template #default="{ row }">
            {{ row.floor }}楼
          </template>
        </el-table-column>
        <el-table-column label="类型" width="120">
          <template #default="{ row }">
            {{ row.description || getSeatTypeLabel(row.seatType) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 0" type="success" size="small">空闲</el-tag>
            <el-tag v-else-if="row.status === 1" type="danger" size="small">已预约</el-tag>
            <el-tag v-else-if="row.status === 2" type="info" size="small">维护中</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button
              type="primary"
              size="small"
              :disabled="row.status !== 0"
              @click="handleSelectSeat(row)"
            >
              选择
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

    <!-- 预约对话框 -->
    <el-dialog
      v-model="reservationDialogVisible"
      title="预约座位"
      width="500px"
      @close="handleCloseDialog"
    >
      <el-form
        ref="reservationFormRef"
        :model="reservationForm"
        :rules="reservationRules"
        label-width="100px"
      >
        <el-form-item label="座位号">
          <el-input v-model="reservationForm.seatNumber" disabled />
        </el-form-item>
        <el-form-item label="区域">
          <el-input v-model="reservationForm.area" disabled />
        </el-form-item>
        <el-form-item label="预约日期" prop="date">
          <el-date-picker
            v-model="reservationForm.date"
            type="date"
            placeholder="选择预约日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            :disabled-date="disablePastDates"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="预约时段" prop="timeSlot">
          <el-select v-model="reservationForm.timeSlot" placeholder="选择时段" style="width: 100%">
            <el-option
              v-for="slot in timeSlots"
              :key="slot.value"
              :label="slot.label"
              :value="slot.value"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleCloseDialog">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmitReservation">
          提交预约
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted, computed, watch, nextTick } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Grid, List, Connection, Close } from '@element-plus/icons-vue'
import { seatApi } from '@/api/seat'
import { reservationApi, type SlotRecommendation } from '@/api/reservation'
import type { SeatQueryParams } from '@/api/seat'
import type { Seat } from '@/types'
import type { ReservationSubmitParams } from '@/api/reservation'
import { formatDate, getTimeSlots, disablePastDates } from '@/utils/date'
import { createWebSocket, WebSocketStatus } from '@/utils/websocket'
import type { WebSocketMessage } from '@/types'

const loading = ref(false)
const submitting = ref(false)
const viewMode = ref<'grid' | 'list'>('grid')
const seatList = ref<Seat[]>([])
const total = ref(0)
const selectedSeat = ref<Seat | null>(null)
const reservationDialogVisible = ref(false)
const timeRange = ref<[string, string] | null>(null)
const wsClient = ref<ReturnType<typeof createWebSocket> | null>(null)
const wsStatus = ref<WebSocketStatus>(WebSocketStatus.DISCONNECTED)
const recommendation = ref<SlotRecommendation | null>(null)
const recommendationClosed = ref(false)
// 用于在「一键选择」后强制时间段选择器重新挂载，确保显示推荐时段（避免仅程序赋值时组件不刷新的问题）
const timeRangeKey = ref(0)

const queryParams = reactive<SeatQueryParams>({
  page: 1,
  pageSize: 20,
  date: '',
  area: '',
  status: undefined,
  type: '',
  floor: undefined,
  startTime: '',
  endTime: ''
})

// 选项列表：用 'all' 表示「全部」，避免空字符串导致 Select 不显示选中文案
const areaOptions = [
  { label: '全部', value: 'all' },
  { label: '东区', value: '东区' },
  { label: '西区', value: '西区' }
]
const floorOptions = [
  { label: '全部', value: 'all' },
  { label: '一楼', value: '1' },
  { label: '二楼', value: '2' },
  { label: '三楼', value: '3' }
]
const statusOptions = [
  { label: '全部', value: 'all' },
  { label: '空闲', value: '0' },
  { label: '已预约', value: '1' },
  { label: '维护中', value: '2' }
]
// 与数据库 seat_type 一致：0-普通座位，1-带电源座位，2-静音区座位
const typeOptions = [
  { label: '全部', value: 'all' },
  { label: '普通座位', value: '普通座位' },
  { label: '带电源座位', value: '带电源座位' },
  { label: '静音区座位', value: '静音区座位' }
]

const filterArea = ref<string>('all')
const filterFloor = ref<string>('all')
const filterStatus = ref<string>('all')
const filterType = ref<string>('all')

// 与数据库 seat_type 一致，用于列表无 description 时显示类型
function getSeatTypeLabel(seatType: number | undefined): string {
  if (seatType === undefined || seatType === null) return '-'
  const map: Record<number, string> = { 0: '普通座位', 1: '带电源座位', 2: '静音区座位' }
  return map[seatType] ?? '-'
}

const reservationFormRef = ref<FormInstance>()
const reservationForm = reactive<ReservationSubmitParams & { seatNumber: string; area: string; timeSlot: string }>({
  seatId: 0,
  seatNumber: '',
  area: '',
  date: queryParams.date || formatDate(new Date()),
  timeSlot: '',
  startTime: '',
  endTime: ''
})

const timeSlots = [
  { label: '08:00-12:00', value: '08:00-12:00' },
  { label: '14:00-18:00', value: '14:00-18:00' },
  { label: '19:00-22:00', value: '19:00-22:00' }
]

const reservationRules: FormRules = {
  date: [
    { required: true, message: '请选择预约日期', trigger: 'change' }
  ],
  timeSlot: [
    { required: true, message: '请选择预约时段', trigger: 'change' }
  ]
}

// 处理日期变化
const handleDateChange = (date: string) => {
  queryParams.date = date
  if (date) {
    loadSeats()
  }
}

// 处理时间范围变化
const handleTimeRangeChange = (range: [string, string] | null) => {
  if (range) {
    queryParams.startTime = range[0]
    queryParams.endTime = range[1]
  } else {
    queryParams.startTime = ''
    queryParams.endTime = ''
  }
}

// 加载座位列表（从筛选框同步到 queryParams 再请求）
const loadSeats = async () => {
  if (!queryParams.date) {
    ElMessage.warning('请先选择预约日期')
    return
  }
  queryParams.area = filterArea.value === 'all' ? '' : filterArea.value
  queryParams.floor = (filterFloor.value === 'all' || filterFloor.value === '') ? undefined : Number(filterFloor.value)
  queryParams.status = (filterStatus.value === 'all' || filterStatus.value === '') ? undefined : Number(filterStatus.value)
  queryParams.type = filterType.value === 'all' ? '' : filterType.value

  loading.value = true
  try {
    const params: Record<string, unknown> = {
      ...queryParams,
      date: queryParams.date
    }
    // 后端要求 startTime/endTime 为 yyyy-MM-dd HH:mm:ss，将日期与时间拼接
    if (queryParams.date && queryParams.startTime) {
      params.startTime = `${queryParams.date} ${queryParams.startTime}`
    }
    if (queryParams.date && queryParams.endTime) {
      params.endTime = `${queryParams.date} ${queryParams.endTime}`
    }
    // 与数据库 seat_type 一致：0-普通座位，1-带电源座位，2-静音区座位
    if (queryParams.type === '普通座位') params.seatType = 0
    else if (queryParams.type === '带电源座位') params.seatType = 1
    else if (queryParams.type === '静音区座位') params.seatType = 2
    if (params.type !== undefined) delete params.type

    // 清理空值
    Object.keys(params).forEach(key => {
      const v = params[key]
      if (v === '' || v === undefined) delete params[key]
    })

    const response = await seatApi.getSeats(params as SeatQueryParams)
    if (response.code === 200 && response.data) {
      seatList.value = response.data.list || []
      total.value = response.data.total || 0
    }
  } catch (error: any) {
    ElMessage.error(error.message || '加载座位列表失败')
  } finally {
    loading.value = false
  }
}

// 查询
const handleSearch = () => {
  queryParams.page = 1
  loadSeats()
}

// 加载时段推荐（首页进入时触发一次）
const loadRecommendation = async () => {
  const date = queryParams.date || formatDate(new Date())
  if (!date) return
  try {
    const res = await reservationApi.getSlotRecommendation(date)
    if (res?.code === 200 && res?.data?.recommendation) {
      recommendation.value = res.data.recommendation
    } else {
      recommendation.value = { type: 'global', message: '推荐服务暂时不可用，请手动选择时段' }
    }
  } catch {
    recommendation.value = { type: 'global', message: '推荐服务暂时不可用，请手动选择时段' }
  }
}

// 将推荐时段时间统一为 el-time-picker 的 value-format：HH:mm:ss（如 "08:00" -> "08:00:00"）
function toTimeValue(t: string): string {
  if (!t || typeof t !== 'string') return ''
  const s = t.trim()
  if (s.length === 5 && s.indexOf(':') === 2) return s + ':00' // "08:00" -> "08:00:00"
  return s
}

// 一键选择推荐时段：第一步填满时间段筛选框（timeRange），第二步同步到 queryParams 并触发查询（与点击「查询」等价，即 handleSearch）
const applyRecommendation = () => {
  const slot = recommendation.value?.slot
  if (!slot?.startTime || !slot?.endTime) return
  const start = toTimeValue(slot.startTime)
  const end = toTimeValue(slot.endTime)
  if (!start || !end) return
  // 第一步：赋值给时间段筛选框的 v-model（timeRange），用户可见
  timeRange.value = [start, end]
  // 同步到查询参数，与 handleTimeRangeChange 逻辑一致
  queryParams.startTime = start
  queryParams.endTime = end
  // 通过改变 key 强制 el-time-picker 重新挂载，确保筛选框显示推荐时段（程序赋值时组件有时不刷新）
  timeRangeKey.value += 1
  // 第二步：在 nextTick 后执行查询（与点击「查询」按钮调用的 handleSearch 一致），刷新该时段可预约座位列表
  nextTick(() => {
    handleSearch()
  })
}

// 重置
const handleReset = () => {
  filterArea.value = 'all'
  filterFloor.value = 'all'
  filterStatus.value = 'all'
  filterType.value = 'all'
  queryParams.area = ''
  queryParams.status = undefined
  queryParams.type = ''
  queryParams.floor = undefined
  queryParams.startTime = ''
  queryParams.endTime = ''
  timeRange.value = null
  handleSearch()
}

// 选择座位
const handleSelectSeat = (seat: Seat) => {
  if (seat.status !== 0) {
    ElMessage.warning('该座位不可预约')
    return
  }

  selectedSeat.value = seat
  reservationForm.seatId = seat.seatId ?? seat.id!
  reservationForm.seatNumber = seat.seatNumber
  reservationForm.area = seat.area
  reservationForm.date = queryParams.date || formatDate(new Date())
  reservationForm.timeSlot = ''
  reservationDialogVisible.value = true
}

// 关闭对话框
const handleCloseDialog = () => {
  reservationDialogVisible.value = false
  selectedSeat.value = null
  reservationFormRef.value?.resetFields()
}

// 提交预约
const handleSubmitReservation = async () => {
  if (!reservationFormRef.value) return

  await reservationFormRef.value.validate(async (valid) => {
    if (!valid) return

    // 解析时间段
    const timeSlotMap: Record<string, { start: string; end: string }> = {
      '08:00-12:00': { start: '08:00:00', end: '12:00:00' },
      '14:00-18:00': { start: '14:00:00', end: '18:00:00' },
      '19:00-22:00': { start: '19:00:00', end: '22:00:00' }
    }

    const timeSlot = timeSlotMap[reservationForm.timeSlot]
    if (!timeSlot) {
      ElMessage.error('请选择有效的预约时段')
      return
    }

    submitting.value = true
    try {
      const params: ReservationSubmitParams = {
        seatId: reservationForm.seatId,
        date: reservationForm.date,
        startTime: `${reservationForm.date} ${timeSlot.start}`,
        endTime: `${reservationForm.date} ${timeSlot.end}`
      }

      const response = await reservationApi.submitReservation(params)
      if (response.code === 200) {
        ElMessage.success('预约成功！')
        handleCloseDialog()
        loadSeats() // 重新加载座位列表
      }
    } catch (error: any) {
      // 4xx/5xx 时 request 拦截器已弹过后端文案（如「您在该时段已有预约」），此处不再重复，避免再弹英文 "Request failed with status code 400"
      if (!error?.response) {
        ElMessage.error(error?.message || '预约失败，请重试')
      }
    } finally {
      submitting.value = false
    }
  })
}

// 分页变化
const handleSizeChange = (size: number) => {
  queryParams.pageSize = size
  queryParams.page = 1
  loadSeats()
}

const handlePageChange = (page: number) => {
  queryParams.page = page
  loadSeats()
}

// 初始化 WebSocket 连接
const initWebSocket = () => {
  // 如果没有选择区域，不连接 WebSocket
  if (!queryParams.area) {
    return
  }

  // 断开旧连接
  if (wsClient.value) {
    wsClient.value.disconnect()
    wsClient.value = null
  }

  // 创建新连接
  wsClient.value = createWebSocket({
    areaId: queryParams.area,
    autoReconnect: true,
    reconnectInterval: 3000,
    maxReconnectAttempts: 5,
    onOpen: () => {
      wsStatus.value = WebSocketStatus.CONNECTED
      console.log('WebSocket 已连接，区域:', queryParams.area)
    },
    onClose: () => {
      wsStatus.value = WebSocketStatus.DISCONNECTED
      console.log('WebSocket 已断开')
    },
    onError: (error) => {
      wsStatus.value = WebSocketStatus.ERROR
      console.error('WebSocket 错误:', error)
    },
    onMessage: (message: WebSocketMessage) => {
      handleWebSocketMessage(message)
    }
  })

  wsClient.value.connect()
}

// 处理 WebSocket 消息
const handleWebSocketMessage = (message: WebSocketMessage) => {
  // 更新对应座位的状态
  const seat = seatList.value.find((s: Seat) => (s.seatId ?? s.id) === message.seatId)
  if (seat) {
    seat.status = message.status
    console.log(`座位 ${seat.seatNumber} 状态更新为:`, message.status, message.message)
    
    // 如果当前选中的座位状态变化，给出提示
    if ((selectedSeat.value?.seatId ?? selectedSeat.value?.id) === message.seatId && message.status !== 0) {
      ElMessage.warning(`座位 ${seat.seatNumber} 状态已变化`)
    }
  }
}

// 监听区域变化，重新连接 WebSocket
watch(() => queryParams.area, (newArea) => {
  if (newArea) {
    initWebSocket()
  } else {
    // 断开连接
    if (wsClient.value) {
      wsClient.value.disconnect()
      wsClient.value = null
      wsStatus.value = WebSocketStatus.DISCONNECTED
    }
  }
})

// 初始化
onMounted(() => {
  // 默认选择今天
  queryParams.date = formatDate(new Date())
  loadSeats()
  loadRecommendation()

  // 如果已选择区域，初始化 WebSocket
  if (queryParams.area) {
    initWebSocket()
  }
})

// 组件卸载时断开 WebSocket
onUnmounted(() => {
  if (wsClient.value) {
    wsClient.value.disconnect()
    wsClient.value = null
  }
})
</script>

<style scoped>
.seat-list-container {
  max-width: 1400px;
  margin: 0 auto;
}

.filter-card {
  margin-bottom: 20px;
}

.recommendation-bar {
  margin-bottom: 20px;
}

.recommendation-alert {
  border-radius: 6px;
}

.recommendation-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
}

.recommendation-text {
  flex: 1;
  min-width: 0;
}

.recommendation-btn {
  flex-shrink: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.filter-form {
  margin-top: 10px;
}

.seat-card {
  margin-bottom: 20px;
}

.seat-legend {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
  padding: 10px;
  background-color: #f8f9fa;
  border-radius: 6px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
}

.legend-color {
  width: 20px;
  height: 20px;
  border-radius: 4px;
}

.seat-free {
  background-color: #67c23a;
}

.seat-occupied {
  background-color: #f56c6c;
}

.seat-maintenance {
  background-color: #909399;
}

.seat-selected {
  background-color: #409eff;
}

.loading-container {
  padding: 20px;
}

.seat-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 16px;
  padding: 20px 0;
}

.seat-item {
  height: 120px;
  border-radius: 8px;
  padding: 16px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  cursor: pointer;
  transition: all 0.3s;
  border: 2px solid transparent;
  background-color: #f5f7fa;
}

.seat-item:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.seat-item.seat-free {
  background-color: #f0f9ff;
  border-color: #67c23a;
}

.seat-item.seat-free:hover {
  background-color: #e6f7ff;
}

.seat-item.seat-occupied {
  background-color: #fef0f0;
  border-color: #f56c6c;
  cursor: not-allowed;
  opacity: 0.7;
}

.seat-item.seat-maintenance {
  background-color: #f4f4f5;
  border-color: #909399;
  cursor: not-allowed;
  opacity: 0.7;
}

.seat-item.seat-selected {
  background-color: #e6f4ff;
  border-color: #409eff;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
}

.seat-number {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.seat-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 8px;
}

.seat-meta {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 2px;
  margin-top: 8px;
}

.seat-area {
  font-size: 12px;
  color: #909399;
}

.seat-type {
  font-size: 12px;
  color: #606266;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
