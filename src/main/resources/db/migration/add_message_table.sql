-- 添加消息通知表
-- 执行时间：2024-12-09

USE seatreservation;

-- 创建消息通知表
CREATE TABLE IF NOT EXISTS `message` (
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





































































