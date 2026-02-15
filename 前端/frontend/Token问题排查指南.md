# Token 401 错误排查指南

## 🔍 问题现象
登录成功后，查询座位时出现 401 未授权错误：
- "未授权,请重新登录"
- "Request failed with status code 401"

## 🔧 可能的原因

### 1. Token 格式问题
后端可能不接受 `Bearer` 前缀，或者需要不同的格式。

### 2. Token 未正确保存
登录时 Token 可能没有正确保存到 localStorage。

### 3. Token 已过期
Token 可能已经过期。

### 4. 后端验证逻辑问题
后端可能对 Token 的验证有特殊要求。

## 🧪 排查步骤

### 步骤 1: 检查 Token 是否正确保存

在浏览器控制台执行：

```javascript
// 检查 Token
const token = localStorage.getItem('token')
console.log('Token 值:', token)
console.log('Token 长度:', token?.length)
console.log('Token 类型:', typeof token)

// 检查用户信息
const userInfo = localStorage.getItem('userInfo')
console.log('用户信息:', userInfo ? JSON.parse(userInfo) : '不存在')
```

### 步骤 2: 检查请求头

1. 打开浏览器开发者工具（F12）
2. 切换到 Network 面板
3. 点击"查询"按钮
4. 找到 `/reservation/seats` 请求
5. 点击该请求，查看 Headers
6. 检查 Request Headers 中是否有 `Authorization` 字段
7. 检查 `Authorization` 的值是否正确

**正确的格式应该是：**
```
Authorization: Bearer <your-token>
```

### 步骤 3: 检查后端接口要求

**需要确认：**
1. 后端是否需要 `Bearer` 前缀？
2. 后端 Token 验证的 header 名称是什么？（可能是 `Authorization`、`token`、`X-Token` 等）
3. 后端 Token 的格式要求是什么？

### 步骤 4: 手动测试 API

在浏览器控制台执行：

```javascript
// 获取 Token
const token = localStorage.getItem('token')

// 测试 API 请求
fetch('http://localhost:9003/reservation/seats?page=1&pageSize=20', {
  method: 'GET',
  headers: {
    'Authorization': `Bearer ${token}`,
    'Content-Type': 'application/json'
  }
})
.then(res => {
  console.log('状态码:', res.status)
  return res.json()
})
.then(data => {
  console.log('响应数据:', data)
})
.catch(err => {
  console.error('请求失败:', err)
})
```

## 🔧 解决方案

### 方案 1: 如果后端不需要 Bearer 前缀

修改 `frontend/src/api/request.ts`：

```typescript
// 修改这一行
config.headers['Authorization'] = cleanToken  // 去掉 Bearer 前缀
```

### 方案 2: 如果后端使用不同的 Header 名称

修改 `frontend/src/api/request.ts`：

```typescript
// 如果后端使用 token 而不是 Authorization
config.headers['token'] = cleanToken

// 或者使用 X-Token
config.headers['X-Token'] = cleanToken
```

### 方案 3: 如果后端需要不同的 Token 格式

根据后端要求调整 Token 格式，例如：
- `token`（直接使用）
- `Bearer token`
- `Token token`
- 其他格式

## 📝 需要与后端确认的信息

1. **Token 存储位置**
   - Header 名称：`Authorization` 还是其他？
   
2. **Token 格式**
   - 是否需要前缀？如果需要，是什么前缀？
   - Token 是否需要特殊处理？

3. **Token 验证**
   - Token 的有效期是多长？
   - Token 过期后如何刷新？

4. **错误响应格式**
   - 401 错误时，后端返回的数据格式是什么？

## 🎯 快速修复

如果后端不需要 `Bearer` 前缀，可以临时修改：

1. 打开 `frontend/src/api/request.ts`
2. 找到第 22 行左右
3. 将 `Bearer ${cleanToken}` 改为 `cleanToken`
4. 保存并刷新页面

## ✅ 验证修复

修复后：
1. 清除浏览器缓存和 localStorage
2. 重新登录
3. 查看 Network 面板中的请求头
4. 确认 `Authorization` 字段格式正确
5. 确认不再出现 401 错误

## 🔍 调试信息

修复后的代码会在控制台输出调试信息：
- 请求拦截器会显示 Token 信息
- 401 错误会显示详细的错误信息
- 可以查看 Network 面板确认请求头格式

