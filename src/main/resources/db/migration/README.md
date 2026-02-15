# 数据库迁移脚本说明

## 签到功能迁移脚本

### 文件：add_checkin_fields.sql

此脚本为预约表添加签到相关字段，实现签到功能。

**执行步骤：**
1. 确保数据库已创建（seatreservation）
2. 执行 `add_checkin_fields.sql` 脚本
3. 脚本会自动添加以下字段：
   - `is_checked_in`：是否已签到（0-未签到，1-已签到）
   - `check_in_time`：签到时间
   - 索引：`idx_is_checked_in` 用于快速查询未签到的预约

**注意事项：**
- 此脚本会修改现有的预约表结构
- 建议在测试环境先执行验证
- 生产环境执行前请备份数据

**字段说明：**
- `is_checked_in`：默认值为0（未签到）
- `check_in_time`：签到成功后才会设置，初始为NULL





































































