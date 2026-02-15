// 用户相关类型
export interface User {
  id?: number
  userId?: number
  username: string
  password?: string
  nickname?: string
  realName?: string
  studentId?: string
  email?: string
  phone?: string
  avatar?: string
  role: number // 0-普通用户，1-管理员
  status?: number
  createTime?: string
}

// 座位相关类型（与后端 seat 表一致：seatType 0-普通座位，1-带电源座位，2-静音区座位）
export interface Seat {
  id?: number
  seatId?: number
  seatNumber: string
  area: string
  floor: number
  type?: string
  seatType?: number // 0-普通座位，1-带电源座位，2-静音区座位
  status: number // 0-空闲，1-已预约，2-维护中
  description?: string
  image?: string
}

// 预约相关类型（与后端一致：recordId 为主键，checkInTime 签到时间）
export interface Reservation {
  id?: number
  recordId?: number
  userId: number
  seatId: number
  seatNumber?: string
  area?: string
  date?: string
  startTime: string
  endTime: string
  timeSlot?: string
  status: number // 0-正常，1-已取消，2-已过期，3-已签到
  checkinTime?: string
  checkInTime?: string
  checkinCode?: string
  createTime?: string
}

// API 响应类型
export interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
}

// 分页参数
export interface PageParams {
  page: number
  pageSize: number
}

// 分页响应
export interface PageResponse<T> {
  list: T[]
  total: number
  page: number
  pageSize: number
}

// 消息类型
export interface Message {
  id: number
  messageId?: number
  userId?: number
  title: string
  content: string
  type: number
  isRead: boolean
  /** 是否置顶公告（1-是，仅一条，不可删除） */
  isTop?: number
  createTime: string
}

// WebSocket 消息类型
export interface WebSocketMessage {
  seatId: number
  status: number
  message: string
}



