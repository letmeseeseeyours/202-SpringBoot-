# 智能自习室管理系统 - 前端

## 技术栈

- **框架**: Vue 3 + TypeScript + Vite
- **UI组件库**: Element Plus
- **状态管理**: Pinia
- **路由**: Vue Router
- **HTTP客户端**: Axios
- **工具库**: Day.js、qrcode、echarts

## 项目结构

```
frontend/
├── src/
│   ├── api/              # API接口封装
│   ├── stores/           # 状态管理（Pinia）
│   ├── router/           # 路由配置
│   ├── views/            # 页面组件
│   ├── components/       # 公共组件
│   ├── utils/            # 工具函数
│   ├── types/            # TypeScript类型定义
│   └── main.ts           # 入口文件
└── package.json
```

## 开发

### 安装依赖

```bash
npm install
```

### 启动开发服务器

```bash
npm run dev
```

访问 http://localhost:8080

### 构建生产版本

```bash
npm run build
```

## 后端接口

- **后端地址**: `http://localhost:9003`
- **API文档**: `http://localhost:9003/doc.html`

## 开发说明

详细开发文档请参考 `前端文档.txt`



