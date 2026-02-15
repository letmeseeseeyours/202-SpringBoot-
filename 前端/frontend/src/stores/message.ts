import { defineStore } from 'pinia'
import { ref } from 'vue'
import { messageApi } from '@/api/message'

export const useMessageStore = defineStore('message', () => {
  // 状态
  const unreadCount = ref<number>(0)
  const loading = ref<boolean>(false)

  // Actions
  /**
   * 获取未读消息数量
   */
  const fetchUnreadCount = async () => {
    try {
      const response = await messageApi.getUnreadCount()
      if (response.code === 200) {
        // 后端返回的数据结构可能是 { unreadCount: number } 或直接是 number
        if (typeof response.data === 'object' && response.data !== null && 'unreadCount' in response.data) {
          unreadCount.value = Number(response.data.unreadCount) || 0
        } else {
          unreadCount.value = Number(response.data) || 0
        }
      }
    } catch (error) {
      console.error('获取未读消息数量失败:', error)
      unreadCount.value = 0
    }
  }

  /**
   * 减少未读数量
   */
  const decreaseUnreadCount = (count: number = 1) => {
    unreadCount.value = Math.max(0, unreadCount.value - count)
  }

  /**
   * 增加未读数量
   */
  const increaseUnreadCount = (count: number = 1) => {
    unreadCount.value += count
  }

  /**
   * 重置未读数量
   */
  const resetUnreadCount = () => {
    unreadCount.value = 0
  }

  return {
    // 状态
    unreadCount,
    loading,
    // Actions
    fetchUnreadCount,
    decreaseUnreadCount,
    increaseUnreadCount,
    resetUnreadCount
  }
})



