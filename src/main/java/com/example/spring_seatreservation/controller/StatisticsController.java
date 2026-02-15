package com.example.spring_seatreservation.controller;

import com.example.spring_seatreservation.Bean.R;
import com.example.spring_seatreservation.util.AdminUtil;
import com.example.studyroom.service.StatisticsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 数据统计报表控制器
 */
@Api(tags = "数据统计报表")
@RestController
@RequestMapping("/admin/statistics")
@Validated
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @Autowired
    private AdminUtil adminUtil;

    /**
     * 获取预约趋势统计（按小时）
     */
    @ApiOperation(value = "预约趋势统计（按小时）", notes = "需要管理员权限，统计指定日期每小时预约数量")
    @GetMapping("/trend/hour")
    public R getReservationTrendByHour(
            @ApiParam(value = "日期（格式：yyyy-MM-dd）", example = "2024-01-15") @RequestParam(required = false) String date,
            HttpServletRequest request) {
        adminUtil.checkAdmin(request);
        return statisticsService.getReservationTrendByHour(date);
    }

    /**
     * 获取统计概览（总用户数、总座位数等）
     */
    @ApiOperation(value = "统计概览", notes = "需要管理员权限，返回总用户数、总座位数等信息")
    @GetMapping("/overview")
    public R getOverview(HttpServletRequest request) {
        adminUtil.checkAdmin(request);
        return statisticsService.getOverview();
    }

    /**
     * 获取预约趋势统计（按日期）
     */
    @ApiOperation(value = "预约趋势统计（按日期）", notes = "需要管理员权限，统计指定日期范围内每日预约数量")
    @GetMapping("/reservations")
    public R getReservationTrendByDate(
            @ApiParam(value = "开始日期", example = "2024-01-01") @RequestParam(required = false) String startDate,
            @ApiParam(value = "结束日期", example = "2024-01-31") @RequestParam(required = false) String endDate,
            HttpServletRequest request) {
        adminUtil.checkAdmin(request);
        return statisticsService.getReservationTrendByDate(startDate, endDate);
    }

    /**
     * 获取预约趋势统计（按星期）
     */
    @ApiOperation(value = "预约趋势统计（按星期）", notes = "需要管理员权限，统计指定日期范围内每周预约数量")
    @GetMapping("/trend/week")
    public R getReservationTrendByWeek(
            @ApiParam(value = "开始日期", example = "2024-01-01") @RequestParam(required = false) String startDate,
            @ApiParam(value = "结束日期", example = "2024-01-31") @RequestParam(required = false) String endDate,
            HttpServletRequest request) {
        adminUtil.checkAdmin(request);
        return statisticsService.getReservationTrendByWeek(startDate, endDate);
    }

    /**
     * 获取热门座位排行
     */
    @ApiOperation(value = "热门座位排行", notes = "需要管理员权限，统计指定日期范围内预约次数最多的座位")
    @GetMapping("/popular-seats")
    public R getPopularSeats(
            @ApiParam(value = "开始日期", example = "2024-01-01") @RequestParam(required = false) String startDate,
            @ApiParam(value = "结束日期", example = "2024-01-31") @RequestParam(required = false) String endDate,
            @ApiParam(value = "返回数量（默认10，最大100）", example = "10") @RequestParam(required = false) Integer limit,
            HttpServletRequest request) {
        adminUtil.checkAdmin(request);
        return statisticsService.getPopularSeats(startDate, endDate, limit);
    }

    /**
     * 获取区域使用率统计
     */
    @ApiOperation(value = "区域使用率统计", notes = "需要管理员权限，统计各区域的座位使用情况")
    @GetMapping("/area-usage")
    public R getAreaUsageStatistics(
            @ApiParam(value = "开始日期", example = "2024-01-01") @RequestParam(required = false) String startDate,
            @ApiParam(value = "结束日期", example = "2024-01-31") @RequestParam(required = false) String endDate,
            HttpServletRequest request) {
        adminUtil.checkAdmin(request);
        return statisticsService.getAreaUsageStatistics(startDate, endDate);
    }

    /**
     * 获取预约状态分布统计
     */
    @ApiOperation(value = "预约状态分布统计", notes = "需要管理员权限，统计各状态预约的数量分布")
    @GetMapping("/status-distribution")
    public R getReservationStatusDistribution(
            @ApiParam(value = "开始日期", example = "2024-01-01") @RequestParam(required = false) String startDate,
            @ApiParam(value = "结束日期", example = "2024-01-31") @RequestParam(required = false) String endDate,
            HttpServletRequest request) {
        adminUtil.checkAdmin(request);
        return statisticsService.getReservationStatusDistribution(startDate, endDate);
    }

    /**
     * 获取用户注册趋势统计
     */
    @ApiOperation(value = "用户注册趋势统计", notes = "需要管理员权限，统计指定日期范围内每日新注册用户数量")
    @GetMapping("/user-registration")
    public R getUserRegistrationTrend(
            @ApiParam(value = "开始日期", example = "2024-01-01") @RequestParam(required = false) String startDate,
            @ApiParam(value = "结束日期", example = "2024-01-31") @RequestParam(required = false) String endDate,
            HttpServletRequest request) {
        adminUtil.checkAdmin(request);
        return statisticsService.getUserRegistrationTrend(startDate, endDate);
    }

    /**
     * 获取违规情况统计
     */
    @ApiOperation(value = "违规情况统计", notes = "需要管理员权限，统计各类型违规的数量和扣分情况")
    @GetMapping("/violation")
    public R getViolationStatistics(
            @ApiParam(value = "开始日期", example = "2024-01-01") @RequestParam(required = false) String startDate,
            @ApiParam(value = "结束日期", example = "2024-01-31") @RequestParam(required = false) String endDate,
            HttpServletRequest request) {
        adminUtil.checkAdmin(request);
        return statisticsService.getViolationStatistics(startDate, endDate);
    }

    /**
     * 获取签到率统计
     */
    @ApiOperation(value = "签到率统计", notes = "需要管理员权限，统计每日预约的签到率")
    @GetMapping("/check-in-rate")
    public R getCheckInRateStatistics(
            @ApiParam(value = "开始日期", example = "2024-01-01") @RequestParam(required = false) String startDate,
            @ApiParam(value = "结束日期", example = "2024-01-31") @RequestParam(required = false) String endDate,
            HttpServletRequest request) {
        adminUtil.checkAdmin(request);
        return statisticsService.getCheckInRateStatistics(startDate, endDate);
    }

    /**
     * 获取座位评价统计
     */
    @ApiOperation(value = "座位评价统计", notes = "需要管理员权限，统计每日评价数量和评分分布")
    @GetMapping("/review")
    public R getSeatReviewStatistics(
            @ApiParam(value = "开始日期", example = "2024-01-01") @RequestParam(required = false) String startDate,
            @ApiParam(value = "结束日期", example = "2024-01-31") @RequestParam(required = false) String endDate,
            HttpServletRequest request) {
        adminUtil.checkAdmin(request);
        return statisticsService.getSeatReviewStatistics(startDate, endDate);
    }

    /**
     * 获取综合统计报表
     */
    @ApiOperation(value = "综合统计报表", notes = "需要管理员权限，返回包含多种统计数据的综合报表")
    @GetMapping("/comprehensive")
    public R getComprehensiveReport(
            @ApiParam(value = "开始日期", example = "2024-01-01") @RequestParam(required = false) String startDate,
            @ApiParam(value = "结束日期", example = "2024-01-31") @RequestParam(required = false) String endDate,
            HttpServletRequest request) {
        adminUtil.checkAdmin(request);
        return statisticsService.getComprehensiveReport(startDate, endDate);
    }
}



































































