-- 校园自习室预约系统数据库表结构
-- 数据库名：seatreservation

-- 如果数据库不存在则创建
CREATE DATABASE IF NOT EXISTS seatreservation DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE seatreservation;

-- 1. 用户表
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `user_id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '用户ID（主键）',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码（加密后）',
    `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
    `student_id` VARCHAR(50) DEFAULT NULL COMMENT '学号/工号',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `status` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '用户状态（0-正常，1-禁用）',
    `role` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '用户角色（0-普通用户，1-管理员）',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`user_id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_student_id` (`student_id`),
    KEY `idx_phone` (`phone`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 2. 座位表
DROP TABLE IF EXISTS `seat`;
CREATE TABLE `seat` (
    `seat_id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '座位ID（主键）',
    `seat_number` VARCHAR(50) NOT NULL COMMENT '座位编号',
    `area` VARCHAR(100) NOT NULL COMMENT '区域名称（如：一楼东区）',
    `status` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '座位状态（0-空闲，1-已预约，2-维护中）',
    `seat_type` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '座位类型（0-普通座位，1-带电源座位，2-静音区座位）',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '座位描述',
    `floor` INT(11) DEFAULT NULL COMMENT '楼层',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`seat_id`),
    UNIQUE KEY `uk_seat_number_area` (`seat_number`, `area`),
    KEY `idx_area` (`area`),
    KEY `idx_status` (`status`),
    KEY `idx_seat_type` (`seat_type`),
    KEY `idx_floor` (`floor`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='座位表';

-- 3. 预约记录表
DROP TABLE IF EXISTS `reservation`;
CREATE TABLE `reservation` (
    `record_id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '预约记录ID（主键）',
    `user_id` BIGINT(20) NOT NULL COMMENT '用户ID',
    `seat_id` BIGINT(20) NOT NULL COMMENT '座位ID',
    `start_time` DATETIME NOT NULL COMMENT '预约开始时间',
    `end_time` DATETIME NOT NULL COMMENT '预约结束时间',
    `status` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '预约状态（0-正常，1-已取消，2-已过期）',
    `is_checked_in` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否已签到（0-未签到，1-已签到）',
    `check_in_time` DATETIME DEFAULT NULL COMMENT '签到时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `cancel_time` DATETIME DEFAULT NULL COMMENT '取消时间',
    `cancel_reason` VARCHAR(255) DEFAULT NULL COMMENT '取消原因',
    PRIMARY KEY (`record_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_seat_id` (`seat_id`),
    KEY `idx_status` (`status`),
    KEY `idx_start_time` (`start_time`),
    KEY `idx_end_time` (`end_time`),
    KEY `idx_time_range` (`start_time`, `end_time`),
    KEY `idx_is_checked_in` (`is_checked_in`, `start_time`),
    CONSTRAINT `fk_reservation_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT `fk_reservation_seat` FOREIGN KEY (`seat_id`) REFERENCES `seat` (`seat_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='预约记录表';

-- 4. 消息通知表
DROP TABLE IF EXISTS `message`;
CREATE TABLE `message` (
    `message_id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '消息ID（主键）',
    `user_id` BIGINT(20) NOT NULL COMMENT '用户ID（接收消息的用户）',
    `title` VARCHAR(255) NOT NULL COMMENT '消息标题',
    `content` TEXT NOT NULL COMMENT '消息内容',
    `type` TINYINT(2) NOT NULL DEFAULT 0 COMMENT '消息类型（0-系统通知，1-预约提醒，2-预约成功，3-预约取消，4-预约过期，5-签到提醒）',
    `is_read` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否已读（0-未读，1-已读）',
    `related_id` BIGINT(20) DEFAULT NULL COMMENT '关联ID（如预约记录ID）',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `read_time` DATETIME DEFAULT NULL COMMENT '阅读时间',
    PRIMARY KEY (`message_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_is_read` (`is_read`),
    KEY `idx_type` (`type`),
    KEY `idx_create_time` (`create_time`),
    KEY `idx_user_read` (`user_id`, `is_read`),
    CONSTRAINT `fk_message_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息通知表';

-- 5. 预约规则配置表
DROP TABLE IF EXISTS `reservation_config`;
CREATE TABLE `reservation_config` (
    `config_id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '配置ID（主键）',
    `config_key` VARCHAR(100) NOT NULL COMMENT '配置键（唯一）',
    `config_value` VARCHAR(500) NOT NULL COMMENT '配置值',
    `config_name` VARCHAR(200) NOT NULL COMMENT '配置名称（描述）',
    `config_type` VARCHAR(50) NOT NULL DEFAULT 'STRING' COMMENT '配置类型（STRING-字符串，INTEGER-整数，BOOLEAN-布尔值，TIME-时间）',
    `is_enabled` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否启用（0-禁用，1-启用）',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注说明',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`config_id`),
    UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='预约规则配置表';

-- 6. 违规记录表
DROP TABLE IF EXISTS `violation_record`;
CREATE TABLE `violation_record` (
    `violation_id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '违规记录ID（主键）',
    `user_id` BIGINT(20) NOT NULL COMMENT '用户ID',
    `violation_type` TINYINT(2) NOT NULL COMMENT '违规类型（1-未签到，2-频繁取消，3-恶意占用，4-其他）',
    `violation_score` INT(11) NOT NULL DEFAULT 0 COMMENT '违规扣分（默认0，可根据违规类型设置）',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '违规描述',
    `related_id` BIGINT(20) DEFAULT NULL COMMENT '关联ID（如预约记录ID）',
    `operator_id` BIGINT(20) DEFAULT NULL COMMENT '操作员ID（管理员手动添加时记录）',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`violation_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_violation_type` (`violation_type`),
    KEY `idx_create_time` (`create_time`),
    CONSTRAINT `fk_violation_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='违规记录表';

-- 7. 用户违规统计表
DROP TABLE IF EXISTS `user_violation_summary`;
CREATE TABLE `user_violation_summary` (
    `summary_id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '统计ID（主键）',
    `user_id` BIGINT(20) NOT NULL COMMENT '用户ID',
    `total_score` INT(11) NOT NULL DEFAULT 0 COMMENT '累计违规积分（扣分总和）',
    `violation_count` INT(11) NOT NULL DEFAULT 0 COMMENT '违规次数',
    `last_violation_time` DATETIME DEFAULT NULL COMMENT '最近一次违规时间',
    `is_blacklisted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否在黑名单（0-否，1-是）',
    `blacklist_reason` VARCHAR(500) DEFAULT NULL COMMENT '加入黑名单原因',
    `blacklist_time` DATETIME DEFAULT NULL COMMENT '加入黑名单时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`summary_id`),
    UNIQUE KEY `uk_user_id` (`user_id`),
    KEY `idx_is_blacklisted` (`is_blacklisted`),
    CONSTRAINT `fk_summary_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户违规统计表';

-- 8. 座位评价表
DROP TABLE IF EXISTS `seat_review`;
CREATE TABLE `seat_review` (
    `review_id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '评价ID（主键）',
    `user_id` BIGINT(20) NOT NULL COMMENT '用户ID（评价人）',
    `seat_id` BIGINT(20) NOT NULL COMMENT '座位ID',
    `record_id` BIGINT(20) DEFAULT NULL COMMENT '预约记录ID（关联的预约）',
    `rating` TINYINT(1) NOT NULL COMMENT '评分（1-5星）',
    `content` TEXT COMMENT '评价内容',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`review_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_seat_id` (`seat_id`),
    KEY `idx_record_id` (`record_id`),
    KEY `idx_rating` (`rating`),
    KEY `idx_create_time` (`create_time`),
    UNIQUE KEY `uk_user_seat_record` (`user_id`, `seat_id`, `record_id`),
    CONSTRAINT `fk_review_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_review_seat` FOREIGN KEY (`seat_id`) REFERENCES `seat` (`seat_id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='座位评价表';

-- 9. 座位问题反馈表
DROP TABLE IF EXISTS `seat_feedback`;
CREATE TABLE `seat_feedback` (
    `feedback_id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '反馈ID（主键）',
    `user_id` BIGINT(20) NOT NULL COMMENT '用户ID（反馈人）',
    `seat_id` BIGINT(20) NOT NULL COMMENT '座位ID',
    `record_id` BIGINT(20) DEFAULT NULL COMMENT '预约记录ID（关联的预约）',
    `feedback_type` TINYINT(2) NOT NULL COMMENT '反馈类型（1-设施损坏，2-环境问题，3-噪音问题，4-其他）',
    `title` VARCHAR(200) NOT NULL COMMENT '反馈标题',
    `content` TEXT NOT NULL COMMENT '反馈内容',
    `images` VARCHAR(1000) DEFAULT NULL COMMENT '反馈图片（多个图片URL，逗号分隔）',
    `status` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '处理状态（0-待处理，1-处理中，2-已处理，3-已关闭）',
    `handler_id` BIGINT(20) DEFAULT NULL COMMENT '处理人ID（管理员）',
    `handle_time` DATETIME DEFAULT NULL COMMENT '处理时间',
    `handle_remark` VARCHAR(500) DEFAULT NULL COMMENT '处理备注',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`feedback_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_seat_id` (`seat_id`),
    KEY `idx_record_id` (`record_id`),
    KEY `idx_feedback_type` (`feedback_type`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`),
    CONSTRAINT `fk_feedback_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_feedback_seat` FOREIGN KEY (`seat_id`) REFERENCES `seat` (`seat_id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='座位问题反馈表';

-- 10. 操作日志表
DROP TABLE IF EXISTS `operation_log`;
CREATE TABLE `operation_log` (
    `log_id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '日志ID（主键）',
    `operator_id` BIGINT(20) NOT NULL COMMENT '操作员ID（管理员ID）',
    `operator_name` VARCHAR(50) DEFAULT NULL COMMENT '操作员用户名',
    `operation_type` VARCHAR(50) NOT NULL COMMENT '操作类型（如：USER_STATUS_UPDATE、SEAT_ADD、SEAT_UPDATE、SEAT_DELETE、USER_PASSWORD_RESET、USER_ROLE_UPDATE、RESERVATION_CANCEL、CONFIG_UPDATE、VIOLATION_ADD、FEEDBACK_HANDLE等）',
    `operation_desc` VARCHAR(500) NOT NULL COMMENT '操作描述',
    `module` VARCHAR(50) NOT NULL COMMENT '操作模块（如：用户管理、座位管理、预约管理、配置管理、违规管理、反馈管理等）',
    `request_method` VARCHAR(10) DEFAULT NULL COMMENT '请求方法（GET、POST、PUT、DELETE等）',
    `request_url` VARCHAR(500) DEFAULT NULL COMMENT '请求URL',
    `request_params` TEXT DEFAULT NULL COMMENT '请求参数（JSON格式）',
    `ip_address` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
    `operation_status` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '操作状态（0-失败，1-成功）',
    `error_msg` VARCHAR(1000) DEFAULT NULL COMMENT '错误信息（操作失败时记录）',
    `operation_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    PRIMARY KEY (`log_id`),
    KEY `idx_operator_id` (`operator_id`),
    KEY `idx_operation_type` (`operation_type`),
    KEY `idx_module` (`module`),
    KEY `idx_operation_time` (`operation_time`),
    KEY `idx_operator_time` (`operator_id`, `operation_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

