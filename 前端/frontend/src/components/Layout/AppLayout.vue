<template>
  <div class="app-layout">
    <!-- 头部导航 -->
    <header class="app-header">
      <div class="header-content">
        <h1 class="logo" @click="$router.push('/home')">智能自习室管理系统</h1>
        <div class="header-right">
          <el-button
            v-if="!userStore.isAdmin"
            type="text"
            :icon="CircleCheck"
            @click="$router.push('/checkin')"
            class="header-nav-btn"
          >
            签到
          </el-button>
          <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="message-badge">
            <el-button
              type="text"
              :icon="Bell"
              @click="$router.push('/message')"
            >
              消息中心
            </el-button>
          </el-badge>
          <el-dropdown @command="handleCommand">
            <span class="user-dropdown">
              <el-avatar :size="32" :src="userStore.userInfo?.avatar">
                {{ userStore.nickname.charAt(0).toUpperCase() }}
              </el-avatar>
              <span class="username">{{ userStore.nickname }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="home">
                  <el-icon><HomeFilled /></el-icon> 首页
                </el-dropdown-item>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon> 个人中心
                </el-dropdown-item>
                <el-dropdown-item command="reservation">
                  <el-icon><Calendar /></el-icon> 我的预约
                </el-dropdown-item>
                <el-dropdown-item command="checkin">
                  <el-icon><CircleCheck /></el-icon> 签到
                </el-dropdown-item>
                <el-dropdown-item command="violations">
                  <el-icon><Warning /></el-icon> 我的违规
                </el-dropdown-item>
                <el-dropdown-item command="reviews">
                  <el-icon><Star /></el-icon> 我的评价
                </el-dropdown-item>
                <el-dropdown-item command="feedback">
                  <el-icon><ChatDotRound /></el-icon> 我的反馈
                </el-dropdown-item>
                <el-dropdown-item v-if="userStore.isAdmin" command="admin" divided>
                  <el-icon><Setting /></el-icon> 管理后台
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon> 退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </header>

    <!-- 主要内容区域 -->
    <main class="app-main">
      <!-- 管理端导航菜单 -->
      <el-menu
        v-if="userStore.isAdmin && isAdminRoute"
        mode="horizontal"
        :default-active="activeMenu"
        class="admin-menu"
        @select="handleMenuSelect"
      >
        <el-menu-item index="/admin/seats">
          <el-icon><Grid /></el-icon>
          <span>座位管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/reservations">
          <el-icon><Calendar /></el-icon>
          <span>预约管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/users">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/password-reset-requests">
          <el-icon><Key /></el-icon>
          <span>重置密码申请</span>
        </el-menu-item>
        <el-menu-item index="/admin/statistics">
          <el-icon><DataAnalysis /></el-icon>
          <span>数据统计</span>
        </el-menu-item>
        <el-menu-item index="/admin/violations">
          <el-icon><Warning /></el-icon>
          <span>违规管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/reviews">
          <el-icon><Star /></el-icon>
          <span>评价管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/operation-logs">
          <el-icon><Document /></el-icon>
          <span>操作日志</span>
        </el-menu-item>
        <el-menu-item index="/admin/config">
          <el-icon><Setting /></el-icon>
          <span>配置管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/study-rooms">
          <el-icon><Location /></el-icon>
          <span>自习室位置</span>
        </el-menu-item>
      </el-menu>
      
      <div :class="{ 'content-wrapper': isAdminRoute }">
        <router-view />
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import {
  Bell,
  User,
  Calendar,
  Setting,
  SwitchButton,
  ArrowDown,
  Grid,
  DataAnalysis,
  Warning,
  Star,
  Document,
  HomeFilled,
  ChatDotRound,
  CircleCheck,
  Key,
  Location
} from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { useMessageStore } from '@/stores/message'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const messageStore = useMessageStore()

// 未读消息数量
const unreadCount = computed(() => messageStore.unreadCount)

const handleCommand = (command: string) => {
  switch (command) {
    case 'home':
      router.push('/home')
      break
    case 'profile':
      router.push('/profile')
      break
    case 'reservation':
      router.push('/reservation')
      break
    case 'checkin':
      router.push('/checkin')
      break
    case 'violations':
      router.push('/violations')
      break
    case 'reviews':
      router.push('/reviews')
      break
    case 'feedback':
      router.push('/feedback')
      break
    case 'admin':
      router.push('/admin')
      break
    case 'logout':
      handleLogout()
      break
  }
}

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    userStore.logout()
    messageStore.resetUnreadCount()
    router.push('/login')
  })
}

// 监听路由变化，当进入消息页面时刷新未读数量
watch(() => route.path, (newPath) => {
  if (newPath === '/message') {
    messageStore.fetchUnreadCount()
  }
})

// 判断是否为管理端路由
const isAdminRoute = computed(() => {
  return route.path.startsWith('/admin')
})

// 当前激活的菜单
const activeMenu = computed(() => {
  return route.path
})

// 菜单选择
const handleMenuSelect = (index: string) => {
  router.push(index)
}

// 组件挂载时获取未读消息数量
onMounted(() => {
  messageStore.fetchUnreadCount()
})
</script>

<style scoped>
.app-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.app-header {
  background-color: #409eff;
  color: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 1000;
}

.header-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 20px;
  height: 60px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.logo {
  font-size: 20px;
  font-weight: 600;
  margin: 0;
  color: white;
  cursor: pointer;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.header-nav-btn,
.message-badge :deep(.el-button) {
  color: white;
}

.user-dropdown {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 12px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.user-dropdown:hover {
  background-color: rgba(255, 255, 255, 0.1);
}

.username {
  font-size: 14px;
  color: white;
}

.app-main {
  flex: 1;
  padding: 0;
  background-color: #f5f7fa;
  min-height: calc(100vh - 60px);
}

.admin-menu {
  background-color: white;
  border-bottom: 1px solid #e6e6e6;
  padding: 0 20px;
}

.content-wrapper {
  padding: 20px;
}
</style>

