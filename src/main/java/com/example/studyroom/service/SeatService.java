package com.example.studyroom.service;

import com.example.spring_seatreservation.Bean.R;
import com.example.spring_seatreservation.Bean.dto.SeatFilterDTO;

/**
 * 座位服务接口
 */
public interface SeatService {

    /**
     * 根据区域查询座位信息（含状态）
     * @param area 区域名称（如：东区、西区）
     * @return 座位列表
     */
    R getSeatsByArea(String area);

    /**
     * 高级筛选查询座位列表
     * 支持多条件筛选：区域、类型、状态、楼层、关键字搜索
     * 支持时间段筛选：查询指定时间段内可用的座位（排除已被预约的座位）
     * @param filterDTO 筛选条件
     * @return 座位列表
     */
    R filterSeats(SeatFilterDTO filterDTO);
}


