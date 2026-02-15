package com.example.studyroom.mapper;

import com.example.spring_seatreservation.Bean.Reservation;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 预约记录Mapper接口
 */
@Mapper
public interface ReservationMapper {

    /**
     * 插入预约记录
     */
    @Insert("INSERT INTO reservation (user_id, seat_id, start_time, end_time, status, is_checked_in, create_time, update_time) " +
            "VALUES (#{userId}, #{seatId}, #{startTime}, #{endTime}, #{status}, #{isCheckedIn}, #{createTime}, #{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "recordId")
    int insert(Reservation reservation);

    /**
     * 根据ID查询预约记录
     */
    @Select("SELECT record_id, user_id, seat_id, start_time, end_time, status, is_checked_in, check_in_time, " +
            "sign_code, sign_code_used, sign_code_expire_at, create_time, update_time, cancel_time, cancel_reason " +
            "FROM reservation WHERE record_id = #{recordId}")
    Reservation selectById(@Param("recordId") Long recordId);

    /**
     * 查询时间冲突的预约记录（同一座位在该时段是否已被占）
     */
    @Select("SELECT record_id, user_id, seat_id, start_time, end_time, status, is_checked_in, check_in_time, " +
            "create_time, update_time, cancel_time, cancel_reason " +
            "FROM reservation " +
            "WHERE seat_id = #{seatId} AND status = 0 " +
            "AND ((start_time < #{endTime} AND end_time > #{startTime}))")
    List<Reservation> selectConflictReservations(@Param("seatId") Long seatId,
                                                 @Param("startTime") LocalDateTime startTime,
                                                 @Param("endTime") LocalDateTime endTime);

    /**
     * 查询用户在该时段是否已有其他有效预约（同一用户、状态正常、时间重叠则视为重复预约）
     * 用于禁止同一用户在相同时段预约多个座位。
     */
    @Select("SELECT record_id, user_id, seat_id, start_time, end_time, status, is_checked_in, check_in_time, " +
            "sign_code, sign_code_used, sign_code_expire_at, create_time, update_time, cancel_time, cancel_reason " +
            "FROM reservation " +
            "WHERE user_id = #{userId} AND status = 0 " +
            "AND start_time < #{endTime} AND end_time > #{startTime}")
    List<Reservation> selectUserOverlappingReservations(@Param("userId") Long userId,
                                                         @Param("startTime") LocalDateTime startTime,
                                                         @Param("endTime") LocalDateTime endTime);

    /**
     * 取消预约
     */
    @Update("UPDATE reservation SET status = 1, cancel_time = #{cancelTime}, cancel_reason = #{cancelReason}, update_time = NOW() " +
            "WHERE record_id = #{recordId} AND user_id = #{userId} AND status = 0")
    int cancelReservation(@Param("recordId") Long recordId,
                          @Param("userId") Long userId,
                          @Param("cancelTime") LocalDateTime cancelTime,
                          @Param("cancelReason") String cancelReason);

    /**
     * 分页查询用户的预约记录
     */
    @Select("<script>" +
            "SELECT record_id, user_id, seat_id, start_time, end_time, status, is_checked_in, check_in_time, " +
            "create_time, update_time, cancel_time, cancel_reason " +
            "FROM reservation " +
            "WHERE user_id = #{userId} " +
            "<if test='status != null'> AND status = #{status} </if>" +
            "ORDER BY create_time DESC " +
            "LIMIT #{offset}, #{pageSize}" +
            "</script>")
    List<Reservation> selectByUserIdWithPage(@Param("userId") Long userId,
                                              @Param("status") Integer status,
                                              @Param("offset") Integer offset,
                                              @Param("pageSize") Integer pageSize);

    /**
     * 分页查询用户的预约记录（关联座位表，返回座位号、区域、预约日期，用于「我的预约」列表展示）
     */
    @Select("<script>" +
            "SELECT r.record_id, r.user_id, r.seat_id, r.start_time, r.end_time, r.status, r.is_checked_in, r.check_in_time, " +
            "r.sign_code, r.sign_code_used, r.sign_code_expire_at, r.create_time, r.update_time, r.cancel_time, r.cancel_reason, " +
            "s.seat_number AS seat_number, s.area AS area, DATE_FORMAT(r.start_time,'%Y-%m-%d') AS date " +
            "FROM reservation r " +
            "LEFT JOIN seat s ON r.seat_id = s.seat_id " +
            "WHERE r.user_id = #{userId} " +
            "<if test='status != null'> AND r.status = #{status} </if>" +
            "ORDER BY r.create_time DESC " +
            "LIMIT #{offset}, #{pageSize}" +
            "</script>")
    List<Reservation> selectByUserIdWithPageJoinSeat(@Param("userId") Long userId,
                                                       @Param("status") Integer status,
                                                       @Param("offset") Integer offset,
                                                       @Param("pageSize") Integer pageSize);

    /**
     * 统计用户的预约记录数量
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM reservation " +
            "WHERE user_id = #{userId} " +
            "<if test='status != null'> AND status = #{status} </if>" +
            "</script>")
    int countByUserId(@Param("userId") Long userId, @Param("status") Integer status);

    /**
     * 签到（同时标记签到码已使用）
     */
    @Update("UPDATE reservation SET is_checked_in = 1, check_in_time = #{checkInTime}, sign_code_used = 1, update_time = NOW() " +
            "WHERE record_id = #{recordId} AND user_id = #{userId} AND status = 0")
    int checkIn(@Param("recordId") Long recordId,
                @Param("userId") Long userId,
                @Param("checkInTime") LocalDateTime checkInTime);

    /** 【新增】写入签到码及过期时间（限时单次签到码） */
    @Update("UPDATE reservation SET sign_code = #{signCode}, sign_code_expire_at = #{signCodeExpireAt}, sign_code_used = 0, update_time = NOW() " +
            "WHERE record_id = #{recordId}")
    int updateSignCode(@Param("recordId") Long recordId,
                       @Param("signCode") String signCode,
                       @Param("signCodeExpireAt") LocalDateTime signCodeExpireAt);

    /**
     * 查询过期的预约记录（状态为0且结束时间小于当前时间）
     */
    @Select("SELECT record_id, user_id, seat_id, start_time, end_time, status, is_checked_in, check_in_time, " +
            "create_time, update_time, cancel_time, cancel_reason " +
            "FROM reservation " +
            "WHERE status = 0 AND end_time < #{now}")
    List<Reservation> selectExpired(@Param("now") LocalDateTime now);

    /**
     * 更新预约记录
     */
    @Update("UPDATE reservation SET status = #{status}, update_time = #{updateTime} " +
            "WHERE record_id = #{recordId}")
    int update(Reservation reservation);

    /**
     * 根据座位ID和状态查询预约记录
     */
    @Select("SELECT record_id, user_id, seat_id, start_time, end_time, status, is_checked_in, check_in_time, " +
            "create_time, update_time, cancel_time, cancel_reason " +
            "FROM reservation " +
            "WHERE seat_id = #{seatId} AND status = #{status}")
    List<Reservation> selectBySeatId(@Param("seatId") Long seatId, @Param("status") Integer status);

    /**
     * 查询过期预约记录（用于批量更新）
     */
    @Select("SELECT record_id, user_id, seat_id, start_time, end_time, status, is_checked_in, check_in_time, " +
            "create_time, update_time, cancel_time, cancel_reason " +
            "FROM reservation " +
            "WHERE status = 0 AND end_time < #{currentTime}")
    List<Reservation> selectExpiredReservations(@Param("currentTime") LocalDateTime currentTime);

    /**
     * 批量更新过期预约状态
     */
    @Update("UPDATE reservation SET status = 2, update_time = NOW() " +
            "WHERE status = 0 AND end_time < #{currentTime}")
    int updateExpiredReservations(@Param("currentTime") LocalDateTime currentTime);

    /**
     * 查询超时未签到的预约记录
     */
    @Select("SELECT record_id, user_id, seat_id, start_time, end_time, status, is_checked_in, check_in_time, " +
            "create_time, update_time, cancel_time, cancel_reason " +
            "FROM reservation " +
            "WHERE status = 0 AND is_checked_in = 0 " +
            "AND start_time <= DATE_ADD(#{currentTime}, INTERVAL #{timeoutMinutes} MINUTE) " +
            "AND start_time > #{currentTime}")
    List<Reservation> selectUncheckedReservations(@Param("currentTime") LocalDateTime currentTime,
                                                   @Param("timeoutMinutes") Integer timeoutMinutes);

    /**
     * 批量取消超时未签到的预约
     */
    @Update("UPDATE reservation SET status = 1, cancel_time = #{currentTime}, cancel_reason = '超时未签到自动取消', update_time = NOW() " +
            "WHERE status = 0 AND is_checked_in = 0 " +
            "AND start_time <= DATE_ADD(#{currentTime}, INTERVAL #{timeoutMinutes} MINUTE) " +
            "AND start_time > #{currentTime}")
    int cancelUncheckedReservations(@Param("currentTime") LocalDateTime currentTime,
                                     @Param("timeoutMinutes") Integer timeoutMinutes);

    /**
     * 查询座位的所有预约记录（按状态）
     */
    @Select("SELECT record_id, user_id, seat_id, start_time, end_time, status, is_checked_in, check_in_time, " +
            "create_time, update_time, cancel_time, cancel_reason " +
            "FROM reservation " +
            "WHERE seat_id = #{seatId} AND status = #{status}")
    List<Reservation> selectAllReservations(@Param("seatId") Long seatId, @Param("status") Integer status);

    /**
     * 查询即将开始的预约记录（用于提醒）
     */
    @Select("SELECT record_id, user_id, seat_id, start_time, end_time, status, is_checked_in, check_in_time, " +
            "create_time, update_time, cancel_time, cancel_reason " +
            "FROM reservation " +
            "WHERE status = 0 " +
            "AND start_time BETWEEN #{currentTime} AND DATE_ADD(#{currentTime}, INTERVAL #{reminderMinutes} MINUTE)")
    List<Reservation> selectUpcomingReservations(@Param("currentTime") LocalDateTime currentTime,
                                                  @Param("reminderMinutes") Integer reminderMinutes);

    /**
     * 按小时统计预约数量
     */
    @Select("SELECT HOUR(start_time) AS hour, COUNT(*) AS count " +
            "FROM reservation " +
            "WHERE DATE(start_time) = #{date} " +
            "GROUP BY HOUR(start_time) " +
            "ORDER BY hour")
    List<Map<String, Object>> countReservationByHour(@Param("date") String date);

    /**
     * 按周统计预约数量
     */
    @Select("SELECT DATE_FORMAT(start_time, '%Y-%u') AS week, COUNT(*) AS count " +
            "FROM reservation " +
            "WHERE start_time BETWEEN #{startDate} AND #{endDate} " +
            "GROUP BY DATE_FORMAT(start_time, '%Y-%u') " +
            "ORDER BY week")
    List<Map<String, Object>> countReservationByWeek(@Param("startDate") String startDate,
                                                      @Param("endDate") String endDate);

    /**
     * 获取热门座位（预约次数最多的座位）
     */
    @Select("SELECT s.seat_id, s.seat_number, s.area, COUNT(*) AS reservation_count " +
            "FROM reservation r " +
            "INNER JOIN seat s ON r.seat_id = s.seat_id " +
            "WHERE r.start_time BETWEEN #{startDate} AND #{endDate} " +
            "GROUP BY s.seat_id, s.seat_number, s.area " +
            "ORDER BY reservation_count DESC " +
            "LIMIT #{limit}")
    List<Map<String, Object>> getPopularSeats(@Param("startDate") String startDate,
                                              @Param("endDate") String endDate,
                                              @Param("limit") Integer limit);

    /**
     * 获取区域使用统计
     */
    @Select("SELECT s.area, COUNT(*) AS reservation_count, COUNT(DISTINCT r.user_id) AS user_count " +
            "FROM reservation r " +
            "INNER JOIN seat s ON r.seat_id = s.seat_id " +
            "WHERE r.start_time BETWEEN #{startDate} AND #{endDate} " +
            "GROUP BY s.area " +
            "ORDER BY reservation_count DESC")
    List<Map<String, Object>> getAreaUsageStatistics(@Param("startDate") String startDate,
                                                      @Param("endDate") String endDate);

    /**
     * 获取预约状态分布统计
     */
    @Select("SELECT status, COUNT(*) AS count " +
            "FROM reservation " +
            "WHERE start_time BETWEEN #{startDate} AND #{endDate} " +
            "GROUP BY status")
    List<Map<String, Object>> getReservationStatusDistribution(@Param("startDate") String startDate,
                                                                 @Param("endDate") String endDate);

    /**
     * 获取签到率统计
     */
    @Select("SELECT DATE(start_time) AS date, " +
            "COUNT(*) AS total_count, " +
            "SUM(CASE WHEN is_checked_in = 1 THEN 1 ELSE 0 END) AS checked_in_count, " +
            "ROUND(SUM(CASE WHEN is_checked_in = 1 THEN 1 ELSE 0 END) * 100.0 / COUNT(*), 2) AS check_in_rate " +
            "FROM reservation " +
            "WHERE start_time BETWEEN #{startDate} AND #{endDate} " +
            "GROUP BY DATE(start_time) " +
            "ORDER BY date")
    List<Map<String, Object>> getCheckInRateStatistics(@Param("startDate") String startDate,
                                                         @Param("endDate") String endDate);

    /**
     * 按日期统计预约数量
     */
    @Select("SELECT DATE(start_time) AS date, COUNT(*) AS count " +
            "FROM reservation " +
            "WHERE start_time BETWEEN #{startDate} AND #{endDate} " +
            "GROUP BY DATE(start_time) " +
            "ORDER BY date")
    List<Map<String, Object>> countReservationByDate(@Param("startDate") String startDate,
                                                     @Param("endDate") String endDate);

    /**
     * 统计用户在某一天内的有效预约数量（状态为0：正常）
     */
    @Select("SELECT COUNT(*) FROM reservation " +
            "WHERE user_id = #{userId} " +
            "AND status = 0 " +
            "AND start_time BETWEEN #{dayStart} AND #{dayEnd}")
    int countUserReservationsOnDate(@Param("userId") Long userId,
                                    @Param("dayStart") LocalDateTime dayStart,
                                    @Param("dayEnd") LocalDateTime dayEnd);

    /**
     * 管理端：分页查询预约列表（支持条件筛选）
     */
    @Select("<script>" +
            "SELECT " +
            "  r.record_id        AS id, " +
            "  u.username         AS username, " +
            "  s.seat_number      AS seatNumber, " +
            "  s.area             AS area, " +
            "  DATE(r.start_time) AS date, " +
            "  r.start_time       AS startTime, " +
            "  r.end_time         AS endTime, " +
            "  r.status           AS status, " +
            "  r.check_in_time    AS checkinTime, " +
            "  r.create_time      AS createTime " +
            "FROM reservation r " +
            "LEFT JOIN user u ON r.user_id = u.user_id " +
            "LEFT JOIN seat s ON r.seat_id = s.seat_id " +
            "<where> " +
            "  <if test='username != null and username != \"\"'> " +
            "    AND u.username LIKE CONCAT('%', #{username}, '%') " +
            "  </if> " +
            "  <if test='seatId != null'> " +
            "    AND r.seat_id = #{seatId} " +
            "  </if> " +
            "  <if test='status != null'> " +
            "    AND r.status = #{status} " +
            "  </if> " +
            "  <if test='startDate != null and startDate != \"\"'> " +
            "    AND DATE(r.start_time) &gt;= #{startDate} " +
            "  </if> " +
            "  <if test='endDate != null and endDate != \"\"'> " +
            "    AND DATE(r.start_time) &lt;= #{endDate} " +
            "  </if> " +
            "</where> " +
            "ORDER BY r.start_time DESC " +
            "LIMIT #{offset}, #{pageSize} " +
            "</script>")
    List<Map<String, Object>> selectAdminReservationList(@Param("username") String username,
                                                         @Param("seatId") Long seatId,
                                                         @Param("status") Integer status,
                                                         @Param("startDate") String startDate,
                                                         @Param("endDate") String endDate,
                                                         @Param("offset") Integer offset,
                                                         @Param("pageSize") Integer pageSize);

    /**
     * 管理端：统计预约数量（支持条件筛选）
     */
    @Select("<script>" +
            "SELECT COUNT(*) " +
            "FROM reservation r " +
            "LEFT JOIN user u ON r.user_id = u.user_id " +
            "<where> " +
            "  <if test='username != null and username != \"\"'> " +
            "    AND u.username LIKE CONCAT('%', #{username}, '%') " +
            "  </if> " +
            "  <if test='seatId != null'> " +
            "    AND r.seat_id = #{seatId} " +
            "  </if> " +
            "  <if test='status != null'> " +
            "    AND r.status = #{status} " +
            "  </if> " +
            "  <if test='startDate != null and startDate != \"\"'> " +
            "    AND DATE(r.start_time) &gt;= #{startDate} " +
            "  </if> " +
            "  <if test='endDate != null and endDate != \"\"'> " +
            "    AND DATE(r.start_time) &lt;= #{endDate} " +
            "  </if> " +
            "</where> " +
            "</script>")
    int countAdminReservationList(@Param("username") String username,
                                  @Param("seatId") Long seatId,
                                  @Param("status") Integer status,
                                  @Param("startDate") String startDate,
                                  @Param("endDate") String endDate);

    /**
     * 用户近 N 天最常预约的时段（按 start_time/end_time 的时间部分分组，取频次最高的一条）
     * @param userId 用户ID
     * @param since 起始时间（如 7 天前）
     * @return 一行：slot_start（如 14:00）, slot_end（如 18:00）, cnt
     */
    @Select("SELECT DATE_FORMAT(start_time,'%H:%i') AS slot_start, DATE_FORMAT(end_time,'%H:%i') AS slot_end, COUNT(*) AS cnt " +
            "FROM reservation " +
            "WHERE user_id = #{userId} AND status = 0 AND start_time >= #{since} " +
            "GROUP BY DATE_FORMAT(start_time,'%H:%i'), DATE_FORMAT(end_time,'%H:%i') " +
            "ORDER BY cnt DESC LIMIT 1")
    Map<String, Object> selectUserFrequentTimeSlot(@Param("userId") Long userId, @Param("since") LocalDateTime since);
}
