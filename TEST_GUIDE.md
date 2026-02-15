# 校园自习室预约系统 - 测试指南

## 📋 目录
1. [环境准备](#环境准备)
2. [数据库初始化](#数据库初始化)
3. [启动服务](#启动服务)
4. [API文档访问](#api文档访问)
5. [测试流程](#测试流程)
6. [测试用例](#测试用例)

---

## 🔧 环境准备

### 1. 必需软件
- **JDK 1.8+**
- **MySQL 5.7+** 或 **MySQL 8.0+**
- **Redis 5.0+**
- **Maven 3.6+**

### 2. 检查配置
编辑 `src/main/resources/application.yaml`，确认以下配置：

```yaml
# 数据库配置
spring:
  datasource:
    username: root          # 修改为你的MySQL用户名
    password: 123456        # 修改为你的MySQL密码
    url: jdbc:mysql://localhost:3306/seatreservation?...
  
  # Redis配置
  redis:
    host: localhost        # 修改为你的Redis地址
    port: 6379            # 修改为你的Redis端口
    password:              # 如果Redis有密码，填写密码

# 服务端口
server:
  port: 9003              # 默认端口9003
```

---

## 🗄️ 数据库初始化

### 方法一：使用MySQL命令行（推荐）

```bash
# 1. 登录MySQL
mysql -u root -p

# 2. 执行建表脚本
source src/main/resources/db/schema.sql;

# 或者直接执行
mysql -u root -p < src/main/resources/db/schema.sql
```

### 方法二：使用数据库管理工具
- 使用 **Navicat**、**DBeaver**、**MySQL Workbench** 等工具
- 打开 `src/main/resources/db/schema.sql` 文件
- 执行整个脚本

### 验证数据库
```sql
USE seatreservation;
SHOW TABLES;
-- 应该看到以下表：
-- user, seat, reservation, message, reservation_config, 
-- violation_record, user_violation_summary, seat_review, 
-- seat_feedback, operation_log
```

---

## 🚀 启动服务

### 1. 启动Redis
```bash
# Windows
redis-server

# Linux/Mac
redis-server /path/to/redis.conf
```

### 2. 启动MySQL
确保MySQL服务正在运行。

### 3. 启动Spring Boot应用

**方法一：使用IDE（推荐）**
- 在IDEA/Eclipse中打开项目
- 找到 `StudyroomApplication.java`
- 右键 → Run 'StudyroomApplication'

**方法二：使用Maven命令**
```bash
# 在项目根目录执行
mvn spring-boot:run
```

**方法三：打包后运行**
```bash
# 打包
mvn clean package

# 运行
java -jar target/spring_seatreservation-0.0.1-SNAPSHOT.jar
```

### 4. 验证启动成功
看到以下日志表示启动成功：
```
Started StudyroomApplication in X.XXX seconds
```

---

## 📚 API文档访问

### Knife4j（Swagger增强版）
启动服务后，访问：
```
http://localhost:9003/doc.html
```

### Swagger UI（备用）
```
http://localhost:9003/swagger-ui.html
```

### API文档分组
1. **用户认证** - 登录、注册、用户信息
2. **预约管理** - 座位查询、预约操作
3. **管理端** - 管理员功能
4. **测试接口** - Redis、WebSocket测试

---

## 🧪 测试流程

### 第一步：创建测试用户

#### 1.1 注册普通用户
**接口：** `POST /auth/register`

**请求体：**
```json
{
  "username": "testuser",
  "password": "123456",
  "realName": "测试用户",
  "studentId": "2024001",
  "phone": "13800138000",
  "email": "test@example.com"
}
```

**响应：**
```json
{
  "code": 200,
  "msg": "注册成功",
  "data": null
}
```

#### 1.2 创建管理员用户（需要手动在数据库设置）
```sql
-- 将用户设置为管理员
UPDATE user SET role = 1 WHERE username = 'testuser';

-- 或者创建新的管理员用户
INSERT INTO user (username, password, real_name, role, status) 
VALUES ('admin', '$2a$10$...', '管理员', 1, 0);
-- 注意：password需要使用BCrypt加密后的密码
```

**快速创建管理员（使用默认密码123456）：**
```sql
-- 密码123456的BCrypt加密值（示例，实际使用时需要重新生成）
UPDATE user SET role = 1 WHERE username = 'testuser';
```

### 第二步：登录获取Token

**接口：** `POST /auth/login`

**请求体：**
```json
{
  "username": "testuser",
  "password": "123456"
}
```

**响应：**
```json
{
  "code": 200,
  "msg": "登录成功",
  "data": {
    "user": {
      "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
      "userId": 1,
      "username": "testuser",
      "realName": "测试用户",
      ...
    }
  }
}
```

**保存Token：** 复制返回的 `token` 值，后续请求需要在Header中携带。

### 第三步：配置Token（在Swagger中）

1. 打开 `http://localhost:9003/doc.html`
2. 点击右上角的 **"Authorize"** 按钮
3. 在弹出框中输入：`Bearer {你的token}`
   - 例如：`Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...`
4. 点击 **"Authorize"** 确认
5. 之后所有需要认证的接口都会自动携带Token

---

## 📝 测试用例

### 一、用户认证模块

#### 1. 用户注册
- ✅ 正常注册
- ✅ 用户名重复
- ✅ 密码长度验证
- ✅ 必填字段验证

#### 2. 用户登录
- ✅ 正确用户名密码
- ✅ 错误密码
- ✅ 不存在的用户
- ✅ 被禁用的用户

#### 3. 获取用户信息
- ✅ 携带有效Token
- ✅ Token过期/无效

#### 4. 修改个人信息
- ✅ 修改真实姓名
- ✅ 修改手机号（唯一性验证）
- ✅ 修改邮箱（唯一性验证）

#### 5. 修改密码
- ✅ 正确原密码
- ✅ 错误原密码
- ✅ 新密码长度验证

---

### 二、座位管理模块（管理员）

#### 1. 添加座位
**接口：** `POST /admin/seats`

**请求体：**
```json
{
  "seatNumber": "A001",
  "area": "一楼东区",
  "status": 0,
  "seatType": 0,
  "description": "靠窗座位",
  "floor": 1
}
```

#### 2. 查询座位列表
**接口：** `GET /admin/seats?pageNum=1&pageSize=10&area=一楼东区`

#### 3. 更新座位信息
**接口：** `PUT /admin/seats`

**请求体：**
```json
{
  "seatId": 1,
  "seatNumber": "A001",
  "area": "一楼东区",
  "status": 0,
  "seatType": 1,
  "description": "带电源座位",
  "floor": 1
}
```

#### 4. 删除座位
**接口：** `DELETE /admin/seats/{seatId}`

#### 5. 批量更新座位状态
**接口：** `POST /admin/seats/batch-status?seatIds=1,2,3&status=2`

---

### 三、预约管理模块

#### 1. 高级筛选座位
**接口：** `POST /reservation/seats/filter`

**请求体：**
```json
{
  "area": "一楼东区",
  "status": 0,
  "seatType": 0,
  "floor": 1,
  "startTime": "2024-01-20T10:00:00",
  "endTime": "2024-01-20T12:00:00",
  "pageNum": 1,
  "pageSize": 10,
  "onlyAvailable": true
}
```

#### 2. 提交预约
**接口：** `POST /reservation/submit`

**请求体：**
```json
{
  "seatId": 1,
  "startTime": "2024-01-20T10:00:00",
  "endTime": "2024-01-20T12:00:00"
}
```

**测试场景：**
- ✅ 正常预约
- ✅ 时间冲突
- ✅ 超出提前预约天数
- ✅ 超出每日预约次数
- ✅ 预约时长不符合规则
- ✅ 黑名单用户无法预约

#### 3. 查询我的预约
**接口：** `GET /reservation/my?pageNum=1&pageSize=10&status=0`

#### 4. 取消预约
**接口：** `POST /reservation/cancel/{recordId}?reason=临时有事`

#### 5. 签到
**接口：** `POST /reservation/checkin/{recordId}`

---

### 四、消息通知模块

#### 1. 获取消息列表
**接口：** `GET /message/list?pageNum=1&pageSize=10`

#### 2. 获取未读消息数
**接口：** `GET /message/unread-count`

#### 3. 标记消息已读
**接口：** `PUT /message/{messageId}/read`

#### 4. 标记全部已读
**接口：** `PUT /message/read-all`

---

### 五、违规管理模块

#### 1. 查看我的违规记录
**接口：** `GET /violation/my?pageNum=1&pageSize=10`

#### 2. 查看我的违规统计
**接口：** `GET /violation/my/summary`

#### 3. 管理员添加违规记录
**接口：** `POST /violation/admin/add`

**请求体：**
```json
{
  "userId": 1,
  "violationType": 1,
  "violationScore": 10,
  "description": "未按时签到",
  "relatedId": 1
}
```

#### 4. 加入黑名单
**接口：** `POST /violation/admin/blacklist/{userId}?reason=严重违规`

---

### 六、评价反馈模块

#### 1. 提交座位评价
**接口：** `POST /review/submit`

**请求体：**
```json
{
  "seatId": 1,
  "recordId": 1,
  "rating": 5,
  "content": "座位很舒适，环境安静"
}
```

#### 2. 查看座位评价
**接口：** `GET /review/seat/{seatId}?pageNum=1&pageSize=10`

#### 3. 提交问题反馈
**接口：** `POST /review/feedback/submit`

**请求体：**
```json
{
  "seatId": 1,
  "recordId": 1,
  "feedbackType": 1,
  "title": "座位损坏",
  "content": "座位椅子坏了",
  "images": "image1.jpg,image2.jpg"
}
```

---

### 七、数据统计模块（管理员）

#### 1. 统计概览
**接口：** `GET /admin/statistics/overview`

#### 2. 预约趋势统计（按小时）
**接口：** `GET /admin/statistics/trend/hour?date=2024-01-20`

#### 3. 热门座位排行
**接口：** `GET /admin/statistics/popular-seats?startDate=2024-01-01&endDate=2024-01-31&limit=10`

#### 4. 区域使用率统计
**接口：** `GET /admin/statistics/area-usage?startDate=2024-01-01&endDate=2024-01-31`

#### 5. 综合统计报表
**接口：** `GET /admin/statistics/comprehensive?startDate=2024-01-01&endDate=2024-01-31`

---

### 八、操作日志模块（管理员）

#### 1. 查看操作日志列表
**接口：** `GET /admin/operation-logs?pageNum=1&pageSize=10&operatorId=1`

#### 2. 查看操作日志详情
**接口：** `GET /admin/operation-logs/{logId}`

---

## 🔍 使用Postman测试

### 1. 导入环境变量
创建Postman环境，设置变量：
- `base_url`: `http://localhost:9003`
- `token`: (登录后获取的Token)

### 2. 设置全局Header
在Postman的Collection设置中添加：
```
Authorization: Bearer {{token}}
Content-Type: application/json
```

### 3. 测试流程
1. 注册用户 → 获取响应
2. 登录 → 保存Token到环境变量
3. 使用Token测试其他接口

---

## ⚠️ 常见问题

### 1. 数据库连接失败
- 检查MySQL服务是否启动
- 检查用户名密码是否正确
- 检查数据库是否存在

### 2. Redis连接失败
- 检查Redis服务是否启动
- 检查Redis配置是否正确
- 检查防火墙设置

### 3. Token无效
- 确认Token格式：`Bearer {token}`
- 检查Token是否过期（默认7天）
- 重新登录获取新Token

### 4. 权限不足
- 确认用户角色是否为管理员（role=1）
- 检查Token是否正确携带

### 5. 时间格式错误
- 使用ISO 8601格式：`2024-01-20T10:00:00`
- 注意时区问题

---

## 📊 测试检查清单

### 基础功能
- [ ] 用户注册/登录
- [ ] 用户信息管理
- [ ] 座位CRUD
- [ ] 预约提交/取消
- [ ] 签到功能

### 高级功能
- [ ] 高级筛选
- [ ] 消息通知
- [ ] 违规管理
- [ ] 评价反馈
- [ ] 数据统计

### 管理功能
- [ ] 用户管理
- [ ] 座位管理
- [ ] 预约管理
- [ ] 操作日志
- [ ] 数据导入导出

### 边界测试
- [ ] 并发预约测试
- [ ] 时间冲突检测
- [ ] 规则验证
- [ ] 异常处理

---

## 🎯 快速测试脚本

### 使用curl测试（示例）

```bash
# 1. 注册用户
curl -X POST http://localhost:9003/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "123456",
    "realName": "测试用户",
    "studentId": "2024001"
  }'

# 2. 登录
curl -X POST http://localhost:9003/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "123456"
  }'

# 3. 获取用户信息（替换TOKEN）
curl -X GET http://localhost:9003/auth/user/info \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

---

## 📞 技术支持

如遇到问题，请检查：
1. 日志输出（控制台）
2. 数据库数据是否正确
3. Redis连接是否正常
4. 网络请求是否成功

祝测试顺利！🎉



































































