-- 用户「重置密码申请」表（忘记原密码时向管理员申请）
-- 执行后请重启应用

USE seatreservation;

CREATE TABLE IF NOT EXISTS `password_reset_request` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id` BIGINT(20) NOT NULL COMMENT '申请用户ID',
    `reason` VARCHAR(200) DEFAULT NULL COMMENT '申请说明（可选）',
    `status` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '状态：0-待处理，1-已处理',
    `process_admin_id` BIGINT(20) DEFAULT NULL COMMENT '处理人（管理员）ID',
    `process_time` DATETIME DEFAULT NULL COMMENT '处理时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`),
    CONSTRAINT `fk_reset_request_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='重置密码申请表';
