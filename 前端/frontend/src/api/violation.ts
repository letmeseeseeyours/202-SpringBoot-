import request from './request'
import type { ApiResponse, PageParams, PageResponse } from '@/types'

/**
 * 违规记录
 */
export interface ViolationRecord {
  id?: number
  violationId?: number
  userId: number
  username?: string
  seatId?: number
  seatNumber?: string
  recordId?: number
  violationType: number // 违规类型：1-未签到，2-频繁取消，3-恶意占用，4-其他
  score: number // 扣分
  description: string // 违规描述
  status?: number // 处理状态：0-待处理，1-已处理
  handleTime?: string
  createTime?: string
}

/**
 * 违规统计
 */
export interface ViolationSummary {
  userId: number
  totalScore: number // 累计扣分
  violationCount: number // 违规次数
  isBlacklisted: number // 是否在黑名单：0-否，1-是
}

/**
 * 添加违规记录参数（管理员）
 */
export interface AddViolationParams {
  userId: number
  violationType: number
  score: number
  description: string
  seatId?: number
  recordId?: number
}

/**
 * 违规相关 API
 */
export const violationApi = {
  /**
   * 获取我的违规记录列表
   * @param params 查询参数
   * @returns 违规记录列表
   */
  getMyViolations(params: PageParams & { violationType?: number }): Promise<ApiResponse<PageResponse<ViolationRecord>>> {
    return request.get('/violation/my', { params })
  },

  /**
   * 获取我的违规统计
   * @returns 违规统计信息
   */
  getMyViolationSummary(): Promise<ApiResponse<ViolationSummary>> {
    return request.get('/violation/my/summary')
  },

  /**
   * 获取违规记录列表（管理员）
   * @param params 查询参数
   * @returns 违规记录列表
   */
  getViolationList(params: PageParams & { userId?: number; violationType?: number }): Promise<ApiResponse<PageResponse<ViolationRecord>>> {
    return request.get('/violation/admin/list', params)
  },

  /**
   * 添加违规记录（管理员）
   * @param params 违规记录信息
   * @returns 操作结果
   */
  addViolation(params: AddViolationParams): Promise<ApiResponse<void>> {
    return request.post('/violation/admin/add', params)
  },

  /**
   * 删除违规记录（管理员）
   * @param violationId 违规记录ID
   * @returns 操作结果
   */
  deleteViolation(violationId: number): Promise<ApiResponse<void>> {
    return request.delete(`/violation/admin/${violationId}`)
  },

  /**
   * 获取黑名单用户列表（管理员）
   * @param params 分页参数
   * @returns 黑名单用户列表
   */
  getBlacklistedUsers(params: PageParams): Promise<ApiResponse<PageResponse<any>>> {
    return request.get('/violation/admin/blacklist', params)
  },

  /**
   * 将用户加入黑名单（管理员）
   * @param userId 用户ID
   * @param reason 加入黑名单原因
   * @returns 操作结果
   */
  addToBlacklist(userId: number, reason?: string): Promise<ApiResponse<void>> {
    const queryParams = reason ? `?reason=${encodeURIComponent(reason)}` : ''
    return request.post(`/violation/admin/blacklist/${userId}${queryParams}`, {})
  },

  /**
   * 将用户移出黑名单（管理员）
   * @param userId 用户ID
   * @returns 操作结果
   */
  removeFromBlacklist(userId: number): Promise<ApiResponse<void>> {
    return request.delete(`/violation/admin/blacklist/${userId}`)
  }
}
