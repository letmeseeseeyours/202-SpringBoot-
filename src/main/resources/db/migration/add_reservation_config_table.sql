-- 预约规则配置表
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

-- 插入默认配置数据
INSERT INTO `reservation_config` (`config_key`, `config_value`, `config_name`, `config_type`, `is_enabled`, `remark`) VALUES
('max_advance_days', '7', '最大提前预约天数', 'INTEGER', 1, '用户可以提前多少天预约座位（天）'),
('max_reservations_per_day', '3', '每天最大预约次数', 'INTEGER', 1, '每个用户每天最多可以预约多少次'),
('min_reservation_duration', '60', '最小预约时长（分钟）', 'INTEGER', 1, '每次预约的最小时长（分钟）'),
('max_reservation_duration', '360', '最大预约时长（分钟）', 'INTEGER', 1, '每次预约的最大时长（分钟）'),
('reservation_start_time', '08:00', '预约允许开始时间', 'TIME', 1, '用户可以预约的开始时间（格式：HH:mm）'),
('reservation_end_time', '22:00', '预约允许结束时间', 'TIME', 1, '用户可以预约的结束时间（格式：HH:mm）'),
('check_in_advance_minutes', '30', '签到提前时间（分钟）', 'INTEGER', 1, '预约开始前多少分钟可以签到'),
('check_in_timeout_minutes', '15', '签到超时时间（分钟）', 'INTEGER', 1, '预约开始后多少分钟内必须签到，否则自动取消'),
('reminder_minutes', '30', '预约提醒时间（分钟）', 'INTEGER', 1, '预约开始前多少分钟发送提醒消息');




































































