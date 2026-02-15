# API 文档使用说明

## 访问地址

启动应用后，可以通过以下地址访问 API 文档：

### Knife4j 文档（推荐）
```
http://localhost:9003/doc.html
```

### Swagger UI 文档
```
http://localhost:9003/swagger-ui/index.html
```

## API 分组

API 文档按照功能模块分为以下4个分组：

1. **用户认证** - 用户登录、注册、获取用户信息
2. **预约管理** - 座位查询、提交预约、取消预约等
3. **管理端** - 座位管理、用户管理、预约管理、数据统计
4. **测试接口** - Redis测试、WebSocket测试

## 使用 Token 测试接口

1. 在文档页面右上角点击"Authorize"按钮
2. 在弹出框中输入：`Bearer {你的Token}`
   - 例如：`Bearer eyJhbGciOiJIUzUxMiJ9...`
3. 点击"Authorize"确认
4. 之后所有需要Token的接口都会自动携带Token

## 获取 Token

1. 使用 `/auth/login` 接口登录
2. 从响应中获取 `token` 字段的值
3. 将Token填入"Authorize"中

## 注意事项

- Token默认有效期为7天
- 管理端接口需要管理员权限（role=1）
- 测试接口不需要Token






































































