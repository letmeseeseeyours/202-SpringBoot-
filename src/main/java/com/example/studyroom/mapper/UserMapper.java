package com.example.studyroom.mapper;

import com.example.spring_seatreservation.Bean.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

/**
 * 用户表 Mapper
 */
@Mapper
public interface UserMapper {

    /**
     * 根据主键 ID 查询用户
     */
    @Select("SELECT user_id, username, password, real_name, student_id, phone, email, avatar, status, role, create_time, update_time " +
            "FROM `user` WHERE user_id = #{id}")
    User selectById(Long id);

    /**
     * 根据用户名查询用户
     */
    @Select("SELECT user_id, username, password, real_name, student_id, phone, email, avatar, status, role " +
            "FROM `user` WHERE username = #{username}")
    User selectByUsername(String username);

    /**
     * 根据学号/工号查询用户
     */
    @Select("SELECT user_id, username, password, real_name, student_id, phone, email, status, role " +
            "FROM `user` WHERE student_id = #{studentId}")
    User selectByStudentId(String studentId);

    /**
     * 根据手机号查询用户
     */
    @Select("SELECT user_id, username, password, real_name, student_id, phone, email, status, role " +
            "FROM `user` WHERE phone = #{phone}")
    User selectByPhone(String phone);

    /**
     * 检查学号是否被「除指定用户外」的其他用户使用（用于修改资料时的唯一性校验，避免库中多条相同学号时 selectOne 报错）
     */
    @Select("SELECT user_id, username, password, real_name, student_id, phone, email, status, role " +
            "FROM `user` WHERE student_id = #{studentId} AND user_id != #{excludeUserId} LIMIT 1")
    User selectByStudentIdExcludingUserId(@Param("studentId") String studentId, @Param("excludeUserId") Long excludeUserId);

    /**
     * 检查手机号是否被「除指定用户外」的其他用户使用（用于修改资料时的唯一性校验，避免库中多条相同手机号时 selectOne 报错）
     */
    @Select("SELECT user_id, username, password, real_name, student_id, phone, email, status, role " +
            "FROM `user` WHERE phone = #{phone} AND user_id != #{excludeUserId} LIMIT 1")
    User selectByPhoneExcludingUserId(@Param("phone") String phone, @Param("excludeUserId") Long excludeUserId);

    /**
     * 插入新用户（用于导入）
     */
    @org.apache.ibatis.annotations.Insert(
            "INSERT INTO `user` (username, password, real_name, student_id, phone, email, status, role, create_time, update_time) " +
            "VALUES (#{username}, #{password}, #{realName}, #{studentId}, #{phone}, #{email}, #{status}, #{role}, NOW(), NOW())")
    int insert(User user);

    /**
     * 获取用户注册趋势统计
     */
    @Select("SELECT DATE(create_time) AS date, COUNT(*) AS count " +
            "FROM `user` " +
            "WHERE create_time BETWEEN #{startDate} AND #{endDate} " +
            "GROUP BY DATE(create_time) " +
            "ORDER BY date")
    List<Map<String, Object>> getUserRegistrationTrend(@Param("startDate") String startDate,
                                                        @Param("endDate") String endDate);

    /**
     * 更新用户个人信息
     */
    @org.apache.ibatis.annotations.Update(
            "UPDATE `user` SET real_name = #{realName}, student_id = #{studentId}, phone = #{phone}, email = #{email}, " +
            "update_time = NOW() WHERE user_id = #{userId}")
    int updateProfile(@Param("userId") Long userId,
                      @Param("realName") String realName,
                      @Param("studentId") String studentId,
                      @Param("phone") String phone,
                      @Param("email") String email);

    /**
     * 更新用户密码
     */
    @Update(
            "UPDATE `user` SET password = #{password}, update_time = NOW() WHERE user_id = #{userId}")
    int updatePassword(@Param("userId") Long userId,
                       @Param("password") String password);

    /**
     * 更新用户头像 URL
     */
    @Update("UPDATE `user` SET avatar = #{avatar}, update_time = NOW() WHERE user_id = #{userId}")
    int updateAvatar(@Param("userId") Long userId, @Param("avatar") String avatar);

    /**
     * 管理端：分页查询用户列表
     */
    @Select("<script>" +
            "SELECT " +
            "  u.user_id       AS id, " +
            "  u.username, " +
            "  u.real_name     AS nickname, " +
            "  u.email, " +
            "  u.phone, " +
            "  u.role, " +
            "  u.status, " +
            "  u.create_time   AS createTime, " +
            "  IFNULL(s.violation_count, 0) AS violationCount, " +
            "  IFNULL(s.is_blacklisted, 0) AS isBlacklisted, " +
            "  s.blacklist_time AS blacklistTime " +
            "FROM `user` u " +
            "LEFT JOIN user_violation_summary s ON u.user_id = s.user_id " +
            "<where> " +
            "  <if test='username != null and username != \"\"'> " +
            "    AND u.username LIKE CONCAT('%', #{username}, '%') " +
            "  </if> " +
            "  <if test='role != null'> " +
            "    AND u.role = #{role} " +
            "  </if> " +
            "  <if test='status != null'> " +
            "    AND u.status = #{status} " +
            "  </if> " +
            "</where> " +
            "ORDER BY u.create_time DESC " +
            "LIMIT #{offset}, #{pageSize} " +
            "</script>")
    List<Map<String, Object>> selectAdminUserList(@Param("username") String username,
                                                  @Param("role") Integer role,
                                                  @Param("status") Integer status,
                                                  @Param("offset") Integer offset,
                                                  @Param("pageSize") Integer pageSize);

    /**
     * 管理端：统计用户数量
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM `user` " +
            "<where> " +
            "  <if test='username != null and username != \"\"'> " +
            "    AND username LIKE CONCAT('%', #{username}, '%') " +
            "  </if> " +
            "  <if test='role != null'> " +
            "    AND role = #{role} " +
            "  </if> " +
            "  <if test='status != null'> " +
            "    AND status = #{status} " +
            "  </if> " +
            "</where> " +
            "</script>")
    int countAdminUserList(@Param("username") String username,
                           @Param("role") Integer role,
                           @Param("status") Integer status);

    /**
     * 管理端：更新用户状态
     */
    @Update("UPDATE `user` SET status = #{status}, update_time = NOW() WHERE user_id = #{userId}")
    int updateStatus(@Param("userId") Long userId, @Param("status") Integer status);

    /**
     * 统计用户总数
     */
    @Select("SELECT COUNT(*) FROM `user`")
    int countAll();

    /**
     * 查询所有正常状态用户的 ID（用于群发公告等）
     * 用户状态：0-正常，1-禁用，故只取 status = 0
     */
    @Select("SELECT user_id FROM `user` WHERE status = 0")
    List<Long> selectAllUserIds();
}
