<template>
  <div class="reservation-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的预约</span>
        </div>
      </template>

      <!-- 筛选条件 -->
      <el-form :model="queryParams" :inline="true" class="filter-form">
        <el-form-item label="预约状态">
          <el-select v-model="queryParams.status" placeholder="选择状态" clearable>
            <el-option label="全部" value="" />
            <el-option label="正常" :value="0" />
            <el-option label="已取消" :value="1" />
            <el-option label="已过期" :value="2" />
            <el-option label="已签到" :value="3" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="日期范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            @change="handleDateRangeChange"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 预约列表 -->
      <el-table :data="reservationList" stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="seatNumber" label="座位号" width="120" />
        <el-table-column prop="area" label="区域" width="150" />
        <el-table-column prop="date" label="预约日期" width="120">
          <template #default="{ row }">
            {{ row.date ? formatDate(row.date) : (row.startTime ? formatDate(row.startTime) : '-') }}
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="150">
          <template #default="{ row }">
            {{ formatTime(row.startTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="endTime" label="结束时间" width="150">
          <template #default="{ row }">
            {{ formatTime(row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 0" type="success" size="small">正常</el-tag>
            <el-tag v-else-if="row.status === 1" type="info" size="small">已取消</el-tag>
            <el-tag v-else-if="row.status === 2" type="warning" size="small">已过期</el-tag>
            <el-tag v-else-if="row.status === 3" type="success" size="small">已签到</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="checkinTime" label="签到时间" width="150">
          <template #default="{ row }">
            {{ (row.checkInTime ?? row.checkinTime) ? formatDateTime(row.checkInTime ?? row.checkinTime) : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              size="small"
              @click="handleViewDetail(row)"
            >
              详情
            </el-button>
            <el-button
              v-if="row.status === 0 && canCheckin(row)"
              type="success"
              size="small"
              @click="handleViewDetail(row)"
            >
              去签到
            </el-button>
            <el-button
              v-if="row.status === 0"
              type="danger"
              size="small"
              @click="handleCancel(row)"
            >
              取消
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

    <!-- 预约详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="预约详情"
      width="600px"
    >
      <div v-if="currentReservation" class="detail-content">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="座位号">
            {{ currentReservation.seatNumber }}
          </el-descriptions-item>
          <el-descriptions-item label="区域">
            {{ currentReservation.area }}
          </el-descriptions-item>
          <el-descriptions-item label="预约日期">
            {{ formatDate(currentReservation.date) }}
          </el-descriptions-item>
          <el-descriptions-item label="预约状态">
            <el-tag v-if="currentReservation.status === 0" type="success" size="small">正常</el-tag>
            <el-tag v-else-if="currentReservation.status === 1" type="info" size="small">已取消</el-tag>
            <el-tag v-else-if="currentReservation.status === 2" type="warning" size="small">已过期</el-tag>
            <el-tag v-else-if="currentReservation.status === 3" type="success" size="small">已签到</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="开始时间">
            {{ formatDateTime(currentReservation.startTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="结束时间">
            {{ formatDateTime(currentReservation.endTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="签到时间" :span="2">
            {{ (currentReservation.checkInTime ?? currentReservation.checkinTime) ? formatDateTime(currentReservation.checkInTime ?? currentReservation.checkinTime) : '未签到' }}
          </el-descriptions-item>
          <!-- 【新增】限时单次签到码：仅在开始前10分钟至开始后15分钟内展示，带姓名+学号+时间水印 -->
          <el-descriptions-item label="签到码" :span="2" v-if="signCodeInfo">
            <div class="sign-code-wrapper">
              <div class="sign-code-watermark">
                {{ signCodeInfo.realName }} · {{ signCodeInfo.studentId }} · {{ signCodeInfo.displayTime }}
              </div>
              <div class="checkin-code">
                <span class="code-text">{{ signCodeInfo.signCode }}</span>
              </div>
              <el-button type="primary" size="small" @click="goToCheckinWithCode">
                去签到（需定位或选择自习室）
              </el-button>
            </div>
          </el-descriptions-item>
          <el-descriptions-item :span="2" v-else-if="currentReservation.status === 0 && canShowSignCode(currentReservation)">
            <el-button type="primary" size="small" :loading="signCodeLoading" @click="loadSignCode">
              获取签到码
            </el-button>
            <span class="sign-code-tip">签到码仅在预约开始前10分钟至开始后15分钟内可用</span>
          </el-descriptions-item>
        </el-descriptions>

        <!-- 座位评价 -->
        <div v-if="currentReservation && (currentReservation.status === 3 || isPast(currentReservation.date))" class="review-section">
          <el-divider>座位评价</el-divider>
          <el-form :model="reviewForm" label-width="100px">
            <el-form-item label="评分">
              <el-rate v-model="reviewForm.rating" :max="5" show-score />
            </el-form-item>
            <el-form-item label="评价内容">
              <el-input
                v-model="reviewForm.comment"
                type="textarea"
                :rows="3"
                placeholder="请输入您的评价（可选）"
                maxlength="500"
                show-word-limit
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="reviewSubmitting" @click="handleSubmitReview">
                提交评价
              </el-button>
            </el-form-item>
          </el-form>
        </div>

        <!-- 问题反馈 -->
        <div v-if="currentReservation" class="feedback-section">
          <el-divider>问题反馈</el-divider>
          <el-button type="warning" @click="handleShowFeedbackDialog">
            <el-icon><Warning /></el-icon> 反馈问题
          </el-button>
        </div>
      </div>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
        <el-button
          v-if="currentReservation && currentReservation.status === 0 && canCheckin(currentReservation)"
          type="primary"
          @click="goToCheckinWithCode()"
        >
          去签到
        </el-button>
        <el-button
          v-if="currentReservation && currentReservation.status === 0"
          type="danger"
          @click="handleCancel(currentReservation)"
        >
          取消预约
        </el-button>
      </template>
    </el-dialog>

    <!-- 问题反馈对话框 -->
    <el-dialog
      v-model="feedbackDialogVisible"
      title="问题反馈"
      width="600px"
      @close="handleCloseFeedbackDialog"
    >
      <el-form
        ref="feedbackFormRef"
        :model="feedbackForm"
        :rules="feedbackRules"
        label-width="100px"
      >
        <el-form-item label="座位号">
          <el-input v-model="feedbackForm.seatNumber" disabled />
        </el-form-item>
        <el-form-item label="反馈类型" prop="type">
          <el-select v-model="feedbackForm.type" placeholder="选择反馈类型" style="width: 100%">
            <el-option label="设备故障" :value="1" />
            <el-option label="环境问题" :value="2" />
            <el-option label="其他" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="反馈内容" prop="content">
          <el-input
            v-model="feedbackForm.content"
            type="textarea"
            :rows="4"
            placeholder="请详细描述问题"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="问题图片">
          <el-upload
            :action="uploadUrl"
            :headers="uploadHeaders"
            list-type="picture-card"
            :file-list="feedbackForm.images"
            :on-success="handleImageSuccess"
            :on-remove="handleImageRemove"
            :before-upload="beforeImageUpload"
            accept="image/*"
            :limit="3"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip">最多上传3张图片，每张不超过10MB</div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleCloseFeedbackDialog">取消</el-button>
        <el-button type="primary" :loading="feedbackSubmitting" @click="handleSubmitFeedback">
          提交反馈
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Warning, Plus } from '@element-plus/icons-vue'
import { reservationApi } from '@/api/reservation'
import { seatReviewApi } from '@/api/seatReview'
import { uploadApi } from '@/api/upload'
import type { Reservation, ReservationQueryParams } from '@/api/reservation'
import type { SubmitReviewParams, SubmitFeedbackParams } from '@/api/seatReview'
import { formatDate, formatDateTime, formatTime, isPast } from '@/utils/date'
import { useUserStore } from '@/stores/user'
import QRCode from 'qrcode'

const loading = ref(false)
const reservationList = ref<Reservation[]>([])
const total = ref(0)
const detailDialogVisible = ref(false)
const currentReservation = ref<Reservation | null>(null)
const qrCodeVisible = ref(false)
const dateRange = ref<[string, string] | null>(null)
const feedbackDialogVisible = ref(false)
const reviewSubmitting = ref(false)
const feedbackSubmitting = ref(false)

const router = useRouter()
const userStore = useUserStore()

// 【新增】限时单次签到码（仅开始前10分钟至开始后15分钟内有效）
const signCodeInfo = ref<{ signCode: string; expireAt: string; realName: string; studentId: string; displayTime: string } | null>(null)
const signCodeLoading = ref(false)

// 评价表单
const reviewForm = reactive<SubmitReviewParams>({
  seatId: 0,
  rating: 5,
  comment: ''
})

// 反馈表单
const feedbackFormRef = ref<FormInstance>()
const feedbackForm = reactive<SubmitFeedbackParams & { seatNumber: string; images: any[] }>({
  seatId: 0,
  seatNumber: '',
  type: 1,
  content: '',
  images: []
})

// 上传配置
const uploadUrl = `${import.meta.env.VITE_API_BASE_URL || 'http://localhost:9003'}/upload/single`
const uploadHeaders = {
  Authorization: `Bearer ${userStore.token}`
}

// 反馈表单验证规则
const feedbackRules: FormRules = {
  type: [
    { required: true, message: '请选择反馈类型', trigger: 'change' }
  ],
  content: [
    { required: true, message: '请输入反馈内容', trigger: 'blur' },
    { min: 10, max: 500, message: '反馈内容长度在 10 到 500 个字符', trigger: 'blur' }
  ]
}

const queryParams = reactive<ReservationQueryParams>({
  page: 1,
  pageSize: 10,
  status: undefined,
  startDate: '',
  endDate: ''
})

// 加载预约列表
const loadReservations = async () => {
  loading.value = true
  try {
    const params: ReservationQueryParams = {
      ...queryParams
    }
    
    // 清理空值
    Object.keys(params).forEach(key => {
      if (params[key as keyof ReservationQueryParams] === '' || params[key as keyof ReservationQueryParams] === undefined) {
        delete params[key as keyof ReservationQueryParams]
      }
    })

    const response = await reservationApi.getMyReservations(params)
    if (response.code === 200 && response.data) {
      reservationList.value = response.data.list || []
      total.value = response.data.total || 0
    }
  } catch (error: any) {
    ElMessage.error(error.message || '加载预约列表失败')
  } finally {
    loading.value = false
  }
}

// 查询
const handleSearch = () => {
  queryParams.page = 1
  loadReservations()
}

// 重置
const handleReset = () => {
  queryParams.status = undefined
  queryParams.startDate = ''
  queryParams.endDate = ''
  dateRange.value = null
  handleSearch()
}

// 日期范围变化
const handleDateRangeChange = (range: [string, string] | null) => {
  if (range) {
    queryParams.startDate = range[0]
    queryParams.endDate = range[1]
  } else {
    queryParams.startDate = ''
    queryParams.endDate = ''
  }
}

// 预约记录主键（后端返回 recordId）
const getRecordId = (row: Reservation) => row.recordId ?? row.id!

// 查看详情（列表已有关联座位数据，直接使用当前行）
const handleViewDetail = (row: Reservation) => {
  currentReservation.value = { ...row }
  detailDialogVisible.value = true
  qrCodeVisible.value = false
  signCodeInfo.value = null // 关闭时清空，下次打开重新获取
  reviewForm.seatId = row.seatId
  reviewForm.rating = 5
  reviewForm.comment = ''
}

// 取消预约
const handleCancel = (row: Reservation) => {
  ElMessageBox.confirm(
    `确定要取消预约座位 ${row.seatNumber} 吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const response = await reservationApi.cancelReservation(getRecordId(row))
      if (response.code === 200) {
        ElMessage.success('取消预约成功')
        loadReservations()
        if (detailDialogVisible.value) {
          detailDialogVisible.value = false
        }
      }
    } catch (error: any) {
      ElMessage.error(error.message || '取消预约失败')
    }
  })
}

// 【新增】是否在签到码有效时间窗内（开始前10分钟至开始后15分钟）
const canShowSignCode = (reservation: Reservation): boolean => {
  if (reservation.status !== 0) return false
  const now = new Date()
  const startTime = new Date(reservation.startTime)
  const windowStart = new Date(startTime.getTime() - 10 * 60 * 1000)
  const windowEnd = new Date(startTime.getTime() + 15 * 60 * 1000)
  return now.getTime() >= windowStart.getTime() && now.getTime() <= windowEnd.getTime()
}

// 【新增】获取限时单次签到码
const loadSignCode = async () => {
  if (!currentReservation.value) return
  signCodeLoading.value = true
  signCodeInfo.value = null
  try {
    const res = await reservationApi.getSignCode(getRecordId(currentReservation.value))
    const d = (res as any).data?.data ?? (res as any).data
    if (res.code === 200 && d?.signCode) {
      signCodeInfo.value = {
        signCode: d.signCode,
        expireAt: d.expireAt,
        realName: d.realName || '',
        studentId: d.studentId || '',
        displayTime: d.displayTime || ''
      }
    }
  } catch (e: any) {
    ElMessage.error(e.message || '获取签到码失败')
  } finally {
    signCodeLoading.value = false
  }
}

// 【新增】跳转签到页（带 recordId，若有签到码一并带上）
const goToCheckinWithCode = () => {
  if (!currentReservation.value) return
  const query: Record<string, string> = { recordId: String(getRecordId(currentReservation.value)) }
  if (signCodeInfo.value) query.signCode = signCodeInfo.value.signCode
  router.push({ path: '/checkin', query })
  detailDialogVisible.value = false
  if (!signCodeInfo.value) ElMessage.info('请在签到页输入签到码（在预约详情页点击「获取签到码」）')
}

// 判断是否可以签到（在时间窗内且未签到；实际签到在签到页完成）
const canCheckin = (reservation: Reservation): boolean => {
  return reservation.status === 0 && canShowSignCode(reservation)
}

// 显示二维码
const handleShowQRCode = async () => {
  if (!currentReservation.value?.checkinCode) return
  
  qrCodeVisible.value = true
  
  // 生成二维码 URL
  const checkinUrl = `${window.location.origin}/checkin?code=${currentReservation.value.checkinCode}`
  
  try {
    // 清空之前的二维码
    const qrcodeElement = document.getElementById('qrcode')
    if (qrcodeElement) {
      qrcodeElement.innerHTML = ''
      await QRCode.toCanvas(qrcodeElement, checkinUrl, {
        width: 200,
        margin: 2
      })
    }
  } catch (error) {
    ElMessage.error('生成二维码失败')
  }
}

// 分页变化
const handleSizeChange = (size: number) => {
  queryParams.pageSize = size
  queryParams.page = 1
  loadReservations()
}

const handlePageChange = (page: number) => {
  queryParams.page = page
  loadReservations()
}

// 提交评价
const handleSubmitReview = async () => {
  if (!currentReservation.value) return

  if (reviewForm.rating === 0) {
    ElMessage.warning('请选择评分')
    return
  }

  const seatId = currentReservation.value.seatId ?? currentReservation.value.seat_id
  if (seatId == null || seatId === undefined) {
    ElMessage.warning('无法提交：当前预约缺少座位信息')
    return
  }

  reviewSubmitting.value = true
  try {
    const params: any = {
      seatId: Number(seatId),
      rating: reviewForm.rating,
      comment: reviewForm.comment || undefined
    }
    const rid = getRecordId(currentReservation.value)
    if (rid) params.recordId = rid

    const response = await seatReviewApi.submitReview(params)
    if (response.code === 200) {
      ElMessage.success('评价提交成功，感谢您的反馈！')
      reviewForm.rating = 5
      reviewForm.comment = ''
    }
  } catch (error: any) {
    ElMessage.error(error.message || '评价提交失败')
  } finally {
    reviewSubmitting.value = false
  }
}

// 显示反馈对话框
const handleShowFeedbackDialog = () => {
  if (!currentReservation.value) return
  
  feedbackForm.seatId = currentReservation.value.seatId
  feedbackForm.seatNumber = currentReservation.value.seatNumber || ''
  feedbackForm.type = 1
  feedbackForm.content = ''
  feedbackForm.images = []
  feedbackDialogVisible.value = true
}

// 关闭反馈对话框
const handleCloseFeedbackDialog = () => {
  feedbackDialogVisible.value = false
  feedbackFormRef.value?.resetFields()
  feedbackForm.images = []
}

// 图片上传前验证
const beforeImageUpload = (file: File) => {
  const isImage = file.type.startsWith('image/')
  const isLt10M = file.size / 1024 / 1024 < 10

  if (!isImage) {
    ElMessage.error('只能上传图片文件！')
    return false
  }
  if (!isLt10M) {
    ElMessage.error('图片大小不能超过 10MB！')
    return false
  }
  return true
}

// 图片上传成功
const handleImageSuccess = (response: any) => {
  if (response.code === 200 && response.data) {
    const url = response.data.url || response.data
    feedbackForm.images.push({
      url: url,
      name: response.data.filename || 'image'
    })
  } else {
    ElMessage.error(response.message || '图片上传失败')
  }
}

// 移除图片
const handleImageRemove = (file: any) => {
  const index = feedbackForm.images.findIndex(img => img.url === file.url)
  if (index > -1) {
    feedbackForm.images.splice(index, 1)
  }
}

// 提交反馈
const handleSubmitFeedback = async () => {
  if (!feedbackFormRef.value) return

  await feedbackFormRef.value.validate(async (valid) => {
    if (!valid) return

    feedbackSubmitting.value = true
    try {
      const params: SubmitFeedbackParams = {
        seatId: feedbackForm.seatId,
        type: feedbackForm.type,
        content: feedbackForm.content,
        images: feedbackForm.images.map(img => img.url)
      }

      const response = await seatReviewApi.submitFeedback(params)
      if (response.code === 200) {
        ElMessage.success('反馈提交成功，我们会尽快处理！')
        handleCloseFeedbackDialog()
      }
    } catch (error: any) {
      ElMessage.error(error.message || '反馈提交失败')
    } finally {
      feedbackSubmitting.value = false
    }
  })
}

// 初始化
onMounted(() => {
  loadReservations()
})
</script>

<style scoped>
.reservation-container {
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

.detail-content {
  padding: 10px 0;
}

/* 【新增】限时单次签到码 + 水印（姓名+学号+时间） */
.sign-code-wrapper {
  position: relative;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 8px;
}
.sign-code-watermark {
  font-size: 12px;
  color: #909399;
  margin-bottom: 8px;
  opacity: 0.9;
}
.sign-code-tip {
  margin-left: 8px;
  font-size: 12px;
  color: #909399;
}
.checkin-code {
  display: flex;
  align-items: center;
  gap: 10px;
}

.code-text {
  font-size: 18px;
  font-weight: 600;
  color: #409eff;
  font-family: 'Courier New', monospace;
}

.qrcode-container {
  margin-top: 20px;
  text-align: center;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.qrcode-container #qrcode {
  display: inline-block;
  padding: 10px;
  background-color: white;
  border-radius: 8px;
}

.qrcode-tip {
  margin-top: 10px;
  color: #909399;
  font-size: 14px;
}

.review-section,
.feedback-section {
  margin-top: 20px;
  padding-top: 20px;
}

.upload-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
}
</style>

</style>




