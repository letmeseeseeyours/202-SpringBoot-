-- 只更新座位数据的区域名称（从"一楼东区"改为"东区"）
-- 如果座位表中已有数据，直接运行这个脚本更新即可

USE seatreservation;

-- 更新区域名称：将包含楼层的区域名称改为只包含方向
UPDATE `seat` SET `area` = '东区' WHERE `area` LIKE '%东区%';
UPDATE `seat` SET `area` = '西区' WHERE `area` LIKE '%西区%';

-- 如果座位表为空，才插入新数据
-- 先检查是否已有座位，如果没有再插入
INSERT INTO `seat` (`seat_number`, `area`, `status`, `seat_type`, `description`, `floor`)
SELECT * FROM (
    SELECT '1F-E-001' as seat_number, '东区' as area, 0 as status, 0 as seat_type, '普通座位' as description, 1 as floor UNION ALL
    SELECT '1F-E-002', '东区', 0, 1, '带电源座位', 1 UNION ALL
    SELECT '1F-E-003', '东区', 0, 2, '静音区座位', 1 UNION ALL
    SELECT '1F-E-004', '东区', 0, 0, '普通座位', 1 UNION ALL
    SELECT '1F-E-005', '东区', 0, 1, '带电源座位', 1 UNION ALL
    SELECT '1F-E-006', '东区', 0, 0, '普通座位', 1 UNION ALL
    SELECT '1F-E-007', '东区', 0, 0, '普通座位', 1 UNION ALL
    SELECT '1F-E-008', '东区', 0, 1, '带电源座位', 1 UNION ALL
    SELECT '1F-W-001', '西区', 0, 0, '普通座位', 1 UNION ALL
    SELECT '1F-W-002', '西区', 0, 1, '带电源座位', 1 UNION ALL
    SELECT '1F-W-003', '西区', 0, 2, '静音区座位', 1 UNION ALL
    SELECT '1F-W-004', '西区', 0, 0, '普通座位', 1 UNION ALL
    SELECT '1F-W-005', '西区', 0, 1, '带电源座位', 1 UNION ALL
    SELECT '2F-E-001', '东区', 0, 0, '普通座位', 2 UNION ALL
    SELECT '2F-E-002', '东区', 0, 1, '带电源座位', 2 UNION ALL
    SELECT '2F-E-003', '东区', 0, 2, '静音区座位', 2 UNION ALL
    SELECT '2F-E-004', '东区', 0, 0, '普通座位', 2 UNION ALL
    SELECT '2F-E-005', '东区', 0, 1, '带电源座位', 2 UNION ALL
    SELECT '2F-W-001', '西区', 0, 0, '普通座位', 2 UNION ALL
    SELECT '2F-W-002', '西区', 0, 1, '带电源座位', 2 UNION ALL
    SELECT '2F-W-003', '西区', 0, 2, '静音区座位', 2 UNION ALL
    SELECT '2F-W-004', '西区', 0, 0, '普通座位', 2 UNION ALL
    SELECT '2F-W-005', '西区', 0, 1, '带电源座位', 2
) AS temp
WHERE NOT EXISTS (SELECT 1 FROM `seat` LIMIT 1);


























































