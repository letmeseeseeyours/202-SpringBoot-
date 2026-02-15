import axios, { AxiosInstance, AxiosRequestConfig, AxiosResponse, AxiosError } from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import router from '@/router'
import type { ApiResponse } from '@/types'

// Token 配置
// 如果后端不需要 Bearer 前缀，将 USE_BEARER_PREFIX 设置为 false
const USE_BEARER_PREFIX = true
// 如果后端使用不同的 Header 名称，可以修改这里
const TOKEN_HEADER_NAME = 'Authorization'

// 创建 axios 实例
const service: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:9003',
  timeout: 10000, // 请求超时时间
  headers: {
    'Content-Type': 'application/json;charset=UTF-8'
  }
})

// 请求拦截器
service.interceptors.request.use(
  (config: any) => {
    if (!config.headers) {
      config.headers = {}
    }
    // 上传文件时必须是 multipart/form-data，不能带 application/json，否则服务端解析失败
    if (config.data && typeof FormData !== 'undefined' && config.data instanceof FormData) {
      delete config.headers['Content-Type']
    }

    // 从 localStorage 获取 token
    const token = localStorage.getItem('token')
    
    if (token) {
      // 清理 token 中的空格和换行符
      const cleanToken = token.trim()
      
      // 根据配置添加 token 到请求头
      if (USE_BEARER_PREFIX) {
        config.headers[TOKEN_HEADER_NAME] = `Bearer ${cleanToken}`
      } else {
        config.headers[TOKEN_HEADER_NAME] = cleanToken
      }
      
      // 调试日志（开发环境）
      if (import.meta.env.DEV) {
        console.log('请求拦截器 - 添加 Token:', {
          url: config.url,
          method: config.method,
          hasToken: !!token,
          tokenLength: cleanToken.length,
          header: config.headers['Authorization']?.substring(0, 20) + '...'
        })
      }
    } else {
      console.warn('请求拦截器 - 未找到 Token:', config.url)
    }
    
    return config
  },
  (error: AxiosError) => {
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  (response: AxiosResponse<ApiResponse>) => {
    const res = response.data
    
    // 如果返回的状态码不是 200，则认为是错误
    if (res.code !== 200) {
      ElMessage.error(res.message || '请求失败')
      
      // 401: Token 过期或未登录
      if (res.code === 401) {
        // 清除 token 和用户信息
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        
        // 跳转到登录页
        ElMessageBox.confirm('登录状态已过期，请重新登录', '提示', {
          confirmButtonText: '重新登录',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          router.push({
            path: '/login',
            query: { redirect: router.currentRoute.value.fullPath }
          })
        })
      }
      
      return Promise.reject(new Error(res.message || '请求失败'))
    } else {
      return res
    }
  },
  (error: AxiosError) => {
    // 未读数量等非关键请求失败时不弹出全局错误，仅静默处理
    const skipGlobalError = (error.config as any)?.skipGlobalError === true
    if (skipGlobalError) {
      return Promise.reject(error)
    }
    
    let message = '请求失败'
    
    if (error.response) {
      const status = error.response.status
      const responseData = error.response.data as any
      message = responseData?.msg || responseData?.message || message
      // 开发环境仅对非业务预期错误打日志，避免 400/403 等刷屏
      if (import.meta.env.DEV && status >= 500) {
        console.error('API 错误:', status, error.config?.url, responseData)
      }
      
      switch (status) {
        case 400:
          message = responseData?.msg || responseData?.message || '请求参数错误'
          break
        case 401:
          message = responseData?.message || '未授权，请重新登录'
          
          // 检查是否是登录接口（登录接口返回 401 不应该清除 token）
          const isLoginRequest = error.config?.url?.includes('/auth/login')
          
          if (!isLoginRequest) {
            console.warn('401 错误 - 清除 Token 并跳转登录页')
            // 清除 token 和用户信息
            localStorage.removeItem('token')
            localStorage.removeItem('userInfo')
            
            // 延迟跳转，避免重复提示
            setTimeout(() => {
              router.push({
                path: '/login',
                query: { redirect: router.currentRoute.value.fullPath }
              })
            }, 1000)
          }
          break
        case 403:
          message = responseData?.msg || responseData?.message || '拒绝访问'
          break
        case 404:
          message = '请求的资源不存在'
          break
        case 500:
          message = responseData?.msg || responseData?.message || '服务器内部错误'
          break
        case 502:
          message = '网关错误'
          break
        case 503:
          message = '服务不可用'
          break
        case 504:
          message = '网关超时'
          break
        default:
          message = `请求失败 (${status})`
      }
    } else if (error.request) {
      message = '网络连接失败，请检查网络'
    } else {
      message = error.message || '请求失败'
    }
    
    ElMessage.error(message)
    return Promise.reject(error)
  }
)

// 导出封装的请求方法
export default service

// 导出常用的请求方法
export const get = <T = any>(url: string, params?: any): Promise<ApiResponse<T>> => {
  return service.get(url, { params })
}

export const post = <T = any>(url: string, data?: any): Promise<ApiResponse<T>> => {
  return service.post(url, data)
}

export const put = <T = any>(url: string, data?: any): Promise<ApiResponse<T>> => {
  return service.put(url, data)
}

export const del = <T = any>(url: string, params?: any): Promise<ApiResponse<T>> => {
  return service.delete(url, { params })
}



