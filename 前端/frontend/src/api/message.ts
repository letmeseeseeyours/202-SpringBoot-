import request from './request'
import type { Message, ApiResponse, PageParams, PageResponse } from '@/types'

/**
 * 消息查询参数
 */
export interface MessageQueryParams extends PageParams {
  type?: number
  isRead?: boolean
}

/**
 * 消息相关 API
 */
export const messageApi = {
  /**
   * 获取消息列表
   * @param params 查询参数
   * @returns 消息列表（分页）
   */
  getMessageList(params: MessageQueryParams): Promise<ApiResponse<PageResponse<Message>>> {
    return request.get('/message/list', { params })
  },

  /**
   * 获取未读消息数量（失败时不弹出全局错误，仅用于角标）
   * @returns 未读消息数量
   */
  getUnreadCount(): Promise<ApiResponse<number>> {
    return request.get('/message/unread/count', { skipGlobalError: true } as any)
  },

  /**
   * 标记消息为已读
   * @param messageId 消息ID
   * @returns 操作结果
   */
  markAsRead(messageId: number): Promise<ApiResponse<void>> {
    return request.put(`/message/${messageId}/read`)
  },

  /**
   * 批量标记为已读（标记所有消息为已读）
   * @returns 操作结果
   * 注意：后端不支持指定消息ID，而是标记所有消息为已读
   */
  markAllAsRead(): Promise<ApiResponse<void>> {
    return request.put('/message/read/all', {})
  },

  /**
   * 删除消息
   * @param messageId 消息ID
   * @returns 操作结果
   */
  deleteMessage(messageId: number): Promise<ApiResponse<void>> {
    return request.delete(`/message/${messageId}`)
  },

  /**
   * 批量删除消息
   * @param messageIds 消息ID数组
   * @returns 操作结果
   * 注意：后端没有批量删除接口，这里循环调用单个删除接口
   */
  async deleteMessages(messageIds: number[]): Promise<ApiResponse<void>> {
    const results = await Promise.all(
      messageIds.map(id => this.deleteMessage(id))
    )
    return results[0] || { code: 200, message: '删除成功', data: null }
  },

  /**
   * 给管理员留言（用户端）
   */
  sendToAdmin(data: { title: string; content: string }): Promise<ApiResponse<void>> {
    return request.post('/message/to-admin', data)
  }
}



