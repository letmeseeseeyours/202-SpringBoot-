import request from './request'
import type { Seat, User, Reservation, ApiResponse, PageParams, PageResponse } from '@/types'

/**
 * 座位管理查询参数
 */
export interface AdminSeatQueryParams extends PageParams {
  area?: string
  status?: number
  type?: string
  floor?: number
}

/**
 * 用户管理查询参数
 */
export interface AdminUserQueryParams extends PageParams {
  username?: string
  role?: number
  status?: number
}

/**
 * 预约管理查询参数
 */
export interface AdminReservationQueryParams extends PageParams {
  username?: string
  seatId?: number
  status?: number
  startDate?: string
  endDate?: string
}

/**
 * 管理端相关 API
 */
export const adminApi = {
  // ========== 座位管理 ==========
  /**
   * 获取座位列表
   */
  getSeats(params: AdminSeatQueryParams): Promise<ApiResponse<PageResponse<Seat>>> {
    return request.get('/admin/seats', { params })
  },

  /**
   * 添加座位
   */
  addSeat(params: Partial<Seat>): Promise<ApiResponse<Seat>> {
    return request.post('/admin/seats', params)
  },

  /**
   * 更新座位
   */
  updateSeat(seatId: number, params: Partial<Seat>): Promise<ApiResponse<Seat>> {
    return request.put(`/admin/seats/${seatId}`, params)
  },

  /**
   * 删除座位
   */
  deleteSeat(seatId: number): Promise<ApiResponse<void>> {
    return request.delete(`/admin/seats/${seatId}`)
  },

  /**
   * 批量删除座位
   */
  deleteSeats(seatIds: number[]): Promise<ApiResponse<void>> {
    return request.post('/admin/seats/batch-delete', { seatIds })
  },

  // ========== 用户管理 ==========
  /**
   * 获取用户列表
   */
  getUsers(params: AdminUserQueryParams): Promise<ApiResponse<PageResponse<User>>> {
    return request.get('/admin/users', { params })
  },

  /**
   * 重置用户密码
   */
  resetPassword(userId: number): Promise<ApiResponse<void>> {
    return request.put(`/admin/users/${userId}/reset-password`)
  },

  /**
   * 更新用户状态
   */
  updateUserStatus(userId: number, status: number): Promise<ApiResponse<void>> {
    return request.put(`/admin/users/${userId}/status`, { status })
  },

  // ========== 重置密码申请（用户忘记原密码时提交，管理员在此处理） ==========
  /**
   * 待处理的重置密码申请列表
   */
  getPasswordResetRequests(): Promise<ApiResponse<{ list: any[] }>> {
    return request.get('/admin/password-reset-requests')
  },

  /**
   * 重置该申请对应用户的密码并标记申请已处理
   */
  resetAndProcessPasswordRequest(id: number): Promise<ApiResponse<void>> {
    return request.put(`/admin/password-reset-requests/${id}/reset-and-process`)
  },

  /**
   * 仅标记申请已处理（不重置密码）
   */
  dismissPasswordResetRequest(id: number): Promise<ApiResponse<void>> {
    return request.put(`/admin/password-reset-requests/${id}/dismiss`)
  },

  // ========== 预约管理 ==========
  /**
   * 获取预约列表
   */
  getReservations(params: AdminReservationQueryParams): Promise<ApiResponse<PageResponse<Reservation>>> {
    return request.get('/admin/reservations', { params })
  },

  /**
   * 管理员取消预约
   */
  cancelReservation(recordId: number): Promise<ApiResponse<void>> {
    return request.post(`/admin/reservations/${recordId}/cancel`)
  },

  // ========== 违规管理 ==========
  /**
   * 获取违规列表
   */
  getViolations(params: PageParams & { userId?: number; type?: number; status?: number }): Promise<ApiResponse<PageResponse<any>>> {
    return request.get('/admin/violations', { params })
  },

  /**
   * 处理违规
   */
  handleViolation(violationId: number, action: string): Promise<ApiResponse<void>> {
    return request.post(`/admin/violations/${violationId}/handle`, { action })
  },

  /**
   * 黑名单列表（分页）
   */
  getBlacklist(params: { page?: number; pageSize?: number }): Promise<ApiResponse<PageResponse<any>>> {
    return request.get('/admin/violations/blacklist', { params })
  },

  /**
   * 解除黑名单
   */
  clearBlacklist(userId: number): Promise<ApiResponse<void>> {
    return request.put(`/admin/violations/blacklist/${userId}/clear`)
  },

  // ========== 座位评价管理 ==========
  /**
   * 获取评价列表
   */
  getReviews(params: PageParams & { seatId?: number; rating?: number }): Promise<ApiResponse<PageResponse<any>>> {
    return request.get('/admin/reviews', { params })
  },

  /**
   * 删除评价
   */
  deleteReview(reviewId: number): Promise<ApiResponse<void>> {
    return request.delete(`/admin/reviews/${reviewId}`)
  },

  // ========== 操作日志 ==========
  /**
   * 获取操作日志列表
   */
  getOperationLogs(params: PageParams & { operatorId?: number; operationType?: string; module?: string; startTime?: string; endTime?: string; startDate?: string; endDate?: string }): Promise<ApiResponse<PageResponse<any>>> {
    return request.get('/admin/operation-logs', { params })
  },

  /**
   * 获取操作日志详情
   */
  getOperationLogDetail(logId: number): Promise<ApiResponse<{ log: any }>> {
    return request.get(`/admin/operation-logs/${logId}`)
  },

  // ========== 配置管理 ==========
  /**
   * 获取配置列表
   */
  getConfigs(): Promise<ApiResponse<any[]>> {
    return request.get('/admin/config')
  },

  /**
   * 更新配置（按 key 更新值）
   */
  updateConfig(key: string, value: string): Promise<ApiResponse<void>> {
    return request.put(`/admin/config/${key}`, { value })
  },

  /**
   * 新增配置
   */
  addConfig(params: { configKey: string; configName: string; configValue: string; configType: string; isEnabled: number; remark?: string }): Promise<ApiResponse<void>> {
    return request.post('/admin/config/add', params)
  },

  /**
   * 删除配置（按 configId）
   */
  deleteConfig(configId: number): Promise<ApiResponse<void>> {
    return request.delete(`/admin/config/${configId}`)
  },

  /** 【新增】自习室位置配置（签到位置验证用） */
  getStudyRooms(): Promise<ApiResponse<{ list: { id: number; name: string; latitude: number; longitude: number }[] }>> {
    return request.get('/admin/study-rooms')
  },
  updateStudyRoom(id: number, params: { name?: string; latitude?: number; longitude?: number }): Promise<ApiResponse<void>> {
    return request.put(`/admin/study-rooms/${id}`, params)
  },

  // ========== 用户留言（管理员回复） ==========
  /**
   * 用户留言列表（分页）
   */
  getInboxList(params: { page?: number; pageSize?: number }): Promise<ApiResponse<PageResponse<any>>> {
    return request.get('/admin/inbox', { params })
  },

  /**
   * 回复用户留言
   */
  replyInbox(id: number, content: string): Promise<ApiResponse<void>> {
    return request.post(`/admin/inbox/${id}/reply`, { content })
  },

  // ========== 发布公告 ==========
  /**
   * 发布公告（向所有用户发送，学生端消息中心置顶显示）
   */
  publishAnnouncement(params: { title: string; content: string }): Promise<ApiResponse<void>> {
    return request.post('/admin/announcement', params)
  }
}


