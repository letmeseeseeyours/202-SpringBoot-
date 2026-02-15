<template>
  <div class="profile-container">
    <el-row :gutter="20">
      <!-- 左侧：个人信息卡片 -->
      <el-col :span="8">
        <el-card class="profile-card">
          <template #header>
            <div class="card-header">
              <span>个人信息</span>
            </div>
          </template>
          
          <div class="avatar-section" @click="triggerAvatarUpload">
            <input
              ref="avatarInputRef"
              type="file"
              accept="image/*"
              class="avatar-input-hidden"
              @change="handleAvatarFileChange"
            />
            <el-avatar :size="120" :src="displayAvatarUrl">
              {{ (userInfo?.realName || userInfo?.nickname || userInfo?.username || 'U').toString().charAt(0).toUpperCase() }}
            </el-avatar>
            <div class="avatar-actions">
              <span class="avatar-hint">点击此处或下方按钮更换头像</span>
              <el-button type="primary" size="small" @click.stop="triggerAvatarUpload">更换头像</el-button>
            </div>
          </div>

          <el-descriptions :column="1" border class="user-info">
            <el-descriptions-item label="用户名">
              {{ userInfo?.username || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="昵称">
              {{ userInfo?.realName || userInfo?.nickname || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="学号/工号">
              {{ userInfo?.studentId || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="邮箱">
              {{ userInfo?.email || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="手机号">
              {{ userInfo?.phone || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="角色">
              <el-tag v-if="Number(userInfo?.role) === 1" type="danger">管理员</el-tag>
              <el-tag v-else type="success">普通用户</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="注册时间">
              {{ formatDateTime(userInfo?.createTime) || '-' }}
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>

      <!-- 右侧：编辑表单 -->
      <el-col :span="16">
        <!-- 修改个人信息 -->
        <el-card class="edit-card">
          <template #header>
            <div class="card-header">
              <span>修改个人信息</span>
            </div>
          </template>

          <el-form
            ref="profileFormRef"
            :model="profileForm"
            :rules="profileRules"
            label-width="100px"
          >
            <el-form-item label="用户名">
              <el-input v-model="profileForm.username" disabled />
              <div class="form-tip">用户名不可修改</div>
            </el-form-item>
            
            <el-form-item label="昵称（真实姓名）" prop="realName">
              <el-input
                v-model="profileForm.realName"
                placeholder="请输入昵称/真实姓名"
                maxlength="50"
                show-word-limit
              />
            </el-form-item>
            
            <el-form-item label="学号/工号" prop="studentId">
              <el-input
                v-model="profileForm.studentId"
                placeholder="请输入学号或工号"
                maxlength="50"
              />
            </el-form-item>
            
            <el-form-item label="邮箱" prop="email">
              <el-input
                v-model="profileForm.email"
                placeholder="请输入邮箱"
                type="email"
              />
            </el-form-item>
            
            <el-form-item label="手机号" prop="phone">
              <el-input
                v-model="profileForm.phone"
                placeholder="请输入手机号"
                maxlength="11"
              />
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" :loading="profileLoading" @click="handleUpdateProfile">
                保存修改
              </el-button>
              <el-button @click="handleResetProfile">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <!-- 修改密码 -->
        <el-card class="password-card">
          <template #header>
            <div class="card-header">
              <span>修改密码</span>
            </div>
          </template>

          <el-form
            ref="passwordFormRef"
            :model="passwordForm"
            :rules="passwordRules"
            label-width="100px"
          >
            <el-form-item label="原密码" prop="oldPassword">
              <el-input
                v-model="passwordForm.oldPassword"
                type="password"
                placeholder="请输入原密码"
                show-password
              />
            </el-form-item>
            
            <el-form-item label="新密码" prop="newPassword">
              <el-input
                v-model="passwordForm.newPassword"
                type="password"
                placeholder="请输入新密码（6-20个字符）"
                show-password
              />
            </el-form-item>
            
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input
                v-model="passwordForm.confirmPassword"
                type="password"
                placeholder="请再次输入新密码"
                show-password
              />
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" :loading="passwordLoading" @click="handleChangePassword">
                修改密码
              </el-button>
              <el-button @click="handleResetPassword">重置</el-button>
            </el-form-item>
            <el-form-item>
              <span class="form-tip">
                忘记原密码？
                <el-link type="primary" :underline="false" @click="showResetRequestDialog = true">
                  向管理员申请重置
                </el-link>
              </span>
            </el-form-item>
          </el-form>
        </el-card>

        <!-- 申请重置密码弹窗 -->
        <el-dialog
          v-model="showResetRequestDialog"
          title="向管理员申请重置密码"
          width="420px"
          @close="resetRequestReason = ''"
        >
          <p class="reset-request-tip">提交后管理员会在后台处理，并将您的密码重置为默认密码（123456），请届时登录并尽快修改。</p>
          <el-input
            v-model="resetRequestReason"
            type="textarea"
            :rows="3"
            placeholder="可选：简要说明原因或备注"
            maxlength="200"
            show-word-limit
          />
          <template #footer>
            <el-button @click="showResetRequestDialog = false">取消</el-button>
            <el-button type="primary" :loading="resetRequestLoading" @click="handleSubmitResetRequest">
              提交申请
            </el-button>
          </template>
        </el-dialog>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { authApi } from '@/api/auth'
import type { User } from '@/types'
import { formatDateTime } from '@/utils/date'
import request from '@/api/request'

const userStore = useUserStore()

const profileFormRef = ref<FormInstance>()
const passwordFormRef = ref<FormInstance>()
const profileLoading = ref(false)
const passwordLoading = ref(false)
const avatarInputRef = ref<HTMLInputElement | null>(null)
const showResetRequestDialog = ref(false)
const resetRequestReason = ref('')
const resetRequestLoading = ref(false)

const userInfo = ref<User | null>(null)

// 头像地址（优先页面 userInfo，其次 store，避免缓存）
const displayAvatarUrl = computed(() => {
  const url = userInfo.value?.avatar || userStore.userInfo?.avatar
  if (!url) return ''
  return url.indexOf('?') > -1 ? url : `${url}?t=${Date.now()}`
})

const profileForm = reactive({
  username: '',
  realName: '',
  studentId: '',
  email: '',
  phone: ''
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 上传配置
const uploadUrl = `${import.meta.env.VITE_API_BASE_URL || 'http://localhost:9003'}/upload/single`
const uploadHeaders = {
  Authorization: `Bearer ${userStore.token}`
}

// 表单验证规则
const profileRules: FormRules = {
  realName: [
    { max: 50, message: '昵称/真实姓名长度不能超过 50 个字符', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

// 自定义验证：确认密码
const validateConfirmPassword = (rule: any, value: string, callback: Function) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const passwordRules: FormRules = {
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

// 加载用户信息（从数据库接口获取并展示）
const loadUserInfo = async () => {
  try {
    const response = await authApi.getUserInfo()
    const data = response.data as any
    // 后端返回 data.userInfo 或直接 data 为用户对象
    const info = data?.userInfo ?? data
    if (response.code === 200 && info) {
      userInfo.value = { ...info, avatar: info.avatar || userStore.userInfo?.avatar }
      profileForm.username = info.username || ''
      profileForm.realName = info.realName || info.nickname || ''
      profileForm.studentId = info.studentId || ''
      profileForm.email = info.email || ''
      profileForm.phone = info.phone || ''
    }
  } catch (error: any) {
    ElMessage.error(error.message || error.msg || '获取用户信息失败')
  }
}

// 更新个人信息
const handleUpdateProfile = async () => {
  if (!profileFormRef.value) return

  await profileFormRef.value.validate(async (valid) => {
    if (!valid) return

    profileLoading.value = true
    try {
      const params = {
        realName: profileForm.realName,
        studentId: profileForm.studentId || undefined,
        email: profileForm.email,
        phone: profileForm.phone
      }

      const response = await authApi.updateProfile(params)
      if (response.code === 200) {
        ElMessage.success('修改成功')
        userStore.updateUserInfo({ realName: profileForm.realName, nickname: profileForm.realName, email: profileForm.email, phone: profileForm.phone })
        loadUserInfo()
      }
    } catch (error: any) {
      ElMessage.error(error.message || '修改失败')
    } finally {
      profileLoading.value = false
    }
  })
}

// 重置个人信息表单
const handleResetProfile = () => {
  if (userInfo.value) {
    const u = userInfo.value as any
    profileForm.realName = u.realName || u.nickname || ''
    profileForm.studentId = u.studentId || ''
    profileForm.email = u.email || ''
    profileForm.phone = u.phone || ''
  }
  profileFormRef.value?.clearValidate()
}

// 修改密码
const handleChangePassword = async () => {
  if (!passwordFormRef.value) return

  await passwordFormRef.value.validate(async (valid) => {
    if (!valid) return

    passwordLoading.value = true
    try {
      const response = await authApi.changePassword({
        oldPassword: passwordForm.oldPassword,
        newPassword: passwordForm.newPassword
      })

      if (response.code === 200) {
        ElMessage.success('密码修改成功，请重新登录')
        // 清空密码表单
        handleResetPassword()
        // 延迟退出登录
        setTimeout(() => {
          userStore.logout()
          window.location.href = '/login'
        }, 1500)
      }
    } catch (error: any) {
      ElMessage.error(error.message || '密码修改失败')
    } finally {
      passwordLoading.value = false
    }
  })
}

// 重置密码表单
const handleResetPassword = () => {
  passwordForm.oldPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
  passwordFormRef.value?.clearValidate()
}

// 提交「向管理员申请重置密码」
const handleSubmitResetRequest = async () => {
  resetRequestLoading.value = true
  try {
    const res = await authApi.requestPasswordReset({ reason: resetRequestReason.value || undefined })
    if (res?.code === 200) {
      ElMessage.success(res.msg || '申请已提交')
      showResetRequestDialog.value = false
    }
  } catch (e: any) {
    ElMessage.error(e?.message || '提交失败')
  } finally {
    resetRequestLoading.value = false
  }
}

// 头像上传前验证
const beforeAvatarUpload = (file: File) => {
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

// 点击整个头像区域时触发文件选择
const triggerAvatarUpload = () => {
  avatarInputRef.value?.click()
}

// 选择文件后上传（与 el-upload 逻辑一致）
const handleAvatarFileChange = async (e: Event) => {
  const target = e.target as HTMLInputElement
  const file = target.files?.[0]
  if (!file) return
  if (!beforeAvatarUpload(file)) {
    target.value = ''
    return
  }
  const formData = new FormData()
  formData.append('file', file)
  formData.append('folder', 'avatar')
  try {
    const res = await request.post(uploadUrl, formData, {
      headers: uploadHeaders
    } as any)
    const response = res as any
    if (response.code !== 200 || !response.data) {
      ElMessage.error(response.message || response.msg || '头像上传失败')
      target.value = ''
      return
    }
    const url = response.data.url || response.data
    if (userInfo.value) {
      userInfo.value.avatar = url
    }
    userStore.updateUserInfo({ avatar: url })
    try {
      await authApi.updateAvatar(url)
      ElMessage.success('头像已更新')
    } catch (saveErr: any) {
      ElMessage.warning('头像已更换显示，但保存到服务器失败。若刷新后头像恢复，请确认数据库 user 表已添加 avatar 列并重启后端。')
    }
  } catch (err: any) {
    const msg = err?.response?.data?.msg || err?.message || '头像上传失败'
    ElMessage.error(msg)
  }
  target.value = ''
}

// 头像上传成功（保留供 el-upload 等复用）
const handleAvatarSuccess = (response: any) => {
  if (response.code === 200 && response.data) {
    ElMessage.success('头像已更新')
    const url = response.data.url || response.data
    if (userInfo.value) {
      userInfo.value.avatar = url
    }
    userStore.updateUserInfo({ avatar: url })
  } else {
    ElMessage.error(response.message || response.msg || '头像上传失败')
  }
}

// 初始化
onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.profile-container {
  max-width: 1400px;
  margin: 0 auto;
}

.reset-request-tip {
  color: var(--el-text-color-secondary);
  font-size: 13px;
  margin: 0 0 12px 0;
  line-height: 1.5;
}

.profile-card,
.edit-card,
.password-card {
  margin-bottom: 20px;
}

.card-header {
  font-weight: 600;
  font-size: 16px;
}

.avatar-section {
  text-align: center;
  padding: 20px 0;
  cursor: pointer;
  border-radius: 8px;
  transition: background-color 0.2s;
}
.avatar-section:hover {
  background-color: rgba(0, 0, 0, 0.02);
}

.avatar-input-hidden {
  position: absolute;
  width: 0;
  height: 0;
  opacity: 0;
  pointer-events: none;
}

.avatar-actions {
  margin-top: 16px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}
.avatar-hint {
  font-size: 12px;
  color: #909399;
}

.user-info {
  margin-top: 20px;
}

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.password-card {
  margin-top: 20px;
}
</style>
