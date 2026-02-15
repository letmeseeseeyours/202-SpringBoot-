package com.example.studyroom.service.impl;

import com.example.spring_seatreservation.Bean.R;
import com.example.studyroom.mapper.ReservationMapper;
import com.example.studyroom.mapper.SeatReviewMapper;
import com.example.studyroom.mapper.UserMapper;
import com.example.studyroom.mapper.ViolationMapper;
import com.example.studyroom.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据统计服务实现类
 */
@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Autowired
    private ReservationMapper reservationMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ViolationMapper violationMapper;

    @Autowired
    private SeatReviewMapper seatReviewMapper;

    @Autowired
    private com.example.studyroom.mapper.SeatMapper seatMapper;

    @Override
    public R getReservationTrendByHour(String date) {
        if (!StringUtils.hasText(date)) {
            date = LocalDateTime.now().toString().substring(0, 10);
        }

        List<Map<String, Object>> statistics = reservationMapper.countReservationByHour(date);
        return R.ok().data("statistics", statistics);
    }

    @Override
    public R getReservationTrendByWeek(String startDate, String endDate) {
        if (!StringUtils.hasText(startDate)) {
            startDate = LocalDateTime.now().minusDays(30).toString().substring(0, 10);
        }
        if (!StringUtils.hasText(endDate)) {
            endDate = LocalDateTime.now().toString().substring(0, 10);
        }

        List<Map<String, Object>> statistics = reservationMapper.countReservationByWeek(startDate, endDate);
        return R.ok().data("statistics", statistics);
    }

    @Override
    public R getPopularSeats(String startDate, String endDate, Integer limit) {
        if (!StringUtils.hasText(startDate)) {
            startDate = LocalDateTime.now().minusDays(7).toString().substring(0, 10);
        }
        if (!StringUtils.hasText(endDate)) {
            endDate = LocalDateTime.now().toString().substring(0, 10);
        }
        if (limit == null || limit <= 0) {
            limit = 10;
        }
        if (limit > 100) {
            limit = 100;
        }

        List<Map<String, Object>> statistics = reservationMapper.getPopularSeats(startDate, endDate, limit);
        return R.ok().data("statistics", statistics);
    }

    @Override
    public R getAreaUsageStatistics(String startDate, String endDate) {
        if (!StringUtils.hasText(startDate)) {
            startDate = LocalDateTime.now().minusDays(7).toString().substring(0, 10);
        }
        if (!StringUtils.hasText(endDate)) {
            endDate = LocalDateTime.now().toString().substring(0, 10);
        }

        List<Map<String, Object>> statistics = reservationMapper.getAreaUsageStatistics(startDate, endDate);
        return R.ok().data("statistics", statistics);
    }

    @Override
    public R getReservationStatusDistribution(String startDate, String endDate) {
        if (!StringUtils.hasText(startDate)) {
            startDate = LocalDateTime.now().minusDays(7).toString().substring(0, 10);
        }
        if (!StringUtils.hasText(endDate)) {
            endDate = LocalDateTime.now().toString().substring(0, 10);
        }

        List<Map<String, Object>> statistics = reservationMapper.getReservationStatusDistribution(startDate, endDate);
        return R.ok().data("statistics", statistics);
    }

    @Override
    public R getUserRegistrationTrend(String startDate, String endDate) {
        if (!StringUtils.hasText(startDate)) {
            startDate = LocalDateTime.now().minusDays(30).toString().substring(0, 10);
        }
        if (!StringUtils.hasText(endDate)) {
            endDate = LocalDateTime.now().toString().substring(0, 10);
        }

        List<Map<String, Object>> statistics = userMapper.getUserRegistrationTrend(startDate, endDate);
        return R.ok().data("statistics", statistics);
    }

    @Override
    public R getViolationStatistics(String startDate, String endDate) {
        if (!StringUtils.hasText(startDate)) {
            startDate = LocalDateTime.now().minusDays(30).toString().substring(0, 10);
        }
        if (!StringUtils.hasText(endDate)) {
            endDate = LocalDateTime.now().toString().substring(0, 10);
        }

        List<Map<String, Object>> statistics = violationMapper.getViolationStatistics(startDate, endDate);
        return R.ok().data("statistics", statistics);
    }

    @Override
    public R getCheckInRateStatistics(String startDate, String endDate) {
        if (!StringUtils.hasText(startDate)) {
            startDate = LocalDateTime.now().minusDays(7).toString().substring(0, 10);
        }
        if (!StringUtils.hasText(endDate)) {
            endDate = LocalDateTime.now().toString().substring(0, 10);
        }

        List<Map<String, Object>> statistics = reservationMapper.getCheckInRateStatistics(startDate, endDate);
        return R.ok().data("statistics", statistics);
    }

    @Override
    public R getSeatReviewStatistics(String startDate, String endDate) {
        if (!StringUtils.hasText(startDate)) {
            startDate = LocalDateTime.now().minusDays(30).toString().substring(0, 10);
        }
        if (!StringUtils.hasText(endDate)) {
            endDate = LocalDateTime.now().toString().substring(0, 10);
        }

        List<Map<String, Object>> statistics = seatReviewMapper.getSeatReviewStatistics(startDate, endDate);
        return R.ok().data("statistics", statistics);
    }

    @Override
    public R getComprehensiveReport(String startDate, String endDate) {
        if (!StringUtils.hasText(startDate)) {
            startDate = LocalDateTime.now().minusDays(30).toString().substring(0, 10);
        }
        if (!StringUtils.hasText(endDate)) {
            endDate = LocalDateTime.now().toString().substring(0, 10);
        }

        Map<String, Object> report = new HashMap<>();

        // 预约趋势（按日期）
        List<Map<String, Object>> reservationTrend = reservationMapper.countReservationByDate(startDate, endDate);
        report.put("reservationTrend", reservationTrend);

        // 预约状态分布
        List<Map<String, Object>> statusDistribution = reservationMapper.getReservationStatusDistribution(startDate, endDate);
        report.put("statusDistribution", statusDistribution);

        // 区域使用率
        List<Map<String, Object>> areaUsage = reservationMapper.getAreaUsageStatistics(startDate, endDate);
        report.put("areaUsage", areaUsage);

        // 热门座位（Top 10）
        List<Map<String, Object>> popularSeats = reservationMapper.getPopularSeats(startDate, endDate, 10);
        report.put("popularSeats", popularSeats);

        // 用户注册趋势
        List<Map<String, Object>> registrationTrend = userMapper.getUserRegistrationTrend(startDate, endDate);
        report.put("registrationTrend", registrationTrend);

        // 违规情况
        List<Map<String, Object>> violationStats = violationMapper.getViolationStatistics(startDate, endDate);
        report.put("violationStats", violationStats);

        // 签到率统计
        List<Map<String, Object>> checkInRate = reservationMapper.getCheckInRateStatistics(startDate, endDate);
        report.put("checkInRate", checkInRate);

        // 座位评价统计
        List<Map<String, Object>> reviewStats = seatReviewMapper.getSeatReviewStatistics(startDate, endDate);
        report.put("reviewStats", reviewStats);

        return R.ok().data("report", report);
    }

    /**
     * 统计概览：总用户数、总座位数等
     */
    @Override
    public R getOverview() {
        Map<String, Object> statistics = new HashMap<>();
        // 总用户数
        int totalUsers = userMapper.countAll();
        statistics.put("totalUsers", totalUsers);
        // 总座位数
        int totalSeats = seatMapper.countAll();
        statistics.put("totalSeats", totalSeats);
        return R.ok().data("statistics", statistics);
    }

    /**
     * 按日期统计预约数量（用于折线图）
     */
    @Override
    public R getReservationTrendByDate(String startDate, String endDate) {
        if (!StringUtils.hasText(startDate)) {
            startDate = LocalDateTime.now().minusDays(30).toString().substring(0, 10);
        }
        if (!StringUtils.hasText(endDate)) {
            endDate = LocalDateTime.now().toString().substring(0, 10);
        }
        List<Map<String, Object>> statistics = reservationMapper.countReservationByDate(startDate, endDate);
        return R.ok().data("statistics", statistics);
    }
}



































































