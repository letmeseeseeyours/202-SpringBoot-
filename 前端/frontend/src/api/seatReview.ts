import request from './request'
import type { ApiResponse, PageParams, PageResponse } from '@/types'

/**
 * 座位评价
 */
export interface SeatReview {
  id?: number
  userId: number
  seatId: number
  seatNumber?: string
  rating: number // 评分 1-5
  comment?: string
  images?: string[]
  createTime?: string
}

/**
 * 问题反馈
 */
export interface SeatFeedback {
  id?: number
  userId: number
  seatId: number
  seatNumber?: string
  type: number // 反馈类型：1-设备故障，2-环境问题，3-其他
  content: string
  images?: string[]
  status?: number // 0-待处理，1-处理中，2-已处理
  createTime?: string
}

/**
 * 提交评价参数
 */
export interface SubmitReviewParams {
  seatId: number
  rating: number
  comment?: string
  images?: string[]
}

/**
 * 提交反馈参数
 */
export interface SubmitFeedbackParams {
  seatId: number
  type: number
  content: string
  images?: string[]
}

/**
 * 座位评价相关 API
 */
export const seatReviewApi = {
  /**
   * 提交座位评价
   * @param params 评价参数
   * @returns 评价结果
   */
  submitReview(params: SubmitReviewParams): Promise<ApiResponse<SeatReview>> {
    return request.post('/seat-review/submit', params)
  },

  /**
   * 获取座位评价列表
   * @param seatId 座位ID
   * @param params 分页参数
   * @returns 评价列表
   */
  getReviewList(seatId: number, params: PageParams): Promise<ApiResponse<PageResponse<SeatReview>>> {
    return request.get(`/seat-review/list/${seatId}`, params)
  },

  /**
   * 获取我的评价列表
   * @param params 分页参数
   * @returns 我的评价列表
   */
  getMyReviews(params: PageParams & { seatNumber?: string; rating?: number }): Promise<ApiResponse<PageResponse<SeatReview>>> {
    return request.get('/seat-review/my-reviews', { params })
  },

  /**
   * 提交问题反馈
   * @param params 反馈参数
   * @returns 反馈结果
   */
  submitFeedback(params: SubmitFeedbackParams): Promise<ApiResponse<SeatFeedback>> {
    return request.post('/seat-review/feedback', params)
  },

  /**
   * 获取我的反馈列表
   * @param params 分页参数
   * @returns 反馈列表
   */
  getMyFeedbacks(params: PageParams & { type?: number; status?: number }): Promise<ApiResponse<PageResponse<SeatFeedback>>> {
    const q = new URLSearchParams()
    q.set('page', String(params.page ?? 1))
    q.set('pageSize', String(params.pageSize ?? 10))
    if (params.type != null) q.set('type', String(params.type))
    if (params.status != null) q.set('status', String(params.status))
    return request.get(`/seat-review/my-feedbacks?${q.toString()}`)
  }
}



