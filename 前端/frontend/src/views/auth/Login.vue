<template>
  <div class="login-container">
    <div class="login-box">
      <h2 class="login-title">智能自习室管理系统</h2>
      <el-form
        ref="loginFormRef"
        :model="loginForm"
        :rules="loginRules"
        label-width="80px"
        @submit.prevent="handleLogin"
      >
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="请输入用户名"
            prefix-icon="User"
            clearable
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            prefix-icon="Lock"
            show-password
            clearable
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            :loading="loading"
            class="login-btn"
            @click="handleLogin"
          >
            {{ loading ? '登录中...' : '登录' }}
          </el-button>
        </el-form-item>
        <el-form-item>
          <div class="login-footer">
            <el-link type="primary" @click="$router.push('/register')">
              还没有账号？立即注册
            </el-link>
          </div>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, nextTick } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { authApi } from '@/api/auth'
import type { LoginParams } from '@/api/auth'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loginFormRef = ref<FormInstance>()
const loading = ref(false)

const loginForm = reactive<LoginParams>({
  username: '',
  password: ''
})

const loginRules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  if (!loginFormRef.value) return

  await loginFormRef.value.validate(async (valid) => {
    if (!valid) return

    loading.value = true
    try {
      const response = await authApi.login(loginForm)
      
      if (response.code === 200 && response.data) {
        // 后端返回：data.token 和 data.userInfo（用户对象含 userId, username, role 等）
        const token = response.data.token
        const userInfo = response.data.userInfo || response.data.user
        if (!token) {
          throw new Error('登录失败：未获取到Token')
        }
        if (!userInfo) {
          throw new Error('登录失败：未获取到用户信息')
        }
        // 确保存入 store 的对象包含 role（管理员判断用）
        const info = {
          userId: userInfo.userId ?? userInfo.id,
          username: userInfo.username,
          realName: userInfo.realName,
          nickname: userInfo.nickname,
          studentId: userInfo.studentId,
          phone: userInfo.phone,
          email: userInfo.email,
          role: userInfo.role,
          status: userInfo.status
        }
        userStore.login(token, info)
        
        console.log('登录成功，用户角色:', info.role, '是否管理员:', userStore.isAdmin)
        
        ElMessage.success('登录成功！')
        
        // 等待状态更新后再跳转
        await nextTick()
        
        // 跳转到之前访问的页面或首页
        const redirect = (route.query.redirect as string) || '/home'
        console.log('准备跳转到:', redirect)
        
        router.push(redirect).catch((err) => {
          console.error('路由跳转失败:', err)
          // 如果跳转失败，尝试直接跳转
          window.location.href = redirect
        })
      }
    } catch (error: any) {
      ElMessage.error(error.message || '登录失败，请检查用户名和密码')
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.login-box {
  width: 100%;
  max-width: 400px;
  padding: 40px;
  background-color: white;
  border-radius: 12px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
}

.login-title {
  text-align: center;
  margin-bottom: 30px;
  color: #409eff;
  font-size: 24px;
  font-weight: 600;
}

.login-btn {
  width: 100%;
  height: 42px;
  font-size: 16px;
}

.login-footer {
  width: 100%;
  text-align: center;
}
</style>
