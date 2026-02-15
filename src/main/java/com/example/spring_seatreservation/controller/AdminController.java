package com.example.spring_seatreservation.controller;

import com.example.spring_seatreservation.Bean.R;
import com.example.spring_seatreservation.Bean.Seat;
import com.example.spring_seatreservation.exception.BusinessException;
import com.example.studyroom.mapper.SeatMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理端相关接口（主要用于座位管理）
 */
@Api(tags = "管理端接口")
@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private SeatMapper seatMapper;

    // ========== 座位管理 ==========

    /**
     * 获取座位列表（分页）
     */
    @ApiOperation(value = "获取座位列表（管理端）")
    @GetMapping("/seats")
    public R getSeats(
            @ApiParam("区域") @RequestParam(required = false) String area,
            @ApiParam("状态：0-空闲，1-已预约，2-维护中") @RequestParam(required = false) Integer status,
            @ApiParam("类型：0-普通，1-带电源，2-静音区") @RequestParam(required = false) Integer type,
            @ApiParam("楼层") @RequestParam(required = false) Integer floor,
            @ApiParam("页码") @RequestParam(required = false, defaultValue = "1") Integer page,
            @ApiParam("每页数量") @RequestParam(required = false, defaultValue = "20") Integer pageSize
    ) {
        if (page == null || page <= 0) {
            page = 1;
        }
        if (pageSize == null || pageSize <= 0) {
            pageSize = 20;
        }

        int offset = (page - 1) * pageSize;
        Integer seatType = type; // 前端的 type 对应数据库的 seat_type

        List<Seat> list = seatMapper.selectSeatList(area, status, seatType, floor, offset, pageSize);
        int total = seatMapper.countSeatList(area, status, seatType, floor);

        return R.ok()
                .data("list", list)
                .data("total", total)
                .data("page", page)
                .data("pageSize", pageSize)
                .msg("查询成功");
    }

    /**
     * 添加座位
     */
    @ApiOperation(value = "添加座位")
    @PostMapping("/seats")
    @Transactional(rollbackFor = Exception.class)
    public R addSeat(@ApiParam("座位信息") @RequestBody SeatRequest seatRequest) {
        if (seatRequest == null || seatRequest.getSeatNumber() == null || seatRequest.getArea() == null) {
            throw new BusinessException(400, "座位编号和区域不能为空");
        }

        // 简单检查是否重复（同一区域同编号）
        Seat existing = seatMapper.selectBySeatNumberAndArea(seatRequest.getSeatNumber(), seatRequest.getArea());
        if (existing != null) {
            throw new BusinessException(400, "该区域中座位编号已存在");
        }

        LocalDateTime now = LocalDateTime.now();
        Seat seat = new Seat();
        seat.setSeatNumber(seatRequest.getSeatNumber());
        seat.setArea(seatRequest.getArea());
        seat.setFloor(seatRequest.getFloor());
        seat.setStatus(seatRequest.getStatus() != null ? seatRequest.getStatus() : 0);
        seat.setSeatType(seatRequest.getType() != null ? seatRequest.getType() : 0);
        seat.setDescription(seatRequest.getDescription());
        seat.setCreateTime(now);
        seat.setUpdateTime(now);

        int result = seatMapper.insert(seat);
        if (result <= 0) {
            throw new BusinessException(500, "添加座位失败，请重试");
        }

        return R.ok().data("seat", seat).msg("添加成功");
    }

    /**
     * 更新座位
     */
    @ApiOperation(value = "更新座位")
    @PutMapping("/seats/{seatId}")
    @Transactional(rollbackFor = Exception.class)
    public R updateSeat(
            @ApiParam("座位ID") @PathVariable Long seatId,
            @ApiParam("座位信息") @RequestBody SeatRequest seatRequest) {
        if (seatId == null) {
            throw new BusinessException(400, "座位ID不能为空");
        }

        Seat seat = seatMapper.selectById(seatId);
        if (seat == null) {
            throw new BusinessException(404, "座位不存在");
        }

        if (seatRequest.getSeatNumber() != null) {
            seat.setSeatNumber(seatRequest.getSeatNumber());
        }
        if (seatRequest.getArea() != null) {
            seat.setArea(seatRequest.getArea());
        }
        if (seatRequest.getFloor() != null) {
            seat.setFloor(seatRequest.getFloor());
        }
        if (seatRequest.getStatus() != null) {
            seat.setStatus(seatRequest.getStatus());
        }
        if (seatRequest.getType() != null) {
            seat.setSeatType(seatRequest.getType());
        }
        if (seatRequest.getDescription() != null) {
            seat.setDescription(seatRequest.getDescription());
        }
        seat.setUpdateTime(LocalDateTime.now());

        int result = seatMapper.update(seat);
        if (result <= 0) {
            throw new BusinessException(500, "更新座位失败，请重试");
        }

        return R.ok().msg("更新成功");
    }

    /**
     * 删除座位
     */
    @ApiOperation(value = "删除座位")
    @DeleteMapping("/seats/{seatId}")
    @Transactional(rollbackFor = Exception.class)
    public R deleteSeat(@ApiParam("座位ID") @PathVariable Long seatId) {
        if (seatId == null) {
            throw new BusinessException(400, "座位ID不能为空");
        }

        int result = seatMapper.deleteById(seatId);
        if (result <= 0) {
            throw new BusinessException(500, "删除座位失败，请重试");
        }

        return R.ok().msg("删除成功");
    }

    /**
     * 批量删除座位
     */
    @ApiOperation(value = "批量删除座位")
    @PostMapping("/seats/batch-delete")
    @Transactional(rollbackFor = Exception.class)
    public R deleteSeats(@ApiParam("座位ID列表") @RequestBody BatchDeleteRequest request) {
        if (request == null || CollectionUtils.isEmpty(request.getSeatIds())) {
            throw new BusinessException(400, "请选择要删除的座位");
        }

        int success = 0;
        for (Long seatId : request.getSeatIds()) {
            if (seatId == null) continue;
            int result = seatMapper.deleteById(seatId);
            if (result > 0) {
                success++;
            }
        }

        return R.ok().msg("批量删除完成，共删除 " + success + " 个座位");
    }

    // ======= 内部请求 DTO =======

    /**
     * 管理端座位请求参数
     */
    public static class SeatRequest {
        private String seatNumber;
        private String area;
        private Integer floor;
        private Integer status;
        private Integer type;
        private String description;

        public String getSeatNumber() {
            return seatNumber;
        }

        public void setSeatNumber(String seatNumber) {
            this.seatNumber = seatNumber;
        }

        public String getArea() {
            return area;
        }

        public void setArea(String area) {
            this.area = area;
        }

        public Integer getFloor() {
            return floor;
        }

        public void setFloor(Integer floor) {
            this.floor = floor;
        }

        public Integer getStatus() {
            return status;
        }

        public void setStatus(Integer status) {
            this.status = status;
        }

        public Integer getType() {
            return type;
        }

        public void setType(Integer type) {
            this.type = type;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }
    }

    /**
     * 批量删除请求
     */
    public static class BatchDeleteRequest {
        private List<Long> seatIds;

        public List<Long> getSeatIds() {
            return seatIds;
        }

        public void setSeatIds(List<Long> seatIds) {
            this.seatIds = seatIds;
        }
    }
}
