# 前端开发步骤指南

## 📋 一、项目准备阶段

### 1.1 技术栈推荐
- **框架**: Vue 3 + TypeScript + Vite（推荐）或 React + TypeScript
- **UI组件库**: 
  - Element Plus (Vue 3) 或 Ant Design Vue
  - Ant Design (React)
- **状态管理**: Pinia (Vue 3) 或 Redux Toolkit (React)
- **路由**: Vue Router 或 React Router
- **HTTP客户端**: Axios
- **WebSocket**: 原生 WebSocket API 或 socket.io-client
- **工具库**: 
  - Day.js（日期处理）
  - qrcode（二维码生成）
  - echarts（数据可视化，用于统计图表）

### 1.2 项目初始化
```bash
# Vue 3 示例
npm create vite@latest frontend -- --template vue-ts
cd frontend
npm install
npm install axios pinia vue-router element-plus @element-plus/icons-vue
npm install dayjs qrcode echarts
```

### 1.3 后端接口信息
- **后端地址**: `http://localhost:9003`
- **API文档**: `http://localhost:9003/doc.html`（启动后端后访问）
- **WebSocket路径**: `ws://localhost:9003/websocket/seat/{areaId}`
- **文件访问路径**: `http://localhost:9003/uploads/`

---

## 🏗️ 二、项目结构规划

```
frontend/
├── src/
│   ├── api/              # API接口封装
│   │   ├── request.ts    # Axios配置和请求拦截器
│   │   ├── auth.ts       # 认证相关接口
│   │   ├── reservation.ts # 预约相关接口
│   │   ├── seat.ts       # 座位相关接口
│   │   ├── message.ts    # 消息相关接口
│   │   ├── admin.ts      # 管理端接口
│   │   └── ...
│   ├── stores/           # 状态管理（Pinia/Redux）
│   │   ├── user.ts       # 用户状态
│   │   ├── reservation.ts # 预约状态
│   │   └── ...
│   ├── router/           # 路由配置
│   │   └── index.ts
│   ├── views/            # 页面组件
│   │   ├── auth/         # 登录/注册
│   │   ├── reservation/  # 预约相关页面
│   │   ├── seat/         # 座位相关页面
│   │   ├── message/      # 消息页面
│   │   ├── admin/        # 管理端页面
│   │   └── ...
│   ├── components/       # 公共组件
│   │   ├── Layout/       # 布局组件
│   │   ├── SeatCard/     # 座位卡片
│   │   ├── QRCode/       # 二维码组件
│   │   └── ...
│   ├── utils/            # 工具函数
│   │   ├── auth.ts       # Token处理
│   │   ├── websocket.ts  # WebSocket封装
│   │   └── ...
│   ├── types/            # TypeScript类型定义
│   └── App.vue
└── package.json
```

---

## 🔧 三、核心配置开发

### 3.1 Axios 请求封装（`src/api/request.ts`）

**关键配置点：**
- ✅ 基础URL: `http://localhost:9003`
- ✅ 请求拦截器：自动添加 Token 到请求头
- ✅ 响应拦截器：统一处理错误（401跳转登录、Token过期等）
- ✅ Token存储：localStorage 或 sessionStorage

**Token格式：**
```typescript
headers: {
  'Authorization': `Bearer ${token}`
}
```

### 3.2 路由配置（`src/router/index.ts`）

**需要配置的路由：**
- `/login` - 登录页
- `/register` - 注册页
- `/checkin` - **二维码签到页面**（重要！）
- `/home` - 首页（座位列表）
- `/reservation` - 我的预约
- `/message` - 消息中心
- `/profile` - 个人中心
- `/admin/*` - 管理端路由（需要权限判断）

**路由守卫：**
- 需要登录的路由：检查 Token
- 管理端路由：检查用户角色（role=1）

### 3.3 WebSocket 封装（`src/utils/websocket.ts`）

**连接路径格式：**
```typescript
ws://localhost:9003/websocket/seat/{areaId}
```

**消息格式：**
```typescript
{
  seatId: number,
  status: number,  // 0-空闲，1-已预约，2-维护中
  message: string
}
```

**功能要求：**
- 按区域连接（areaId 为区域名称）
- 自动重连机制
- 消息接收处理

---

## 📱 四、功能模块开发顺序

### 阶段一：基础功能（优先开发）

#### 1. 用户认证模块
- [ ] **登录页面** (`/login`)
  - 接口: `POST /auth/login`
  - 功能: 登录后保存 Token，跳转首页
  
- [ ] **注册页面** (`/register`)
  - 接口: `POST /auth/register`
  - 功能: 新用户注册

- [ ] **获取用户信息**
  - 接口: `GET /auth/user/info`
  - 功能: 进入应用时获取当前用户信息

