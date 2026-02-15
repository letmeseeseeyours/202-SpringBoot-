// API 接口类型定义

declare module '@/types/api' {
  export interface LoginParams {
    username: string
    password: string
  }
  
  export interface RegisterParams {
    username: string
    password: string
    nickname?: string
    email?: string
    phone?: string
  }
  
  export interface SeatQueryParams {
    area?: string
    status?: number
    type?: string
    floor?: number
    startTime?: string
    endTime?: string
    page: number
    pageSize: number
  }
  
  export interface ReservationSubmitParams {
    seatId: number
    date: string
    startTime: string
    endTime: string
  }
  
  export interface CheckinParams {
    recordId?: number
    code?: string
  }
}



