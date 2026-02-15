# 数据库表结构说明

## 数据库信息
- 数据库名：`seatreservation`
- 字符集：`utf8mb4`
- 排序规则：`utf8mb4_unicode_ci`

## 表结构

### 1. user（用户表）
存储用户基本信息。

**主要字段：**
- `user_id`：用户ID（主键，自增）
- `username`：用户名（唯一索引）
- `password`：密码（加密后）
- `real_name`：真实姓名
- `student_id`：学号/工号（索引）
- `phone`：手机号（索引）
- `email`：邮箱
- `status`：用户状态（0-正常，1-禁用，索引）
- `create_time` / `update_time`：创建和更新时间

### 2. seat（座位表）
存储自习室座位信息。

**主要字段：**
- `seat_id`：座位ID（主键，自增）
- `seat_number`：座位编号
- `area`：区域名称（索引）
- `status`：座位状态（0-空闲，1-已预约，2-维护中，索引）
- `seat_type`：座位类型（0-普通座位，1-带电源座位，2-静音区座位，索引）
- `description`：座位描述
- `floor`：楼层（索引）
- `create_time` / `update_time`：创建和更新时间

**唯一约束：** `seat_number` + `area` 组合唯一，确保同一区域内座位编号不重复

### 3. reservation（预约记录表）
存储用户的预约记录。

**主要字段：**
- `record_id`：预约记录ID（主键，自增）
- `user_id`：用户ID（外键，索引）
- `seat_id`：座位ID（外键，索引）
- `start_time`：预约开始时间（索引）
- `end_time`：预约结束时间（索引）
- `status`：预约状态（0-正常，1-已取消，2-已过期，索引）
- `cancel_time`：取消时间
- `cancel_reason`：取消原因
- `create_time` / `update_time`：创建和更新时间

**外键约束：**
- `user_id` → `user.user_id`（删除限制，更新级联）
- `seat_id` → `seat.seat_id`（删除限制，更新级联）

**索引优化：**
- 时间范围索引：`idx_time_range` 用于快速查询时间冲突的预约

## 使用说明

### 1. 执行建表脚本
```bash
# 在MySQL客户端执行
source src/main/resources/db/schema.sql;
```

或者在命令行执行：
```bash
mysql -u root -p < src/main/resources/db/schema.sql
```

### 2. 导入测试数据（可选）
```bash
mysql -u root -p seatreservation < src/main/resources/db/data.sql
```

### 3. 注意事项
- 测试数据中的密码为示例密码，生产环境请修改
- 预约记录的外键约束确保数据完整性
- 索引优化了常用查询场景的性能

## 状态值说明

### 用户状态（user.status）
- 0：正常
- 1：禁用

### 座位状态（seat.status）
- 0：空闲
- 1：已预约
- 2：维护中

### 预约状态（reservation.status）
- 0：正常
- 1：已取消
- 2：已过期






































































