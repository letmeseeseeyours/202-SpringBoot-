<template>
  <div class="checkin-container">
    <el-card class="checkin-card">
      <template #header>
        <div class="card-header">
          <h2>座位签到</h2>
          <p class="subtitle">限时单次签到码 + 位置验证（需在自习室 50 米内或手动选择自习室）</p>
        </div>
      </template>

      <div v-if="loading" class="loading-container">
        <el-skeleton :rows="3" animated />
      </div>

      <div v-else-if="checkinResult" class="result-container">
        <div v-if="checkinResult.success" class="success-result">
          <el-icon class="success-icon" :size="80" color="#67c23a">
            <CircleCheck />
          </el-icon>
          <h3>签到成功！</h3>
          <p class="result-message">{{ checkinResult.message }}</p>
          <el-descriptions :column="1" border class="result-info">
            <el-descriptions-item label="座位号">{{ checkinResult.seatNumber }}</el-descriptions-item>
            <el-descriptions-item label="预约日期">{{ formatDate(checkinResult.date) }}</el-descriptions-item>
            <el-descriptions-item label="签到时间">{{ formatDateTime(checkinResult.checkinTime) }}</el-descriptions-item>
          </el-descriptions>
        </div>
        <div v-else class="error-result">
          <el-icon class="error-icon" :size="80" color="#f56c6c">
            <CircleClose />
          </el-icon>
          <h3>签到失败</h3>
          <p class="result-message">{{ checkinResult.message }}</p>
        </div>
        <div class="action-buttons">
          <el-button type="primary" @click="handleGoHome">返回首页</el-button>
          <el-button @click="handleGoReservation">查看我的预约</el-button>
        </div>
      </div>

      <div v-else class="input-container">
        <el-alert
          v-if="errorMessage"
          :title="errorMessage"
          type="error"
          :closable="false"
          show-icon
          style="margin-bottom: 20px"
        />

        <el-form :model="checkinForm" label-width="120px">
          <el-form-item label="预约记录" v-if="checkinForm.recordId">
            <span>#{{ checkinForm.recordId }}</span>
          </el-form-item>
          <el-form-item label="签到码" required>
            <el-input
              v-model="checkinForm.signCode"
              placeholder="请输入6位签到码（在预约详情页获取）"
              clearable
              maxlength="6"
              show-word-limit
              @keyup.enter="handleSubmit"
            />
          </el-form-item>
          <!-- 【新增】定位状态：成功则提交时带经纬度；失败则显示手动选择自习室 -->
          <el-form-item label="定位状态">
            <el-tag v-if="locationStatus === 'loading'" type="info">获取中…</el-tag>
            <el-tag v-else-if="locationStatus === 'ok'" type="success">已获取位置，将在 50 米内校验</el-tag>
            <el-tag v-else type="warning">定位失败，请手动选择自习室</el-tag>
          </el-form-item>
          <el-form-item label="手动选择自习室" v-if="locationStatus === 'fail'">
            <el-select v-model="checkinForm.manualRoomId" placeholder="请选择您所在的自习室" clearable style="width: 100%">
              <el-option
                v-for="room in studyRooms"
                :key="room.id"
                :label="room.name"
                :value="room.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSubmit" :loading="submitting" style="width: 100%">
              签到
            </el-button>
          </el-form-item>
        </el-form>

        <div class="tip-container">
          <el-alert title="说明" type="info" :closable="false" show-icon>
            <template #default>
              <p>1. 签到码仅在预约开始前 10 分钟至开始后 15 分钟内有效，使用后作废</p>
              <p>2. 需在自习室 50 米内签到，或定位失败时手动选择自习室</p>
              <p>3. 请在预约详情页点击「获取签到码」后，再来此页完成签到</p>
            </template>
          </el-alert>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { CircleCheck, CircleClose } from '@element-plus/icons-vue'
import { reservationApi } from '@/api/reservation'
import { formatDate, formatDateTime } from '@/utils/date'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const submitting = ref(false)
const errorMessage = ref('')
const locationStatus = ref<'loading' | 'ok' | 'fail'>('loading')
const studyRooms = ref<{ id: number; name: string; latitude: number; longitude: number }[]>([])

