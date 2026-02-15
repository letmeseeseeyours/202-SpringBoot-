package com.example.studyroom.service;

import com.example.spring_seatreservation.Bean.R;

/**
 * 数据统计服务接口
 */
public interface StatisticsService {

    /**
     * 获取预约趋势统计（按小时）
     * @param date 日期（格式：yyyy-MM-dd）
     * @return 统计结果
     */
    R getReservationTrendByHour(String date);

    /**
     * 获取预约趋势统计（按星期）
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 统计结果
     */
    R getReservationTrendByWeek(String startDate, String endDate);

    /**
     * 获取热门座位排行
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param limit 返回数量（默认Top 10）
     * @return 统计结果
     */
    R getPopularSeats(String startDate, String endDate, Integer limit);

    /**
     * 获取区域使用率统计
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 统计结果
     */
    R getAreaUsageStatistics(String startDate, String endDate);

    /**
     * 获取预约状态分布统计
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 统计结果
     */
    R getReservationStatusDistribution(String startDate, String endDate);

    /**
     * 获取用户注册趋势统计
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 统计结果
     */
    R getUserRegistrationTrend(String startDate, String endDate);

    /**
     * 获取违规情况统计
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 统计结果
     */
    R getViolationStatistics(String startDate, String endDate);

    /**
     * 获取签到率统计
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 统计结果
     */
    R getCheckInRateStatistics(String startDate, String endDate);

    /**
     * 获取座位评价统计
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 统计结果
     */
    R getSeatReviewStatistics(String startDate, String endDate);

    /**
     * 获取综合统计报表
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 统计结果
     */
    R getComprehensiveReport(String startDate, String endDate);

    /**
     * 获取统计概览（总用户数、总座位数等）
     * @return 统计结果
     */
    R getOverview();

    /**
     * 获取按日期统计的预约趋势
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 统计结果
     */
    R getReservationTrendByDate(String startDate, String endDate);
}



































































