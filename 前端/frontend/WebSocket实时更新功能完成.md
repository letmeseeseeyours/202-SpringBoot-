# WebSocket 实时更新功能完成

## ✅ 已完成的功能

### 1. WebSocket 封装工具 ✅
- [x] **WebSocket 客户端类** (`src/utils/websocket.ts`)
  - 连接管理（连接、断开、重连）
  - 自动重连机制（可配置重连间隔和最大重连次数）
  - 心跳机制（30秒心跳保持连接）
  - 消息接收和处理
  - 连接状态管理
  - 错误处理

### 2. 座位列表页面集成 ✅
- [x] **WebSocket 集成** (`src/views/seat/SeatList.vue`)
  - 根据选择的区域自动连接 WebSocket
  - 实时接收座位状态更新
  - 自动更新座位列表中的状态
  - 连接状态显示（连接/未连接）
  - 区域切换时自动重连
  - 组件卸载时自动断开连接

## 🎯 功能特点

### WebSocket 连接
- **按区域连接**：根据用户选择的区域（areaId）连接对应的 WebSocket
- **连接地址格式**：`ws://localhost:9003/websocket/seat/{areaId}`
- **自动重连**：连接断开后自动重连（最多5次）
- **心跳机制**：每30秒发送心跳包保持连接

### 实时更新
- **状态同步**：接收后端推送的座位状态变化
- **自动更新**：座位列表中的状态自动更新
- **用户提示**：如果当前选中的座位状态变化，会给出提示

### 连接状态显示
- **状态标签**：在座位状态说明区域显示连接状态
- **视觉反馈**：连接成功显示绿色标签，未连接显示灰色标签
- **图标指示**：使用连接/断开图标直观显示状态

## 📋 使用说明

### WebSocket 配置

```typescript
import { createWebSocket, WebSocketStatus } from '@/utils/websocket'

// 创建 WebSocket 连接
const wsClient = createWebSocket({
  areaId: '一楼东区', // 区域名称
  autoReconnect: true, // 自动重连
  reconnectInterval: 3000, // 重连间隔（毫秒）
  maxReconnectAttempts: 5, // 最大重连次数
  onOpen: () => {
    console.log('连接成功')
  },
  onClose: () => {
    console.log('连接关闭')
  },
  onError: (error) => {
    console.error('连接错误', error)
  },
  onMessage: (message) => {
    console.log('收到消息', message)
  }
})

// 连接
wsClient.connect()

// 断开连接
wsClient.disconnect()
```

### 消息格式

WebSocket 消息格式：
```typescript
{
  seatId: number,      // 座位ID
  status: number,      // 状态：0-空闲，1-已预约，2-维护中
  message: string      // 消息内容
}
```

## 🔧 配置说明

### 环境变量（可选）

可以在 `.env` 文件中配置 WebSocket 基础地址：

```env
VITE_WS_BASE_URL=ws://localhost:9003
```

如果不配置，默认使用 `ws://localhost:9003`

### WebSocket 连接地址

- **格式**：`ws://localhost:9003/websocket/seat/{areaId}`
- **areaId**：区域名称，如 "一楼东区"、"一楼西区" 等
- **URL编码**：区域名称会自动进行 URL 编码

## 🎨 UI 特性

1. **连接状态显示**：
   - 在座位状态说明区域显示连接状态标签
   - 连接成功：绿色标签 + 连接图标
   - 未连接：灰色标签 + 断开图标
   - 只在选择区域时显示

2. **实时更新**：
   - 座位状态变化时自动更新显示
   - 无需手动刷新页面
   - 状态变化有控制台日志记录

## 📝 注意事项

1. **区域选择**：
   - 只有选择了区域后才会连接 WebSocket
   - 切换区域时会断开旧连接，建立新连接
   - 清除区域选择时会断开连接

2. **自动重连**：
   - 连接断开后会自动重连
   - 最多重连 5 次
   - 重连间隔 3 秒

3. **心跳机制**：
   - 每 30 秒发送一次心跳包
   - 保持连接活跃状态

4. **组件卸载**：
   - 组件卸载时会自动断开 WebSocket 连接
   - 避免内存泄漏

## 🚀 使用场景

1. **座位状态实时更新**：
   - 用户A预约了座位，用户B的页面会自动看到座位状态变为"已预约"
   - 管理员将座位设置为维护中，所有用户的页面都会实时更新

2. **多用户协作**：
   - 多个用户同时查看同一区域的座位
   - 状态变化实时同步到所有用户

3. **提升用户体验**：
   - 无需手动刷新页面
   - 实时看到最新的座位状态
   - 避免预约冲突

## 🎉 功能状态

WebSocket 实时更新功能已完成！

- ✅ WebSocket 封装工具
- ✅ 自动重连机制
- ✅ 心跳机制
- ✅ 座位列表页面集成
- ✅ 实时状态更新
- ✅ 连接状态显示

项目现在支持座位状态的实时更新，用户体验得到显著提升！



