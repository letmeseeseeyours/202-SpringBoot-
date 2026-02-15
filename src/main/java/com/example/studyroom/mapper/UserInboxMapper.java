package com.example.studyroom.mapper;

import com.example.spring_seatreservation.Bean.UserInbox;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户留言（发给管理员）Mapper
 */
@Mapper
public interface UserInboxMapper {

    @Insert("INSERT INTO user_inbox (from_user_id, title, content, status, create_time) " +
            "VALUES (#{fromUserId}, #{title}, #{content}, 0, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int insert(UserInbox record);

    @Select("SELECT i.id, i.from_user_id AS fromUserId, i.title, i.content, i.status, " +
            "i.reply_content AS replyContent, i.replied_at AS repliedAt, i.replied_by AS repliedBy, i.create_time AS createTime, " +
            "u.username AS fromUserName " +
            "FROM user_inbox i LEFT JOIN user u ON i.from_user_id = u.user_id " +
            "ORDER BY i.create_time DESC LIMIT #{offset}, #{pageSize}")
    List<UserInbox> selectPage(@Param("offset") int offset, @Param("pageSize") int pageSize);

    @Select("SELECT COUNT(*) FROM user_inbox")
    int count();

    @Select("SELECT i.id, i.from_user_id AS fromUserId, i.title, i.content, i.status, " +
            "i.reply_content AS replyContent, i.replied_at AS repliedAt, i.replied_by AS repliedBy, i.create_time AS createTime, " +
            "u.username AS fromUserName " +
            "FROM user_inbox i LEFT JOIN user u ON i.from_user_id = u.user_id WHERE i.id = #{id}")
    UserInbox selectById(@Param("id") Long id);

    @Update("UPDATE user_inbox SET status = 1, reply_content = #{replyContent}, replied_at = #{repliedAt}, replied_by = #{repliedBy} WHERE id = #{id}")
    int updateReply(@Param("id") Long id, @Param("replyContent") String replyContent,
                    @Param("repliedAt") LocalDateTime repliedAt, @Param("repliedBy") Long repliedBy);
}
