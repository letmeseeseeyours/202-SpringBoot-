-- 修复座位评价表 rating 字段：TINYINT(1) 易被 JDBC 当布尔处理导致 5 星读成 4 星，改为 SMALLINT 保证 1-5 正确返回
-- 执行后需重启应用

USE seatreservation;

ALTER TABLE `seat_review`
  MODIFY COLUMN `rating` SMALLINT NOT NULL COMMENT '评分（1-5星）';
