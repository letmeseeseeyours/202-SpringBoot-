-- 更新座位数据：将区域名称从"一楼东区"等改为"东区"、"西区"
-- 注意：此脚本会更新现有座位的区域名称

USE seatreservation;

-- 更新一楼东区 -> 东区
UPDATE `seat` SET `area` = '东区' WHERE `area` = '一楼东区' AND `floor` = 1;

-- 更新一楼西区 -> 西区
UPDATE `seat` SET `area` = '西区' WHERE `area` = '一楼西区' AND `floor` = 1;

-- 更新二楼东区 -> 东区
UPDATE `seat` SET `area` = '东区' WHERE `area` = '二楼东区' AND `floor` = 2;

-- 更新二楼西区 -> 西区
UPDATE `seat` SET `area` = '西区' WHERE `area` = '二楼西区' AND `floor` = 2;

-- 如果座位表是空的，则插入新的测试数据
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
) AS new_seats
WHERE NOT EXISTS (
    SELECT 1 FROM `seat` s 
    WHERE s.seat_number = new_seats.seat_number 
    AND s.area = new_seats.area
);


























































