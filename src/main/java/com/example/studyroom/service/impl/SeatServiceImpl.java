package com.example.studyroom.service.impl;

import com.example.spring_seatreservation.Bean.R;
import com.example.spring_seatreservation.Bean.Seat;
import com.example.spring_seatreservation.Bean.dto.SeatFilterDTO;
import com.example.spring_seatreservation.exception.BusinessException;
import com.example.studyroom.mapper.SeatMapper;
import com.example.studyroom.service.SeatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 座位服务实现类
 */
@Service
public class SeatServiceImpl implements SeatService {

    @Autowired
    private SeatMapper seatMapper;

    @Override
    public R getSeatsByArea(String area) {
        if (!StringUtils.hasText(area)) {
            throw new BusinessException(400, "区域名称不能为空");
        }

        List<Seat> seats = seatMapper.selectByArea(area);
        
        Map<String, Object> data = new HashMap<>();
        data.put("list", seats);
        data.put("total", seats.size());
        data.put("page", 1);
        data.put("pageSize", seats.size());
        
        return R.ok().data("list", seats).data("total", seats.size()).msg("查询成功");
    }

    @Override
    public R filterSeats(SeatFilterDTO filterDTO) {
        if (filterDTO == null) {
            filterDTO = new SeatFilterDTO();
        }

        // 设置默认分页参数
        if (filterDTO.getPageNum() == null || filterDTO.getPageNum() <= 0) {
            filterDTO.setPageNum(1);
        }
        if (filterDTO.getPageSize() == null || filterDTO.getPageSize() <= 0) {
            filterDTO.setPageSize(20);
        }

        // 计算偏移量
        int offset = (filterDTO.getPageNum() - 1) * filterDTO.getPageSize();

        List<Seat> seats;
        int total;

        // 如果有时间段参数，使用高级筛选（排除已被预约的座位）
        if (filterDTO.getStartTime() != null && filterDTO.getEndTime() != null) {
            seats = seatMapper.selectAvailableSeats(
                    filterDTO.getArea(),
                    filterDTO.getStatus(),
                    filterDTO.getSeatType(),
                    filterDTO.getFloor(),
                    filterDTO.getKeyword(),
                    filterDTO.getStartTime(),
                    filterDTO.getEndTime(),
                    offset,
                    filterDTO.getPageSize()
            );
            total = seatMapper.countAvailableSeats(
                    filterDTO.getArea(),
                    filterDTO.getStatus(),
                    filterDTO.getSeatType(),
                    filterDTO.getFloor(),
                    filterDTO.getKeyword(),
                    filterDTO.getStartTime(),
                    filterDTO.getEndTime()
            );
        } else {
            // 普通筛选（不考虑时间段）
            seats = seatMapper.selectSeatList(
                    filterDTO.getArea(),
                    filterDTO.getStatus(),
                    filterDTO.getSeatType(),
                    filterDTO.getFloor(),
                    offset,
                    filterDTO.getPageSize()
            );
            total = seatMapper.countSeatList(
                    filterDTO.getArea(),
                    filterDTO.getStatus(),
                    filterDTO.getSeatType(),
                    filterDTO.getFloor()
            );
        }

        // 构建分页响应
        return R.ok()
                .data("list", seats)
                .data("total", total)
                .data("page", filterDTO.getPageNum())
                .data("pageSize", filterDTO.getPageSize())
                .msg("查询成功");
    }
}
