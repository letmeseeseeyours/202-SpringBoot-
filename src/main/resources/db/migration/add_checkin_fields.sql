-- 添加签到相关字段到预约表
-- 执行时间：2024-12-09

USE seatreservation;

-- 添加签到字段
ALTER TABLE `reservation`
ADD COLUMN `is_checked_in` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否已签到（0-未签到，1-已签到）' AFTER `status`,
ADD COLUMN `check_in_time` DATETIME DEFAULT NULL COMMENT '签到时间' AFTER `is_checked_in`;

-- 添加索引以便快速查询未签到的预约
ALTER TABLE `reservation`
ADD INDEX `idx_is_checked_in` (`is_checked_in`, `start_time`);





































































