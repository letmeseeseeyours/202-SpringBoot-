package com.example.spring_seatreservation.controller;

import com.example.spring_seatreservation.Bean.R;
import com.example.spring_seatreservation.Bean.Reservation;
import com.example.spring_seatreservation.Bean.Seat;
import com.example.spring_seatreservation.exception.BusinessException;
import com.example.spring_seatreservation.util.AdminUtil;
import com.example.studyroom.mapper.ReservationMapper;
import com.example.studyroom.mapper.SeatMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理端 - 预约管理接口
 * 对应前端 /admin/reservations 相关接口
 */
@Api(tags = "预约管理（管理端）")
@RestController
@RequestMapping("/admin/reservations")
public class AdminReservationController {

    @Autowired
    private ReservationMapper reservationMapper;

    @Autowired
    private SeatMapper seatMapper;

    @Autowired
    private AdminUtil adminUtil;

    /**
     * 获取预约列表（分页）
     */
    @ApiOperation(value = "获取预约列表", notes = "需要管理员权限")
    @GetMapping
    public R getReservations(
            @ApiParam("用户名") @RequestParam(required = false) String username,
            @ApiParam("座位ID") @RequestParam(required = false) Long seatId,
            @ApiParam("预约状态：0-正常，1-已取消，2-已过期，3-已签到") @RequestParam(required = false) Integer status,
            @ApiParam("开始日期") @RequestParam(required = false) String startDate,
            @ApiParam("结束日期") @RequestParam(required = false) String endDate,
            @ApiParam("页码") @RequestParam(required = false, defaultValue = "1") Integer page,
            @ApiParam("每页数量") @RequestParam(required = false, defaultValue = "20") Integer pageSize,
            HttpServletRequest request) {
        adminUtil.checkAdmin(request);

        if (page == null || page <= 0) {
            page = 1;
        }
        if (pageSize == null || pageSize <= 0) {
            pageSize = 20;
        }
        int offset = (page - 1) * pageSize;

        List<Map<String, Object>> list = reservationMapper.selectAdminReservationList(
                username, seatId, status, startDate, endDate, offset, pageSize);
        int total = reservationMapper.countAdminReservationList(username, seatId, status, startDate, endDate);

        return R.ok()
                .data("list", list)
                .data("total", total)
                .data("page", page)
                .data("pageSize", pageSize)
                .msg("查询成功");
    }

    /**
     * 管理员取消预约
     */
    @ApiOperation(value = "管理员取消预约", notes = "需要管理员权限")
    @PostMapping("/{recordId}/cancel")
    public R cancelReservation(
            @ApiParam(value = "预约记录ID", required = true) @PathVariable Long recordId,
            HttpServletRequest request) {
        adminUtil.checkAdmin(request);
        if (recordId == null) {
            throw new BusinessException(400, "预约记录ID不能为空");
        }

        Reservation reservation = reservationMapper.selectById(recordId);
        if (reservation == null) {
            throw new BusinessException(404, "预约记录不存在");
        }

        if (reservation.getStatus() != null && reservation.getStatus() != 0) {
            throw new BusinessException(400, "该预约已取消或已过期");
        }

        LocalDateTime now = LocalDateTime.now();
        String reason = "管理员取消预约";
        int result = reservationMapper.cancelReservation(recordId, reservation.getUserId(), now, reason);
        if (result > 0) {
            // 如果需要，可以在这里更新座位状态或发送消息
            Seat seat = seatMapper.selectById(reservation.getSeatId());
            if (seat != null && seat.getStatus() != null && seat.getStatus() == 1) {
                // 简单处理：如果座位处于已预约状态，则置为空闲
                seatMapper.updateStatus(seat.getSeatId(), 0);
            }
            return R.ok().msg("取消预约成功");
        } else {
            throw new BusinessException(500, "取消预约失败");
        }
    }
}

