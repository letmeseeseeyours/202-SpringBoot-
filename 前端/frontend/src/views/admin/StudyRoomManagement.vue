<template>
  <div class="study-room-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>自习室位置配置</span>
          <el-button type="primary" @click="loadList">
            <el-icon><Refresh /></el-icon> 刷新
          </el-button>
        </div>
      </template>
      <p class="tip">用于签到位置验证：学生需在自习室 50 米内或手动选择自习室才能签到。名称需与座位区域（如东区、西区）一致。</p>
      <el-table :data="list" stripe v-loading="loading">
        <el-table-column prop="name" label="名称" width="120" />
        <el-table-column prop="latitude" label="纬度" width="140">
          <template #default="{ row }">
            <el-input-number
              v-if="editingId === row.id"
              v-model="editForm.latitude"
              :precision="6"
              :step="0.0001"
              size="small"
              controls-position="right"
              style="width: 100%"
            />
            <span v-else>{{ row.latitude }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="longitude" label="经度" width="140">
          <template #default="{ row }">
            <el-input-number
              v-if="editingId === row.id"
              v-model="editForm.longitude"
              :precision="6"
              :step="0.0001"
              size="small"
              controls-position="right"
              style="width: 100%"
            />
            <span v-else>{{ row.longitude }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <template v-if="editingId === row.id">
              <el-button type="primary" size="small" @click="saveEdit">保存</el-button>
              <el-button size="small" @click="cancelEdit">取消</el-button>
            </template>
            <el-button v-else type="primary" size="small" link @click="startEdit(row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import { adminApi } from '@/api/admin'

const loading = ref(false)
const list = ref<{ id: number; name: string; latitude: number; longitude: number }[]>([])
const editingId = ref<number | null>(null)
const editForm = reactive({ latitude: 0, longitude: 0 })

async function loadList() {
  loading.value = true
  try {
    const res = await adminApi.getStudyRooms()
    if (res.code === 200 && (res as any).data?.list) {
      list.value = (res as any).data.list
    }
  } catch (e: any) {
    ElMessage.error(e.message || '加载失败')
  } finally {
    loading.value = false
  }
}

function startEdit(row: { id: number; latitude: number; longitude: number }) {
  editingId.value = row.id
  editForm.latitude = Number(row.latitude)
  editForm.longitude = Number(row.longitude)
}

function cancelEdit() {
  editingId.value = null
}

async function saveEdit() {
  if (editingId.value == null) return
  try {
    await adminApi.updateStudyRoom(editingId.value, {
      latitude: editForm.latitude,
      longitude: editForm.longitude
    })
    ElMessage.success('保存成功')
    editingId.value = null
    loadList()
  } catch (e: any) {
    ElMessage.error(e.message || '保存失败')
  }
}

onMounted(loadList)
</script>

<style scoped>
.study-room-container {
  padding: 20px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.tip {
  margin-bottom: 16px;
  font-size: 13px;
  color: #606266;
}
</style>