#### 2. 座位查询模块
- [ ] **座位列表页面** (`/home`)
  - 接口: `GET /reservation/seats`
  - 功能: 
    - 显示座位列表（支持分页）
    - 筛选功能（区域、状态、类型、楼层、时间段）
    - 座位状态可视化（空闲/已预约/维护中）

- [ ] **座位详情/预约**
  - 接口: `POST /reservation/submit`
  - 功能: 选择时间段，提交预约

#### 3. 预约管理模块
- [ ] **我的预约列表** (`/reservation`)
  - 接口: `GET /reservation/list`
  - 功能:
    - 显示用户的所有预约
    - 状态筛选（正常/已取消/已过期）
    - 取消预约功能

- [ ] **预约详情**
  - 接口: `GET /reservation/{recordId}`
  - 功能: 查看预约详情，显示签到二维码

### 阶段二：核心功能

#### 4. 签到功能（重要！）
- [ ] **二维码签到页面** (`/checkin`)
  - **路由要求**: 必须提供 `/checkin` 路由（后端二维码URL指向此路由）
  - 功能:
    - 接收 URL 参数 `code`（签到码）
    - 接口: `POST /reservation/checkin/qrcode`
    - 显示签到结果
  
- [ ] **按钮签到**
  - 接口: `POST /reservation/checkin`
  - 功能: 在预约详情页提供签到按钮

#### 5. 消息通知模块
- [ ] **消息列表** (`/message`)
  - 接口: `GET /message/list`
  - 功能:
    - 消息列表展示
    - 未读消息提示（红点/数字）
    - 标记已读、删除消息

- [ ] **未读消息数量**
  - 接口: `GET /message/unread-count`
  - 功能: 在导航栏显示未读消息数

### 阶段三：实时功能

#### 6. WebSocket 实时更新
- [ ] **座位状态实时更新**
  - 功能: 连接 WebSocket，接收座位状态变化推送
  - 应用场景: 在座位列表页面实时更新座位状态

#### 7. 个人中心
- [ ] **个人信息管理** (`/profile`)
  - 接口:
    - `GET /auth/user/info` - 获取信息
    - `PUT /auth/user/profile` - 修改信息
    - `PUT /auth/user/password` - 修改密码

### 阶段四：管理端功能（管理员）

#### 8. 管理端 - 座位管理
- [ ] **座位管理页面** (`/admin/seats`)
  - 接口: `GET /admin/seats` - 座位列表
  - 功能:
    - 座位 CRUD 操作
    - 批量操作
    - Excel 导入/导出

#### 9. 管理端 - 预约管理
- [ ] **预约管理页面** (`/admin/reservations`)
  - 接口: `GET /admin/reservations`
  - 功能: 查看所有用户的预约，管理员取消预约

#### 10. 管理端 - 用户管理
- [ ] **用户管理页面** (`/admin/users`)
  - 接口: `GET /admin/users`
  - 功能:
    - 用户列表
    - 用户状态管理
    - 重置密码
    - Excel 导入/导出

#### 11. 管理端 - 数据统计
- [ ] **数据统计页面** (`/admin/statistics`)
  - 接口: `GET /statistics/*`
  - 功能:
    - 预约趋势图表（使用 echarts）
    - 热门座位排行
    - 区域使用率统计
    - 预约状态分布
    - 签到率统计

#### 12. 管理端 - 其他功能
- [ ] **违规管理** (`/admin/violations`)
- [ ] **座位评价管理** (`/admin/reviews`)
- [ ] **操作日志** (`/admin/operation-logs`)
- [ ] **配置管理** (`/admin/config`)

### 阶段五：附加功能

#### 13. 座位评价
- [ ] **座位评价功能**
  - 接口: `POST /seat-review/submit`
  - 功能: 对使用过的座位进行评分和评论

#### 14. 问题反馈
- [ ] **问题反馈功能**
  - 接口: `POST /seat-review/feedback`
  - 功能: 提交问题反馈（支持图片上传）

---

## ⚠️ 五、重要注意事项

### 5.1 Token 管理
- ✅ Token 存储在 localStorage
- ✅ 请求头格式: `Authorization: Bearer {token}`
- ✅ Token 过期处理: 401 响应时清除 Token 并跳转登录页
- ✅ Token 有效期: 7天（后端配置）

### 5.2 权限控制
- ✅ 普通用户: `role=0`
- ✅ 管理员: `role=1`
- ✅ 管理端路由需要判断用户角色

### 5.3 二维码签到
- ⚠️ **必须提供 `/checkin` 路由**
- ⚠️ 二维码 URL 格式: `http://localhost:8080/checkin?code={签到码}`
- ⚠️ 后端当前硬编码前端 URL 为 `http://localhost:8080`，如需修改需改后端配置
- ⚠️ 手机扫码时需要确保手机和电脑在同一网络，或使用内网穿透

