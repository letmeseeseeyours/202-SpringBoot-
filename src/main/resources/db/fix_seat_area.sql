-- 修复座位区域名称：将"一楼东区"等改为"东区"、"西区"
-- 执行这个脚本即可更新现有座位的区域名称

USE seatreservation;

-- 方法1：直接更新（推荐，最简单）
UPDATE `seat` SET `area` = '东区' WHERE `area` IN ('一楼东区', '二楼东区', '三楼东区');
UPDATE `seat` SET `area` = '西区' WHERE `area` IN ('一楼西区', '二楼西区', '三楼西区');

-- 如果您的座位表中区域名称还有其他格式，可以使用模糊匹配：
-- UPDATE `seat` SET `area` = '东区' WHERE `area` LIKE '%东区%';
-- UPDATE `seat` SET `area` = '西区' WHERE `area` LIKE '%西区%';

-- 查看更新结果（可选）
-- SELECT seat_id, seat_number, area, floor FROM `seat` ORDER BY floor, area, seat_number;


























































