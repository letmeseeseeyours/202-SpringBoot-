package com.example.studyroom.mapper;

import com.example.spring_seatreservation.Bean.UserViolationSummary;
import org.apache.ibatis.annotations.*;

/**
 * 用户违规统计 Mapper
 */
@Mapper
public interface UserViolationSummaryMapper {

    /**
     * 根据用户ID查询统计记录
     */
    @Select("SELECT summary_id AS summaryId, user_id AS userId, total_score AS totalScore, violation_count AS violationCount, " +
            "last_violation_time AS lastViolationTime, is_blacklisted AS isBlacklisted, blacklist_reason AS blacklistReason, " +
            "blacklist_time AS blacklistTime, update_time AS updateTime " +
            "FROM user_violation_summary WHERE user_id = #{userId}")
    UserViolationSummary selectByUserId(@Param("userId") Long userId);

    /**
     * 插入新的统计记录
     */
    @Insert("INSERT INTO user_violation_summary (user_id, total_score, violation_count, last_violation_time, " +
            "is_blacklisted, update_time) " +
            "VALUES (#{userId}, #{totalScore}, #{violationCount}, #{lastViolationTime}, " +
            "#{isBlacklisted}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "summaryId", keyColumn = "summary_id")
    int insert(UserViolationSummary summary);

    /**
     * 更新统计记录
     */
    @Update("UPDATE user_violation_summary SET total_score = #{totalScore}, violation_count = #{violationCount}, " +
            "last_violation_time = #{lastViolationTime}, is_blacklisted = #{isBlacklisted}, " +
            "blacklist_reason = #{blacklistReason}, blacklist_time = #{blacklistTime}, update_time = NOW() " +
            "WHERE summary_id = #{summaryId}")
    int update(UserViolationSummary summary);

    /**
     * 分页查询黑名单用户（is_blacklisted=1），关联用户名
     */
    @Select("SELECT s.summary_id AS summaryId, s.user_id AS userId, u.username AS username, " +
            "s.violation_count AS violationCount, s.total_score AS totalScore, " +
            "s.blacklist_reason AS blacklistReason, s.blacklist_time AS blacklistTime, s.update_time AS updateTime " +
            "FROM user_violation_summary s " +
            "LEFT JOIN user u ON s.user_id = u.user_id " +
            "WHERE s.is_blacklisted = 1 " +
            "ORDER BY s.blacklist_time DESC " +
            "LIMIT #{offset}, #{pageSize}")
    java.util.List<java.util.Map<String, Object>> selectBlacklistPage(@Param("offset") int offset, @Param("pageSize") int pageSize);

    /**
     * 统计黑名单用户数量
     */
    @Select("SELECT COUNT(*) FROM user_violation_summary WHERE is_blacklisted = 1")
    int countBlacklist();

    /**
     * 解除用户黑名单
     */
    @Update("UPDATE user_violation_summary SET is_blacklisted = 0, blacklist_reason = NULL, blacklist_time = NULL, update_time = NOW() " +
            "WHERE user_id = #{userId}")
    int clearBlacklist(@Param("userId") Long userId);
}

