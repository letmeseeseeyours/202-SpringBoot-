<template>
  <div class="seat-management-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>座位管理</span>
          <div class="header-actions">
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon> 添加座位
            </el-button>
            <el-button
              type="danger"
              :disabled="selectedSeats.length === 0"
              @click="handleBatchDelete"
            >
              <el-icon><Delete /></el-icon> 批量删除
            </el-button>
          </div>
        </div>
      </template>

      <!-- 筛选条件 -->
      <el-form :model="queryParams" :inline="true" class="filter-form">
        <el-form-item label="区域">
          <el-select v-model="queryParams.area" placeholder="选择区域" clearable style="min-width: 120px">
            <el-option label="全部" value="" />
            <el-option label="东区" value="东区" />
            <el-option label="西区" value="西区" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="楼层">
          <el-select v-model="queryParams.floor" placeholder="选择楼层" clearable style="min-width: 120px">
            <el-option label="全部" value="" />
            <el-option label="一楼" value="1" />
            <el-option label="二楼" value="2" />
            <el-option label="三楼" value="3" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="选择状态" clearable style="min-width: 120px">
            <el-option label="全部" value="" />
            <el-option label="空闲" value="0" />
            <el-option label="已预约" value="1" />
            <el-option label="维护中" value="2" />
          </el-select>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 座位列表 -->
      <el-table
        :data="seatList"
        stripe
        style="width: 100%"
        v-loading="loading"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="seatNumber" label="座位号" width="120" />
        <el-table-column prop="area" label="区域" width="150" />
        <el-table-column prop="floor" label="楼层" width="100">
          <template #default="{ row }">
            {{ row.floor }}楼
          </template>
        </el-table-column>
        <el-table-column prop="seatType" label="类型" width="120">
          <template #default="{ row }">
            {{ seatTypeLabelMap[row.seatType ?? row.type] ?? row.type ?? '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 0" type="success" size="small">空闲</el-tag>
            <el-tag v-else-if="row.status === 1" type="danger" size="small">已预约</el-tag>
            <el-tag v-else-if="row.status === 2" type="info" size="small">维护中</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" link @click="handleEdit(row)">
              编辑
            </el-button>
            <el-button type="danger" size="small" link @click="handleDelete(row)">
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

    <!-- 添加/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      @close="handleCloseDialog"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="座位号" prop="seatNumber">
          <el-input v-model="formData.seatNumber" placeholder="请输入座位号" />
        </el-form-item>
        <el-form-item label="区域" prop="area">
          <el-select v-model="formData.area" placeholder="选择区域" style="width: 100%">
            <el-option label="东区" value="东区" />
            <el-option label="西区" value="西区" />
          </el-select>
        </el-form-item>
        <el-form-item label="楼层" prop="floor">
          <el-select v-model="formData.floor" placeholder="选择楼层" style="width: 100%">
            <el-option label="一楼" :value="1" />
            <el-option label="二楼" :value="2" />
            <el-option label="三楼" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-select v-model="formData.type" placeholder="选择类型" style="width: 100%">
            <el-option label="普通座位" :value="0" />
            <el-option label="带电源座位" :value="1" />
            <el-option label="静音区座位" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="formData.status" placeholder="选择状态" style="width: 100%">
            <el-option label="空闲" :value="0" />
            <el-option label="已预约" :value="1" />
            <el-option label="维护中" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="3"
            placeholder="请输入座位描述"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleCloseDialog">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus, Delete } from '@element-plus/icons-vue'
import { adminApi } from '@/api/admin'
import type { Seat, AdminSeatQueryParams } from '@/api/admin'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const seatList = ref<Seat[]>([])
const total = ref(0)
const selectedSeats = ref<Seat[]>([])

const formRef = ref<FormInstance>()
const formData = reactive<Partial<Seat> & { seatId?: number }>({
  seatNumber: '',
  area: '',
  floor: undefined,
  type: 0,
  status: 0,
  description: ''
})

// 后端座位类型：0-普通，1-带电源，2-静音区
const seatTypeLabelMap: Record<number, string> = {
  0: '普通座位',
  1: '带电源座位',
  2: '静音区座位'
}

const queryParams = reactive<AdminSeatQueryParams & { floor?: number | string; status?: number | string; type?: number | string }>({
  page: 1,
  pageSize: 20,
  area: '',
  status: '',
  type: '',
  floor: ''
})

const dialogTitle = computed(() => isEdit.value ? '编辑座位' : '添加座位')

const formRules: FormRules = {
  seatNumber: [
    { required: true, message: '请输入座位号', trigger: 'blur' }
  ],
  area: [
    { required: true, message: '请选择区域', trigger: 'change' }
  ],
  floor: [
    { required: true, message: '请选择楼层', trigger: 'change' }
  ],
  type: [
    { required: true, message: '请选择类型', trigger: 'change' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

// 加载座位列表（筛选框用字符串 value，请求时转为数字）
const loadSeats = async () => {
  loading.value = true
  try {
    const params: any = {
      ...queryParams,
      page: queryParams.page,
      pageSize: queryParams.pageSize
    }
    if (params.floor === '' || params.floor === undefined) delete params.floor
    else params.floor = Number(params.floor)
    if (params.status === '' || params.status === undefined) delete params.status
    else params.status = Number(params.status)
    if (params.area === '' || params.area === undefined) delete params.area
    if (params.type === '' || params.type === undefined) delete params.type

    const response = await adminApi.getSeats(params)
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

// 重置（使用 '' 以便下拉能显示「全部」）
const handleReset = () => {
  queryParams.area = ''
  queryParams.status = ''
  queryParams.type = ''
  queryParams.floor = ''
  handleSearch()
}

// 选择变化
const handleSelectionChange = (selection: Seat[]) => {
  selectedSeats.value = selection
}

// 添加
const handleAdd = () => {
  isEdit.value = false
  Object.assign(formData, {
    seatNumber: '',
    area: '',
    floor: undefined,
    type: 0,
    status: 0,
    description: '',
    id: undefined,
    seatId: undefined
  })
  dialogVisible.value = true
}

// 编辑（后端返回 seatId/seatType，前端表单用 id/type）
const handleEdit = (row: Seat & { seatId?: number; seatType?: number }) => {
  isEdit.value = true
  Object.assign(formData, {
    ...row,
    id: row.seatId ?? row.id,
    seatId: row.seatId ?? row.id,
    type: row.seatType ?? row.type ?? 0
  })
  dialogVisible.value = true
}

// 删除
const handleDelete = (row: Seat) => {
  ElMessageBox.confirm(
    `确定要删除座位 ${row.seatNumber} 吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const response = await adminApi.deleteSeat((row as any).seatId ?? row.id)
      if (response.code === 200) {
        ElMessage.success('删除成功')
        loadSeats()
      }
    } catch (error: any) {
      ElMessage.error(error.message || '删除失败')
    }
  })
}

// 批量删除
const handleBatchDelete = () => {
  if (selectedSeats.value.length === 0) {
    ElMessage.warning('请选择要删除的座位')
    return
  }

  ElMessageBox.confirm(
    `确定要删除选中的 ${selectedSeats.value.length} 个座位吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const seatIds = selectedSeats.value.map(seat => (seat as any).seatId ?? seat.id)
      const response = await adminApi.deleteSeats(seatIds)
      if (response.code === 200) {
        ElMessage.success('批量删除成功')
        selectedSeats.value = []
        loadSeats()
      }
    } catch (error: any) {
      ElMessage.error(error.message || '批量删除失败')
    }
  })
}

// 提交表单（后端更新接口需要 seatId + SeatRequest：seatNumber, area, floor, status, type, description）
const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    submitting.value = true
    try {
      const seatId = formData.seatId ?? formData.id
      const body = {
        seatNumber: formData.seatNumber,
        area: formData.area,
        floor: formData.floor,
        status: formData.status,
        type: formData.type,
        description: formData.description
      }
      let response
      if (isEdit.value && seatId != null) {
        response = await adminApi.updateSeat(Number(seatId), body)
      } else {
        response = await adminApi.addSeat(body)
      }

      if (response.code === 200) {
        ElMessage.success(isEdit.value ? '更新成功' : '添加成功')
        handleCloseDialog()
        loadSeats()
      }
    } catch (error: any) {
      ElMessage.error(error.message || '操作失败')
    } finally {
      submitting.value = false
    }
  })
}

// 关闭对话框
const handleCloseDialog = () => {
  dialogVisible.value = false
  formRef.value?.resetFields()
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

// 初始化
onMounted(() => {
  loadSeats()
})
</script>

<style scoped>
.seat-management-container {
  max-width: 1400px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  gap: 10px;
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
