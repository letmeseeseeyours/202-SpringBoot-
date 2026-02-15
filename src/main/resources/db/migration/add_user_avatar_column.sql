-- 用户表增加头像字段（头像 URL 存库，换头像后刷新/重登仍保留）
-- 执行后请重启应用

USE seatreservation;

ALTER TABLE `user` ADD COLUMN `avatar` VARCHAR(500) DEFAULT NULL COMMENT '头像URL' AFTER `email`;
