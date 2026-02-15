-- 用户给管理员的留言表（管理员可回复，回复后以系统消息形式发给用户）
CREATE TABLE IF NOT EXISTS `user_inbox` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
    `from_user_id` BIGINT(20) NOT NULL COMMENT '发件人用户ID',
    `title` VARCHAR(200) NOT NULL COMMENT '留言标题',
    `content` TEXT NOT NULL COMMENT '留言内容',
    `status` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '状态：0-待回复，1-已回复',
    `reply_content` TEXT DEFAULT NULL COMMENT '管理员回复内容',
    `replied_at` DATETIME DEFAULT NULL COMMENT '回复时间',
    `replied_by` BIGINT(20) DEFAULT NULL COMMENT '回复人（管理员）用户ID',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_from_user_id` (`from_user_id`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`),
    CONSTRAINT `fk_inbox_from_user` FOREIGN KEY (`from_user_id`) REFERENCES `user` (`user_id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户给管理员的留言（支持管理员回复）';
