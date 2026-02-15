import request from './request'
import type { User, ApiResponse } from '@/types'

/**
 * 登录参数
 */
export interface LoginParams {
  username: string
  password: string
}

/**
 * 注册参数
 */
export interface RegisterParams {
  username: string
  password: string
  nickname?: string
  email?: string
  phone?: string
}

/**
 * 登录响应
 */
export interface LoginResponse {
  token: string
  user: User
}

/**
 * 修改密码参数
 */
export interface ChangePasswordParams {
  oldPassword: string
  newPassword: string
}

/**
 * 用户认证相关 API
 */
export const authApi = {
  /**
   * 用户登录
   * @param params 登录参数
   * @returns 登录响应（包含 token 和用户信息）
   */
  login(params: LoginParams): Promise<ApiResponse<LoginResponse>> {
    return request.post('/auth/login', params)
  },

  /**
   * 用户注册
   * @param params 注册参数
   * @returns 注册响应
   */
  register(params: RegisterParams): Promise<ApiResponse<User>> {
    return request.post('/auth/register', params)
  },

  /**
   * 获取当前用户信息
   * @returns 用户信息
   */
  getUserInfo(): Promise<ApiResponse<User>> {
    return request.get('/auth/user/info')
  },

  /**
   * 修改个人信息
   * @param params 用户信息
   * @returns 更新后的用户信息
   */
  updateProfile(params: Partial<User>): Promise<ApiResponse<User>> {
    return request.put('/auth/user/profile', params)
  },

  /**
   * 修改密码
   * @param params 密码参数
   * @returns 修改结果
   */
  changePassword(params: ChangePasswordParams): Promise<ApiResponse<void>> {
    return request.put('/auth/user/password', params)
  },

  /**
   * 申请重置密码（忘记原密码时向管理员申请）
   * @param params 可选 reason 说明
   */
  requestPasswordReset(params?: { reason?: string }): Promise<ApiResponse<void>> {
    return request.post('/auth/password-reset-request', params || {})
  },

  /**
   * 更新用户头像（将上传返回的 URL 写入数据库，刷新/重登后仍保留）
   */
  updateAvatar(avatarUrl: string): Promise<ApiResponse<void>> {
    return request.put('/auth/user/avatar', { avatar: avatarUrl })
  }
}



