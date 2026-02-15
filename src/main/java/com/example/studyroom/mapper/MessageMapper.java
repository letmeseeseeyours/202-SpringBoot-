package com.example.studyroom.mapper;

import com.example.spring_seatreservation.Bean.Message;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 消息Mapper接口
 */
@Mapper
public interface MessageMapper {

    /**
     * 插入消息
     * @param message 消息信息
     * @return 影响行数
     */
    int insert(Message message);

    /**
     * 根据消息ID查询消息
     * @param messageId 消息ID
     * @return 消息信息
     */
    Message selectById(@Param("messageId") Long messageId);

    /**
     * 根据用户ID查询消息列表（分页）
     * @param userId 用户ID
     * @param isRead 是否已读（可选，null表示查询全部）
     * @param type 消息类型（可选，null表示查询全部）
     * @param offset 偏移量
     * @param pageSize 每页数量
     * @return 消息列表
     */
    List<Message> selectByUserId(@Param("userId") Long userId,
                                 @Param("isRead") Integer isRead,
                                 @Param("type") Integer type,
                                 @Param("offset") Integer offset,
                                 @Param("pageSize") Integer pageSize);

    /**
     * 统计用户的消息数量
     * @param userId 用户ID
     * @param isRead 是否已读（可选，null表示查询全部）
     * @param type 消息类型（可选，null表示查询全部）
     * @return 消息数量
     */
    int countByUserId(@Param("userId") Long userId,
                     @Param("isRead") Integer isRead,
                     @Param("type") Integer type);

    /**
     * 标记消息为已读
     * @param messageId 消息ID
     * @param userId 用户ID（验证权限）
     * @param readTime 阅读时间
     * @return 影响行数
     */
    int markAsRead(@Param("messageId") Long messageId,
                   @Param("userId") Long userId,
                   @Param("readTime") LocalDateTime readTime);

    /**
     * 批量标记消息为已读
     * @param userId 用户ID
     * @param readTime 阅读时间
     * @return 影响行数
     */
    int markAllAsRead(@Param("userId") Long userId,
                     @Param("readTime") LocalDateTime readTime);

    /**
     * 删除消息
     * @param messageId 消息ID
     * @param userId 用户ID（验证权限）
     * @return 影响行数
     */
    int deleteById(@Param("messageId") Long messageId,
                  @Param("userId") Long userId);

    /**
     * 统计未读消息数量
     * @param userId 用户ID
     * @return 未读消息数量
     */
    int countUnread(@Param("userId") Long userId);

    /**
     * 检查是否已发送过指定预约的提醒消息
     * @param userId 用户ID
     * @param type 消息类型（1-预约提醒）
     * @param relatedId 关联ID（预约记录ID）
     * @return 消息数量（>0表示已发送过）
     */
    int countReminderMessage(@Param("userId") Long userId,
                            @Param("type") Integer type,
                            @Param("relatedId") Long relatedId);

    /** 查询唯一置顶公告（is_top=1） */
    Message selectPinnedAnnouncement();

    /** 插入置顶公告（仅在没有时调用） */
    int insertPinnedAnnouncement(Message message);

    /** 更新置顶公告标题、内容、发布时间 */
    int updatePinnedAnnouncement(@Param("title") String title,
                                 @Param("content") String content,
                                 @Param("createTime") LocalDateTime createTime);

    /** 记录用户对某条消息的已读（置顶公告每人独立已读） */
    int insertUserMessageRead(@Param("userId") Long userId,
                              @Param("messageId") Long messageId,
                              @Param("readTime") LocalDateTime readTime);

    /** 用户是否已读该消息（用于置顶公告） */
    int existsUserMessageRead(@Param("userId") Long userId, @Param("messageId") Long messageId);
}


