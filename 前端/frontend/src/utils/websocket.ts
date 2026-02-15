import type { WebSocketMessage } from '@/types'

/**
 * WebSocket 连接状态
 */
export enum WebSocketStatus {
  CONNECTING = 'CONNECTING',
  CONNECTED = 'CONNECTED',
  DISCONNECTED = 'DISCONNECTED',
  RECONNECTING = 'RECONNECTING',
  ERROR = 'ERROR'
}

/**
 * WebSocket 配置选项
 */
export interface WebSocketOptions {
  /** 区域ID（区域名称） */
  areaId: string
  /** 连接地址（可选，默认使用配置的地址） */
  url?: string
  /** 自动重连（默认 true） */
  autoReconnect?: boolean
  /** 重连间隔（毫秒，默认 3000） */
  reconnectInterval?: number
  /** 最大重连次数（默认 5） */
  maxReconnectAttempts?: number
  /** 连接成功回调 */
  onOpen?: () => void
  /** 连接关闭回调 */
  onClose?: () => void
  /** 错误回调 */
  onError?: (error: Event) => void
  /** 消息接收回调 */
  onMessage?: (message: WebSocketMessage) => void
}

/**
 * WebSocket 连接类
 */
export class WebSocketClient {
  private ws: WebSocket | null = null
  private options: Required<Omit<WebSocketOptions, 'url'>> & Pick<WebSocketOptions, 'url'>
  private status: WebSocketStatus = WebSocketStatus.DISCONNECTED
  private reconnectAttempts = 0
  private reconnectTimer: number | null = null
  private heartbeatTimer: number | null = null
  private readonly heartbeatInterval = 30000 // 30秒心跳

  constructor(options: WebSocketOptions) {
    this.options = {
      areaId: options.areaId,
      url: options.url,
      autoReconnect: options.autoReconnect ?? true,
      reconnectInterval: options.reconnectInterval ?? 3000,
      maxReconnectAttempts: options.maxReconnectAttempts ?? 5,
      onOpen: options.onOpen ?? (() => {}),
      onClose: options.onClose ?? (() => {}),
      onError: options.onError ?? (() => {}),
      onMessage: options.onMessage ?? (() => {})
    }
  }

  /**
   * 获取 WebSocket 连接地址
   */
  private getWebSocketUrl(): string {
    if (this.options.url) {
      return this.options.url
    }
    const baseUrl = import.meta.env.VITE_WS_BASE_URL || 'ws://localhost:9003'
    return `${baseUrl}/websocket/seat/${encodeURIComponent(this.options.areaId)}`
  }

  /**
   * 连接 WebSocket
   */
  connect(): void {
    if (this.ws?.readyState === WebSocket.OPEN) {
      console.warn('WebSocket 已经连接')
      return
    }

    if (this.ws?.readyState === WebSocket.CONNECTING) {
      console.warn('WebSocket 正在连接中')
      return
    }

    try {
      this.status = WebSocketStatus.CONNECTING
      const url = this.getWebSocketUrl()
      console.log('WebSocket 连接中:', url)
      
      this.ws = new WebSocket(url)

      this.ws.onopen = () => {
        console.log('WebSocket 连接成功')
        this.status = WebSocketStatus.CONNECTED
        this.reconnectAttempts = 0
        this.startHeartbeat()
        this.options.onOpen()
      }

      this.ws.onmessage = (event) => {
        try {
          const data = JSON.parse(event.data) as WebSocketMessage
          this.options.onMessage(data)
        } catch (error) {
          console.error('WebSocket 消息解析失败:', error)
        }
      }

      this.ws.onerror = (error) => {
        console.error('WebSocket 错误:', error)
        this.status = WebSocketStatus.ERROR
        this.options.onError(error)
      }

      this.ws.onclose = (event) => {
        console.log('WebSocket 连接关闭:', event.code, event.reason)
        this.status = WebSocketStatus.DISCONNECTED
        this.stopHeartbeat()
        this.options.onClose()

        // 自动重连
        if (this.options.autoReconnect && this.reconnectAttempts < this.options.maxReconnectAttempts) {
          this.reconnect()
        }
      }
    } catch (error) {
      console.error('WebSocket 连接失败:', error)
      this.status = WebSocketStatus.ERROR
      if (this.options.autoReconnect && this.reconnectAttempts < this.options.maxReconnectAttempts) {
        this.reconnect()
      }
    }
  }

  /**
   * 断开连接
   */
  disconnect(): void {
    this.options.autoReconnect = false
    this.stopHeartbeat()
    this.clearReconnectTimer()
    
    if (this.ws) {
      this.ws.close()
      this.ws = null
    }
    
    this.status = WebSocketStatus.DISCONNECTED
  }

  /**
   * 发送消息
   */
  send(message: string | object): void {
    if (this.ws?.readyState === WebSocket.OPEN) {
      const data = typeof message === 'string' ? message : JSON.stringify(message)
      this.ws.send(data)
    } else {
      console.warn('WebSocket 未连接，无法发送消息')
    }
  }

  /**
   * 重连
   */
  private reconnect(): void {
    if (this.reconnectTimer) {
      return
    }

    this.reconnectAttempts++
    this.status = WebSocketStatus.RECONNECTING
    
    console.log(`WebSocket 准备重连 (${this.reconnectAttempts}/${this.options.maxReconnectAttempts})...`)
    
    this.reconnectTimer = window.setTimeout(() => {
      this.reconnectTimer = null
      this.connect()
    }, this.options.reconnectInterval)
  }

  /**
   * 清除重连定时器
   */
  private clearReconnectTimer(): void {
    if (this.reconnectTimer) {
      clearTimeout(this.reconnectTimer)
      this.reconnectTimer = null
    }
  }

  /**
   * 开始心跳
   */
  private startHeartbeat(): void {
    this.stopHeartbeat()
    this.heartbeatTimer = window.setInterval(() => {
      if (this.ws?.readyState === WebSocket.OPEN) {
        this.send(JSON.stringify({ type: 'ping' }))
      }
    }, this.heartbeatInterval)
  }

  /**
   * 停止心跳
   */
  private stopHeartbeat(): void {
    if (this.heartbeatTimer) {
      clearInterval(this.heartbeatTimer)
      this.heartbeatTimer = null
    }
  }

  /**
   * 获取连接状态
   */
  getStatus(): WebSocketStatus {
    return this.status
  }

  /**
   * 是否已连接
   */
  isConnected(): boolean {
    return this.ws?.readyState === WebSocket.OPEN
  }
}

/**
 * 创建 WebSocket 连接
 */
export function createWebSocket(options: WebSocketOptions): WebSocketClient {
  return new WebSocketClient(options)
}



