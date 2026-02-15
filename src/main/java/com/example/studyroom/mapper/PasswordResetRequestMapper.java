package com.example.studyroom.mapper;

import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

/**
 * 重置密码申请表 Mapper
 */
@Mapper
public interface PasswordResetRequestMapper {

    @Insert("INSERT INTO `password_reset_request` (user_id, reason, status, create_time) " +
            "VALUES (#{userId}, #{reason}, 0, NOW())")
    int insert(@Param("userId") Long userId, @Param("reason") String reason);

    /**
     * 管理端：待处理列表（含申请人用户名）
     */
    @Select("SELECT r.id, r.user_id AS userId, r.reason, r.status, r.create_time AS createTime, " +
            "u.username FROM `password_reset_request` r " +
            "JOIN `user` u ON r.user_id = u.user_id " +
            "WHERE r.status = 0 ORDER BY r.create_time ASC")
    List<Map<String, Object>> selectPendingList();

    @Select("SELECT id, user_id AS userId, reason, status, process_admin_id AS processAdminId, " +
            "process_time AS processTime, create_time AS createTime " +
            "FROM `password_reset_request` WHERE id = #{id}")
    Map<String, Object> selectById(@Param("id") Long id);

    @Update("UPDATE `password_reset_request` SET status = 1, process_admin_id = #{adminId}, process_time = NOW() WHERE id = #{id}")
    int markProcessed(@Param("id") Long id, @Param("adminId") Long adminId);
}
