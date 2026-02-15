package com.example.studyroom.service;

import com.example.spring_seatreservation.Bean.R;
import com.example.spring_seatreservation.Bean.dto.PageDTO;

/**
 * 消息服务接口
 */
public interface MessageService {

    /**
     * 发送消息
     * @param userId 用户ID
     * @param title 消息标题
     * @param content 消息内容
     * @param type 消息类型（0-系统通知，1-预约提醒，2-预约成功，3-预约取消，4-预约过期，5-签到提醒）
     * @param relatedId 关联ID（可选，如预约记录ID）
     */
    void sendMessage(Long userId, String title, String content, Integer type, Long relatedId);

    /**
     * 获取消息列表
     * @param userId 用户ID
     * @param pageDTO 分页参数
     * @param isRead 是否已读（可选，null表示查询全部）
     * @param type 消息类型（可选，null表示查询全部）
     * @return 消息列表
     */
    R getMessageList(Long userId, PageDTO pageDTO, Integer isRead, Integer type);

    /**
     * 获取未读消息数量
     * @param userId 用户ID
     * @return 未读消息数量
     */
    R getUnreadCount(Long userId);

    /**
     * 标记消息为已读
     * @param messageId 消息ID
     * @param userId 用户ID
     * @return 操作结果
     */
    R markAsRead(Long messageId, Long userId);

    /**
     * 标记所有消息为已读
     * @param userId 用户ID
     * @return 操作结果
     */
    R markAllAsRead(Long userId);

    /**
     * 删除消息
     * @param messageId 消息ID
     * @param userId 用户ID
     * @return 操作结果
     */
    R deleteMessage(Long messageId, Long userId);

    /**
     * 发布公告：向所有正常状态用户发送一条 type=7 的公告消息
     * @param title 公告标题
     * @param content 公告内容
     */
    void sendAnnouncement(String title, String content);
}





































































