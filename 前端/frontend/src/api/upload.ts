import request from './request'
import type { ApiResponse } from '@/types'

/**
 * 文件上传响应
 */
export interface UploadResponse {
  url: string
  filename: string
  size: number
}

/**
 * 文件上传相关 API
 */
export const uploadApi = {
  /**
   * 单文件上传
   * @param file 文件对象
   * @returns 上传结果
   */
  uploadSingle(file: File): Promise<ApiResponse<UploadResponse>> {
    const formData = new FormData()
    formData.append('file', file)
    
    return request.post('/upload/single', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  },

  /**
   * 多文件上传
   * @param files 文件数组
   * @returns 上传结果
   */
  uploadMultiple(files: File[]): Promise<ApiResponse<UploadResponse[]>> {
    const formData = new FormData()
    files.forEach(file => {
      formData.append('files', file)
    })
    
    return request.post('/upload/multiple', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  }
}



