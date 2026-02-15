import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { User } from '@/types'
import { getToken, setToken, removeToken, getUserInfo, setUserInfo, removeUserInfo } from '@/utils/auth'

export const useUserStore = defineStore('user', () => {
  // 状态
  const token = ref<string | null>(getToken())
  const userInfo = ref<User | null>(getUserInfo())

  // 计算属性
  const isLogin = computed(() => !!token.value)
  // 兼容 role 为数字 1 或字符串 "1"（接口有时会返回字符串）
  const isAdmin = computed(() => Number(userInfo.value?.role) === 1)
  const username = computed(() => userInfo.value?.username || '')
  const nickname = computed(() => userInfo.value?.realName || userInfo.value?.nickname || userInfo.value?.username || '')

  // Actions
  /**
   * 设置 Token
   */
  const setTokenValue = (newToken: string) => {
    token.value = newToken
    setToken(newToken)
  }

  /**
   * 设置用户信息
   */
  const setUserInfoValue = (info: User) => {
    userInfo.value = info
    setUserInfo(info)
  }

  /**
   * 登录
   */
  const login = (newToken: string, info: User) => {
    setTokenValue(newToken)
    setUserInfoValue(info)
  }

  /**
   * 退出登录
   */
  const logout = () => {
    token.value = null
    userInfo.value = null
    removeToken()
    removeUserInfo()
  }

  /**
   * 更新用户信息
   */
  const updateUserInfo = (info: Partial<User>) => {
    if (userInfo.value) {
      userInfo.value = { ...userInfo.value, ...info }
      setUserInfo(userInfo.value)
    }
  }

  // 初始化时从 localStorage 恢复状态
  if (token.value && userInfo.value) {
    // 状态已恢复
  }

  return {
    // 状态
    token,
    userInfo,
    // 计算属性
    isLogin,
    isAdmin,
    username,
    nickname,
    // Actions
    login,
    logout,
    updateUserInfo,
    setTokenValue,
    setUserInfoValue
  }
})



