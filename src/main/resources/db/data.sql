-- 初始化测试数据
-- 注意：此文件包含测试数据，仅用于开发和测试环境

USE seatreservation;

-- 插入测试用户数据
INSERT INTO `user` (`username`, `password`, `real_name`, `student_id`, `phone`, `email`, `status`, `role`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwNBEp5y', '管理员', '2024001', '13800000001', 'admin@example.com', 0, 1),
('student001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwNBEp5y', '张三', '2024002', '13800000002', 'zhangsan@example.com', 0, 0),
('student002', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwNBEp5y', '李四', '2024003', '13800000003', 'lisi@example.com', 0, 0),
('student003', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwNBEp5y', '王五', '2024004', '13800000004', 'wangwu@example.com', 0, 0);

-- 插入测试座位数据
-- 注意：区域名称只包含方向信息（东区、西区），楼层通过floor字段区分
-- 一楼东区
INSERT INTO `seat` (`seat_number`, `area`, `status`, `seat_type`, `description`, `floor`) VALUES
('1F-E-001', '东区', 0, 0, '普通座位', 1),
('1F-E-002', '东区', 0, 1, '带电源座位', 1),
('1F-E-003', '东区', 0, 2, '静音区座位', 1),
('1F-E-004', '东区', 0, 0, '普通座位', 1),
('1F-E-005', '东区', 0, 1, '带电源座位', 1),
('1F-E-006', '东区', 0, 0, '普通座位', 1),
('1F-E-007', '东区', 0, 0, '普通座位', 1),
('1F-E-008', '东区', 0, 1, '带电源座位', 1);

-- 一楼西区
INSERT INTO `seat` (`seat_number`, `area`, `status`, `seat_type`, `description`, `floor`) VALUES
('1F-W-001', '西区', 0, 0, '普通座位', 1),
('1F-W-002', '西区', 0, 1, '带电源座位', 1),
('1F-W-003', '西区', 0, 2, '静音区座位', 1),
('1F-W-004', '西区', 0, 0, '普通座位', 1),
('1F-W-005', '西区', 0, 1, '带电源座位', 1);

-- 二楼东区
INSERT INTO `seat` (`seat_number`, `area`, `status`, `seat_type`, `description`, `floor`) VALUES
('2F-E-001', '东区', 0, 0, '普通座位', 2),
('2F-E-002', '东区', 0, 1, '带电源座位', 2),
('2F-E-003', '东区', 0, 2, '静音区座位', 2),
('2F-E-004', '东区', 0, 0, '普通座位', 2),
('2F-E-005', '东区', 0, 1, '带电源座位', 2);

-- 二楼西区
INSERT INTO `seat` (`seat_number`, `area`, `status`, `seat_type`, `description`, `floor`) VALUES
('2F-W-001', '西区', 0, 0, '普通座位', 2),
('2F-W-002', '西区', 0, 1, '带电源座位', 2),
('2F-W-003', '西区', 0, 2, '静音区座位', 2),
('2F-W-004', '西区', 0, 0, '普通座位', 2),
('2F-W-005', '西区', 0, 1, '带电源座位', 2);

-- 插入测试预约记录（可选，用于测试）
-- 注意：start_time 和 end_time 请根据实际需要调整
-- INSERT INTO `reservation` (`user_id`, `seat_id`, `start_time`, `end_time`, `status`) VALUES
-- (2, 1, '2024-01-01 08:00:00', '2024-01-01 12:00:00', 0),
-- (3, 2, '2024-01-01 09:00:00', '2024-01-01 13:00:00', 0);

