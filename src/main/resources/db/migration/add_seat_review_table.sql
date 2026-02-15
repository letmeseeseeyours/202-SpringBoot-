-- 座位评价表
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

-- 座位问题反馈表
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




































































