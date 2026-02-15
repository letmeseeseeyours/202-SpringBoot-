-- ========== 限时单次签到码 + 位置验证 双重签到功能 ==========
-- 1. 预约表增加签到码相关字段（限时单次签到码）
ALTER TABLE `reservation`
ADD COLUMN `sign_code` VARCHAR(6) DEFAULT NULL COMMENT '6位一次性签到码（仅在开始前10分钟至开始后15分钟内有效）' AFTER `check_in_time`,
ADD COLUMN `sign_code_used` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '签到码是否已使用（0-未使用，1-已使用）' AFTER `sign_code`,
ADD COLUMN `sign_code_expire_at` DATETIME DEFAULT NULL COMMENT '签到码过期时间（预约开始后15分钟）' AFTER `sign_code_used`;

-- 2. 自习室经纬度配置表（管理员后台录入，用于位置验证）
CREATE TABLE IF NOT EXISTS `study_room` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name` VARCHAR(100) NOT NULL COMMENT '自习室/区域名称（与 seat.area 对应，如：东区、西区）',
    `latitude` DECIMAL(10, 7) NOT NULL COMMENT '纬度',
    `longitude` DECIMAL(10, 7) NOT NULL COMMENT '经度',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='自习室位置配置（用于签到距离校验≤50米）';

-- 可选：预置东区、西区两条记录，管理员后续在后台修改经纬度
INSERT INTO `study_room` (`name`, `latitude`, `longitude`) VALUES
('东区', 0, 0),
('西区', 0, 0)
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
