-- 违规记录表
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

-- 用户违规统计表（用于快速查询用户的违规统计信息）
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




































































