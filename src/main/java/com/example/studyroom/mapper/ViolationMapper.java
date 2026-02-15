package com.example.studyroom.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 违规记录Mapper接口
 */
@Mapper
public interface ViolationMapper {

    /**
     * 插入违规记录
     */
    @Insert("INSERT INTO violation_record (user_id, violation_type, violation_score, description, related_id, create_time) " +
            "VALUES (#{userId}, #{violationType}, #{violationScore}, #{description}, #{relatedId}, NOW())")
    int insert(@Param("userId") Long userId,
               @Param("violationType") Integer violationType,
               @Param("violationScore") Integer violationScore,
               @Param("description") String description,
               @Param("relatedId") Long relatedId);

    /**
     * 根据违规ID查询记录
     */
    @Select("SELECT violation_id AS id, user_id, violation_type AS type, violation_score, description, related_id, status " +
            "FROM violation_record WHERE violation_id = #{violationId}")
    java.util.Map<String, Object> selectById(@Param("violationId") Long violationId);

    /**
     * 更新违规记录处理状态和处理时间、操作员
     */
    @org.apache.ibatis.annotations.Update(
            "UPDATE violation_record " +
            "SET status = #{status}, handle_time = NOW(), operator_id = #{operatorId} " +
            "WHERE violation_id = #{violationId}")
    int updateHandleInfo(@Param("violationId") Long violationId,
                         @Param("status") Integer status,
                         @Param("operatorId") Long operatorId);

    /**
     * 管理端：分页查询违规列表
     * 关联用户表、预约表、座位表，返回前端需要的字段
     */
    @Select("<script>" +
            "SELECT " +
            "  vr.violation_id  AS id, " +
            "  u.username       AS username, " +
            "  s.seat_number    AS seatNumber, " +
            "  vr.violation_type AS type, " +
            "  vr.description   AS description, " +
            "  vr.status        AS status, " +
            "  vr.create_time   AS createTime, " +
            "  vr.handle_time   AS handleTime " +
            "FROM violation_record vr " +
            "LEFT JOIN user u ON vr.user_id = u.user_id " +
            "LEFT JOIN reservation r ON vr.related_id = r.record_id " +
            "LEFT JOIN seat s ON r.seat_id = s.seat_id " +
            "<where> " +
            "  <if test='userId != null'> " +
            "    AND vr.user_id = #{userId} " +
            "  </if> " +
            "  <if test='type != null'> " +
            "    AND vr.violation_type = #{type} " +
            "  </if> " +
            "  <if test='status != null'> " +
            "    AND vr.status = #{status} " +
            "  </if> " +
            "</where> " +
            "ORDER BY vr.create_time DESC " +
            "LIMIT #{offset}, #{pageSize} " +
            "</script>")
    List<Map<String, Object>> selectAdminViolationList(@Param("userId") Long userId,
                                                       @Param("type") Integer type,
                                                       @Param("status") Integer status,
                                                       @Param("offset") Integer offset,
                                                       @Param("pageSize") Integer pageSize);

    /**
     * 管理端：统计违规记录数量
     */
    @Select("<script>" +
            "SELECT COUNT(*) " +
            "FROM violation_record vr " +
            "<where> " +
            "  <if test='userId != null'> " +
            "    AND vr.user_id = #{userId} " +
            "  </if> " +
            "  <if test='type != null'> " +
            "    AND vr.violation_type = #{type} " +
            "  </if> " +
            "  <if test='status != null'> " +
            "    AND vr.status = #{status} " +
            "  </if> " +
            "</where> " +
            "</script>")
    int countAdminViolationList(@Param("userId") Long userId,
                                @Param("type") Integer type,
                                @Param("status") Integer status);

    /**
     * 获取违规统计信息（按类型聚合）
     */
    @Select("SELECT violation_type, COUNT(*) AS count, SUM(violation_score) AS total_score " +
            "FROM violation_record " +
            "WHERE create_time BETWEEN #{startDate} AND #{endDate} " +
            "GROUP BY violation_type " +
            "ORDER BY violation_type")
    List<Map<String, Object>> getViolationStatistics(@Param("startDate") String startDate,
                                                     @Param("endDate") String endDate);

    /**
     * 统计用户在指定时间之后的违规次数（用于最近7天等窗口统计）
     */
    @Select("SELECT COUNT(*) FROM violation_record " +
            "WHERE user_id = #{userId} AND create_time >= #{sinceTime}")
    int countRecentViolations(@Param("userId") Long userId,
                              @Param("sinceTime") java.time.LocalDateTime sinceTime);

    /**
     * 用户端：我的违规记录列表（分页）
     */
    @Select("<script>" +
            "SELECT " +
            "  vr.violation_id  AS violationId, " +
            "  vr.violation_type AS violationType, " +
            "  vr.violation_score AS score, " +
            "  vr.description   AS description, " +
            "  vr.create_time   AS createTime, " +
            "  s.seat_number    AS seatNumber " +
            "FROM violation_record vr " +
            "LEFT JOIN reservation r ON vr.related_id = r.record_id " +
            "LEFT JOIN seat s ON r.seat_id = s.seat_id " +
            "WHERE vr.user_id = #{userId} " +
            "  <if test='violationType != null'> AND vr.violation_type = #{violationType} </if> " +
            "ORDER BY vr.create_time DESC " +
            "LIMIT #{offset}, #{pageSize} " +
            "</script>")
    List<Map<String, Object>> selectMyViolationList(@Param("userId") Long userId,
                                                    @Param("violationType") Integer violationType,
                                                    @Param("offset") Integer offset,
                                                    @Param("pageSize") Integer pageSize);

    /**
     * 用户端：我的违规记录数量
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM violation_record WHERE user_id = #{userId} " +
            "  <if test='violationType != null'> AND violation_type = #{violationType} </if> " +
            "</script>")
    int countMyViolationList(@Param("userId") Long userId,
                            @Param("violationType") Integer violationType);

    /**
     * 用户端：按用户实时汇总累计扣分与违规次数（与违规记录表一致）
     */
    @Select("SELECT " +
            "  COALESCE(SUM(violation_score), 0) AS totalScore, " +
            "  COUNT(*) AS violationCount " +
            "FROM violation_record WHERE user_id = #{userId}")
    Map<String, Object> selectMyViolationSummary(@Param("userId") Long userId);
}