const checkinForm = reactive({
  recordId: 0 as number | null,
  signCode: '',
  latitude: undefined as number | undefined,
  longitude: undefined as number | undefined,
  manualRoomId: undefined as number | undefined
})

interface CheckinResult {
  success: boolean
  message: string
  seatNumber?: string
  date?: string
  checkinTime?: string
}

const checkinResult = ref<CheckinResult | null>(null)

// 【新增】获取自习室列表（用于手动选择）
async function loadStudyRooms() {
  try {
    const res = await reservationApi.getStudyRooms()
    if (res.code === 200 && res.data?.list) {
      studyRooms.value = res.data.list
    }
  } catch (_) {
    studyRooms.value = []
  }
}

// 【新增】浏览器定位（不跳转外部，系统内完成）
function getLocation() {
  if (!navigator.geolocation) {
    locationStatus.value = 'fail'
    return
  }
  navigator.geolocation.getCurrentPosition(
    (pos) => {
      checkinForm.latitude = pos.coords.latitude
      checkinForm.longitude = pos.coords.longitude
      locationStatus.value = 'ok'
    },
    () => {
      locationStatus.value = 'fail'
    },
    { enableHighAccuracy: true, timeout: 10000, maximumAge: 0 }
  )
}

async function handleSubmit() {
  if (!checkinForm.signCode.trim()) {
    ElMessage.warning('请输入签到码')
    return
  }
  if (!checkinForm.recordId) {
    ElMessage.warning('请从「我的预约」详情页点击「去签到」进入本页')
    return
  }
  const hasLocation = checkinForm.latitude != null && checkinForm.longitude != null
  const hasManual = checkinForm.manualRoomId != null
  if (!hasLocation && !hasManual) {
    ElMessage.warning('请允许浏览器定位，或手动选择自习室')
    return
  }

  submitting.value = true
  errorMessage.value = ''
  try {
    const params: any = {
      recordId: checkinForm.recordId,
      signCode: checkinForm.signCode.trim()
    }
    if (hasLocation) {
      params.latitude = checkinForm.latitude
      params.longitude = checkinForm.longitude
    }
    if (hasManual) params.manualRoomId = checkinForm.manualRoomId

    const response = await reservationApi.checkinWithLocation(params)
    if (response.code === 200) {
      checkinResult.value = {
        success: true,
        message: '签到成功！',
        seatNumber: '',
        date: '',
        checkinTime: new Date().toISOString()
      }
    }
  } catch (error: any) {
    checkinResult.value = {
      success: false,
      message: error.message || '签到失败，请检查签到码与位置'
    }
  } finally {
    submitting.value = false
  }
}

function handleGoHome() {
  router.push('/home')
}

function handleGoReservation() {
  router.push('/reservation')
}

onMounted(() => {
  const recordId = route.query.recordId as string
  const signCode = route.query.signCode as string
  if (recordId) checkinForm.recordId = Number(recordId)
  if (signCode) checkinForm.signCode = signCode

  loadStudyRooms()
  getLocation()
})
</script>

<style scoped>
.checkin-container {
  min-height: calc(100vh - 60px);
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
}

.checkin-card {
  width: 100%;
  max-width: 600px;
}

.card-header {
  text-align: center;
}

.card-header h2 {
  margin: 0;
  color: #409eff;
}

.subtitle {
  margin: 8px 0 0;
  font-size: 13px;
  color: #909399;
}

.loading-container {
  padding: 40px 20px;
}

.result-container {
  text-align: center;
  padding: 20px 0;
}

.success-result,
.error-result {
  padding: 20px 0;
}

.success-icon,
.error-icon {
  margin-bottom: 20px;
}

.result-container h3 {
  margin: 20px 0;
  font-size: 24px;
}

.success-result h3 {
  color: #67c23a;
}

.error-result h3 {
  color: #f56c6c;
}

.result-message {
  font-size: 16px;
  color: #606266;
  margin-bottom: 30px;
}

.result-info {
  margin: 30px auto;
  max-width: 400px;
}

.action-buttons {
  margin-top: 30px;
  display: flex;
  justify-content: center;
  gap: 20px;
}

.input-container {
  padding: 20px 0;
}

.tip-container {
  margin-top: 30px;
}

.tip-container p {
  margin: 8px 0;
  font-size: 14px;
  color: #606266;
}
</style>