### 5.4 文件上传
- ✅ 上传接口: `POST /upload/single` 或 `/upload/multiple`
- ✅ 文件访问: `http://localhost:9003/uploads/{文件路径}`
- ✅ 支持类型: jpg, jpeg, png, gif, bmp, webp
- ✅ 最大大小: 10MB

### 5.5 WebSocket 连接
- ✅ 连接地址: `ws://localhost:9003/websocket/seat/{areaId}`
- ✅ areaId 为区域名称（如："一楼东区"）
- ✅ 需要处理自动重连
- ✅ 消息格式为 JSON

### 5.6 分页参数
- ✅ 标准分页参数:
  ```typescript
  {
    page: number,      // 页码（从1开始）
    pageSize: number   // 每页数量
  }
  ```

### 5.7 时间格式
- ✅ 后端使用 `LocalDateTime`，格式: `yyyy-MM-dd HH:mm:ss`
- ✅ 前端展示可以使用 Day.js 格式化
- ✅ 提交时间参数格式: `yyyy-MM-ddTHH:mm:ss` 或 `yyyy-MM-dd HH:mm:ss`

---

## 📊 六、API 接口清单

### 用户认证 (`/auth`)
- `POST /auth/login` - 登录
- `POST /auth/register` - 注册
- `GET /auth/user/info` - 获取用户信息
- `PUT /auth/user/profile` - 修改个人信息
- `PUT /auth/user/password` - 修改密码

### 预约管理 (`/reservation`)
- `GET /reservation/seats` - 查询可用座位
- `POST /reservation/submit` - 提交预约
- `GET /reservation/list` - 我的预约列表
- `GET /reservation/{recordId}` - 预约详情
- `POST /reservation/cancel` - 取消预约
- `POST /reservation/checkin` - 按钮签到
- `POST /reservation/checkin/qrcode` - 二维码签到

### 消息通知 (`/message`)
- `GET /message/list` - 消息列表
- `GET /message/unread-count` - 未读消息数量
- `PUT /message/{messageId}/read` - 标记已读
- `DELETE /message/{messageId}` - 删除消息

### 管理端 (`/admin`)
- `GET /admin/seats` - 座位列表
- `POST /admin/seats` - 添加座位
- `PUT /admin/seats/{seatId}` - 更新座位
- `DELETE /admin/seats/{seatId}` - 删除座位
- `GET /admin/users` - 用户列表
- `PUT /admin/users/{userId}/reset-password` - 重置密码
- `GET /admin/reservations` - 预约列表
- `POST /admin/reservations/{recordId}/cancel` - 管理员取消预约
- ...（更多管理端接口）

### 数据统计 (`/statistics`)
- `GET /statistics/overview` - 统计概览
- `GET /statistics/reservation-trend` - 预约趋势
- `GET /statistics/popular-seats` - 热门座位
- `GET /statistics/area-usage` - 区域使用率
- ...（更多统计接口）

### 文件上传 (`/upload`)
- `POST /upload/single` - 单文件上传
- `POST /upload/multiple` - 多文件上传

### 其他接口
- `GET /seat-review/list` - 座位评价列表
- `POST /seat-review/submit` - 提交评价
- `POST /seat-review/feedback` - 提交反馈
- ...（更多接口）

**详细接口文档请访问**: `http://localhost:9003/doc.html`

---

## 🚀 七、开发建议

### 7.1 开发顺序建议
1. **先完成基础配置**（Axios、路由、状态管理）
2. **开发登录/注册**（确保能正常对接后端）
3. **开发座位查询和预约**（核心功能）
4. **开发签到功能**（重要功能）
5. **开发消息通知**
6. **集成 WebSocket**
7. **开发管理端功能**
8. **优化和测试**

### 7.2 测试建议
- 使用 Swagger 文档（`http://localhost:9003/doc.html`）测试 API
- 开发时使用浏览器开发者工具查看网络请求
- 注意 Token 是否正确携带
- 测试 WebSocket 连接和消息接收

### 7.3 常见问题
1. **跨域问题**: 后端已配置 CORS，应该不会有问题
2. **Token 过期**: 在响应拦截器中处理 401 错误
3. **WebSocket 连接失败**: 检查区域名称是否正确
4. **二维码扫码失败**: 检查前端路由 `/checkin` 是否存在

---

## 📝 八、后续优化建议

1. **性能优化**
   - 座位列表虚拟滚动（如果数据量大）
   - 图片懒加载
   - 接口请求防抖/节流

2. **用户体验**
   - 加载状态提示
   - 错误提示友好化
   - 操作确认弹窗

3. **功能增强**
   - 预约提醒（可结合浏览器通知）
   - 座位收藏功能
   - 预约历史统计

---

**开始开发前，建议先启动后端，访问 API 文档了解所有接口详情！**

**祝开发顺利！** 🎉

































































