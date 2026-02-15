import request from './request'
import type { Reservation, ApiResponse, PageParams, PageResponse } from '@/types'

/**
 * 提交预约参数
 */
export interface ReservationSubmitParams {
  seatId: number
  date: string
  startTime: string
  endTime: string
}

/**
 * 预约查询参数
 */
export interface ReservationQueryParams extends PageParams {
  status?: number
  startDate?: string
  endDate?: string
}

/**
 * 签到参数
 */
export interface CheckinParams {
  recordId?: number
  code?: string
}

/**
 * 预约相关 API
 */
export const reservationApi = {
  /**
   * 提交预约
   * @param params 预约参数
   * @returns 预约结果
   * 修复：后端使用 @RequestParam，需要使用 URL 查询参数
   */
  submitReservation(params: ReservationSubmitParams): Promise<ApiResponse<Reservation>> {
    // ✅ 修复：使用 URL 查询参数，因为后端使用 @RequestParam
    const queryParams = new URLSearchParams()
    queryParams.append('seatId', params.seatId.toString())
    queryParams.append('startTime', params.startTime)
    queryParams.append('endTime', params.endTime)
    
    console.log('预约请求参数:', {
      seatId: params.seatId,
      startTime: params.startTime,
      endTime: params.endTime,
      url: `/reservation/submit?${queryParams.toString()}`
    })
    
    return request.post(`/reservation/submit?${queryParams.toString()}`, {})
  },

  /**
   * 获取我的预约列表
   * @param params 查询参数
   * @returns 预约列表（分页）
   */
  getMyReservations(params: ReservationQueryParams): Promise<ApiResponse<PageResponse<Reservation>>> {
    return request.get('/reservation/user', params)
  },

  /**
   * 获取预约详情
   * @param recordId 预约记录ID
   * @returns 预约详情
   * 注意：后端没有单独的详情API，直接返回列表中的数据
   */
  getReservationDetail(recordId: number): Promise<ApiResponse<Reservation>> {
    // 后端没有单独的详情API，这个函数仅用于类型兼容
    // 实际应该使用列表数据
    return Promise.resolve({
      code: 200,
      msg: 'success',
      data: {} as Reservation
    })
  },

  /**
   * 生成签到二维码
   * @param recordId 预约记录ID
   * @returns 二维码信息（包含二维码图片、签到码等）
   */
  generateCheckInQrCode(recordId: number): Promise<ApiResponse<{ qrCode: string; qrUrl: string; qrCodeImage?: string; recordId: number; expireTime: number }>> {
    return request.get(`/reservation/checkin/qrcode?recordId=${recordId}`)
  },

  /**
   * 取消预约
   * @param recordId 预约记录ID
   * @returns 取消结果
   * 注意：后端使用 @RequestParam
   */
  cancelReservation(recordId: number): Promise<ApiResponse<void>> {
    // 后端使用 @RequestParam，需要将参数转换为 URL 参数
    return request.post(`/reservation/cancel?recordId=${recordId}`, {})
  },

  /**
   * 按钮签到
   * @param recordId 预约记录ID
   * @returns 签到结果
   * 注意：后端使用 @RequestParam
   */
  checkin(recordId: number): Promise<ApiResponse<void>> {
    // 后端使用 @RequestParam，需要将参数转换为 URL 参数
    return request.post(`/reservation/checkin?recordId=${recordId}`, {})
  },

  /**
   * 二维码签到
   * @param code 签到码（二维码内容）
   * @returns 签到结果
   */
  checkinByQrcode(code: string): Promise<ApiResponse<void>> {
    return request.post(`/reservation/checkin/qrcode?qrCodeContent=${encodeURIComponent(code)}`, {})
  },

  /** 【新增】获取限时单次签到码（仅在开始前10分钟至开始后15分钟内有效，含水印信息） */
  getSignCode(recordId: number): Promise<ApiResponse<{ recordId: number; signCode: string; expireAt: string; realName: string; studentId: string; displayTime: string }>> {
    return request.get(`/reservation/checkin/sign-code?recordId=${recordId}`)
  },

  /** 【新增】带位置验证的签到：签到码 + 经纬度或手动选择自习室 */
  checkinWithLocation(params: { recordId: number; signCode: string; latitude?: number; longitude?: number; manualRoomId?: number }): Promise<ApiResponse<void>> {
    return request.post('/reservation/checkin/verify', params)
  },

  /** 【新增】获取自习室列表（签到页手动选择、管理员配置） */
  getStudyRooms(): Promise<ApiResponse<{ list: { id: number; name: string; latitude: number; longitude: number }[] }>> {
    return request.get('/reservation/study-rooms')
  },

  /**
   * 个性化预约时段推荐（首页用）
   * @param date 预约日期 yyyy-MM-dd，不传则用当天
   */
  getSlotRecommendation(date?: string): Promise<ApiResponse<{ recommendation: SlotRecommendation }>> {
    const params = date ? { date } : {}
    return request.get('/reservation/recommendation/slot', params)
  }
}

/** 时段推荐结果 */
export interface SlotRecommendation {
  type: 'personalized' | 'global'
  message: string
  slot?: { startTime: string; endTime: string; label: string }
  freeCount?: number
  full?: boolean
}



