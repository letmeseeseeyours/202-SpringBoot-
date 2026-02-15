import request from './request'
import type { Seat, ApiResponse, PageParams, PageResponse } from '@/types'

/**
 * 座位查询参数
 */
export interface SeatQueryParams extends PageParams {
  date?: string
  area?: string
  status?: number | null
  type?: string
  floor?: number | null
  startTime?: string
  endTime?: string
}

/**
 * 座位相关 API
 */
export const seatApi = {
  /**
   * 查询可用座位
   * @param params 查询参数
   * @returns 座位列表（分页）
   */
  getSeats(params: SeatQueryParams): Promise<ApiResponse<PageResponse<Seat>>> {
    // ✅ 修复：GET请求参数必须放在 config.params 中，这样axios会自动拼接到URL的query string
    return request.get('/reservation/seats', { params })
  },

  /**
   * 获取座位详情
   * @param seatId 座位ID
   * @returns 座位详情
   */
  getSeatDetail(seatId: number): Promise<ApiResponse<Seat>> {
    return request.get(`/reservation/seats/${seatId}`)
  }
}

