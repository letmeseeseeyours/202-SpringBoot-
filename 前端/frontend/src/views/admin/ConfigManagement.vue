<template>
  <div class="config-management-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>配置管理</span>
          <div>
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon> 新增配置
            </el-button>
            <el-button type="primary" @click="handleRefresh">
              <el-icon><Refresh /></el-icon> 刷新
            </el-button>
          </div>
        </div>
      </template>

      <!-- 配置列表 -->
      <el-table :data="configList" stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="key" label="配置键" width="200" />
        <el-table-column prop="name" label="配置名称" width="200" />
        <el-table-column prop="value" label="配置值" min-width="300">
          <template #default="{ row }">
            <el-input
              v-if="editingKey === row.key"
              v-model="editingValue"
              @keyup.enter="handleSave(row)"
              @blur="handleCancelEdit"
            />
            <span v-else>{{ row.value }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="updateTime" label="更新时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.updateTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="editingKey !== row.key"
              type="primary"
              size="small"
              link
              @click="handleEdit(row)"
            >
              编辑
            </el-button>
            <el-button
              v-else
              type="success"
              size="small"
              link
              @click="handleSave(row)"
            >
              保存
            </el-button>
            <el-button
              v-if="editingKey === row.key"
              size="small"
              link
              @click="handleCancelEdit"
            >
              取消
            </el-button>
            <el-button type="danger" size="small" link @click="handleDelete(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增配置弹窗 -->
    <el-dialog v-model="addVisible" title="新增配置" width="520px" @close="resetAddForm">
      <el-form ref="addFormRef" :model="addForm" :rules="addRules" label-width="100px">
        <el-form-item label="配置键" prop="configKey">
          <el-input v-model="addForm.configKey" placeholder="如 MAX_ADVANCE_DAYS" />
        </el-form-item>
        <el-form-item label="配置名称" prop="configName">
          <el-input v-model="addForm.configName" placeholder="如 最大提前预约天数" />
        </el-form-item>
        <el-form-item label="配置值" prop="configValue">
          <el-input v-model="addForm.configValue" placeholder="如 7" />
        </el-form-item>
        <el-form-item label="配置类型" prop="configType">
          <el-select v-model="addForm.configType" placeholder="选择类型" style="width: 100%">
            <el-option label="字符串" value="STRING" />
            <el-option label="整数" value="INTEGER" />
            <el-option label="布尔" value="BOOLEAN" />
            <el-option label="时间" value="TIME" />
          </el-select>
        </el-form-item>
        <el-form-item label="是否启用" prop="isEnabled">
          <el-radio-group v-model="addForm.isEnabled">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="addForm.remark" type="textarea" placeholder="选填" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAdd">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Plus } from '@element-plus/icons-vue'
import { adminApi } from '@/api/admin'
import { formatDateTime } from '@/utils/date'
import type { FormInstance, FormRules } from 'element-plus'

const loading = ref(false)
const configList = ref<any[]>([])
const editingKey = ref<string>('')
const editingValue = ref<string>('')
const addVisible = ref(false)
const addFormRef = ref<FormInstance>()
const addForm = reactive({
  configKey: '',
  configName: '',
  configValue: '',
  configType: 'STRING',
  isEnabled: 1,
  remark: ''
})
const addRules: FormRules = {
  configKey: [{ required: true, message: '请输入配置键', trigger: 'blur' }],
  configName: [{ required: true, message: '请输入配置名称', trigger: 'blur' }],
  configValue: [{ required: true, message: '请输入配置值', trigger: 'blur' }],
  configType: [{ required: true, message: '请选择配置类型', trigger: 'change' }],
  isEnabled: [{ required: true, message: '请选择是否启用', trigger: 'change' }]
}

// 加载配置列表
const loadConfigs = async () => {
  loading.value = true
  try {
    const response = await adminApi.getConfigs()
    if (response.code === 200 && response.data) {
      // 后端有两种返回结构：
      // 1）data 直接是数组
      // 2）data 是对象，里面包含 list 数组
      const data: any = response.data as any
      const list = Array.isArray(data) ? data : data.list
      // 统一映射成前端表格使用的字段：key/name/value/description/updateTime
      configList.value = Array.isArray(list)
        ? list.map((item: any) => ({
            configId: item.configId,
            key: item.configKey ?? item.key,
            name: item.configName ?? item.name,
            value: item.configValue ?? item.value,
            description: item.remark ?? item.description,
            updateTime: item.updateTime
          }))
        : []
    }
  } catch (error: any) {
    ElMessage.error(error.message || '加载配置列表失败')
  } finally {
    loading.value = false
  }
}

// 刷新
const handleRefresh = () => {
  loadConfigs()
}

// 编辑
const handleEdit = (row: any) => {
  editingKey.value = row.key
  editingValue.value = row.value
}

// 取消编辑
const handleCancelEdit = () => {
  editingKey.value = ''
  editingValue.value = ''
}

// 保存
const handleSave = async (row: any) => {
  if (editingValue.value === row.value) {
    handleCancelEdit()
    return
  }

  try {
    const response = await adminApi.updateConfig(row.key, editingValue.value)
    if (response.code === 200) {
      ElMessage.success('配置更新成功')
      row.value = editingValue.value
      handleCancelEdit()
      loadConfigs()
    }
  } catch (error: any) {
    ElMessage.error(error.message || '配置更新失败')
  }
}

// 新增
const handleAdd = () => {
  addVisible.value = true
}

const resetAddForm = () => {
  addForm.configKey = ''
  addForm.configName = ''
  addForm.configValue = ''
  addForm.configType = 'STRING'
  addForm.isEnabled = 1
  addForm.remark = ''
  addFormRef.value?.resetFields()
}

const submitAdd = async () => {
  try {
    await addFormRef.value?.validate()
  } catch {
    return
  }
  try {
    const response = await adminApi.addConfig({
      configKey: addForm.configKey.trim(),
      configName: addForm.configName.trim(),
      configValue: addForm.configValue.trim(),
      configType: addForm.configType,
      isEnabled: addForm.isEnabled,
      remark: addForm.remark?.trim() || undefined
    })
    if (response.code === 200) {
      ElMessage.success('新增配置成功')
      addVisible.value = false
      resetAddForm()
      loadConfigs()
    }
  } catch (error: any) {
    ElMessage.error((error as any).message || '新增配置失败')
  }
}

// 删除
const handleDelete = (row: any) => {
  if (row.configId == null) {
    ElMessage.warning('该配置无法删除（缺少ID）')
    return
  }
  ElMessageBox.confirm(`确定要删除配置「${row.name || row.key}」吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await adminApi.deleteConfig(row.configId)
      if (response.code === 200) {
        ElMessage.success('删除成功')
        loadConfigs()
      }
    } catch (error: any) {
      ElMessage.error((error as any).message || '删除失败')
    }
  }).catch(() => {})
}

// 初始化
onMounted(() => {
  loadConfigs()
})
</script>

<style scoped>
.config-management-container {
  max-width: 1400px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>


