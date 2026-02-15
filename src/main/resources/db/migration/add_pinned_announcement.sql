-- 置顶公告：message 表增加 is_top，新增 user_message_read 表（置顶公告每人独立已读状态）
-- 执行后：唯一一条置顶公告为 is_top=1、user_id 为 NULL（全员可见），已读状态存于 user_message_read

USE seatreservation;

-- 1. message 表增加 is_top，并允许 user_id 为 NULL（置顶公告为全员消息）
ALTER TABLE `message`
  ADD COLUMN `is_top` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否置顶（0-否，1-是，全局仅一条）' AFTER `read_time`;

-- 删除外键以便置顶公告行可使用 user_id=NULL（若之前已删过此外键可注释本行）
ALTER TABLE `message` DROP FOREIGN KEY `fk_message_user`;

ALTER TABLE `message` MODIFY COLUMN `user_id` BIGINT(20) NULL COMMENT '用户ID（NULL 表示置顶公告，全员可见）';

ALTER TABLE `message` ADD KEY `idx_is_top` (`is_top`);

-- 2. 用户对置顶公告的已读记录（每人独立）
CREATE TABLE IF NOT EXISTS `user_message_read` (
  `user_id` BIGINT(20) NOT NULL COMMENT '用户ID',
  `message_id` BIGINT(20) NOT NULL COMMENT '消息ID（置顶公告）',
  `read_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '阅读时间',
  PRIMARY KEY (`user_id`, `message_id`),
  KEY `idx_message_id` (`message_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户对置顶公告的已读记录';
