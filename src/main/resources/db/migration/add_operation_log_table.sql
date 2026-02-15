-- 操作日志表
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



































































