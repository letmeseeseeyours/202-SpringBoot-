package com.example.studyroom.service.impl;

import com.example.spring_seatreservation.Bean.Message;
import com.example.spring_seatreservation.Bean.R;
import com.example.spring_seatreservation.Bean.dto.PageDTO;
import com.example.spring_seatreservation.exception.BusinessException;
import com.example.studyroom.mapper.MessageMapper;
import com.example.studyroom.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 消息服务实现类
 */
@Service
public class MessageServiceImpl implements MessageService {

    @Autowired
    private MessageMapper messageMapper;

    /** 消息类型：公告（置顶展示） */
    private static final int TYPE_ANNOUNCEMENT = 7;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendMessage(Long userId, String title, String content, Integer type, Long relatedId) {
        if (userId == null || userId <= 0) {
            throw new BusinessException(400, "用户ID不能为空");
        }
        if (title == null || title.trim().isEmpty()) {
            throw new BusinessException(400, "消息标题不能为空");
        }
        if (content == null || content.trim().isEmpty()) {
            throw new BusinessException(400, "消息内容不能为空");
        }
        if (type == null) {
            throw new BusinessException(400, "消息类型不能为空");
        }

        Message message = new Message();
        message.setUserId(userId);
        message.setTitle(title.trim());
        message.setContent(content.trim());
        message.setType(type);
        message.setIsRead(0); // 0-未读
        message.setRelatedId(relatedId);
        message.setIsTop(0);  // 非置顶
        message.setCreateTime(LocalDateTime.now());

        messageMapper.insert(message);
    }

    @Override
    public R getMessageList(Long userId, PageDTO pageDTO, Integer isRead, Integer type) {
        if (userId == null || userId <= 0) {
            throw new BusinessException(400, "用户ID不能为空");
        }
        if (pageDTO == null) {
            pageDTO = new PageDTO();
        }
        if (pageDTO.getPageNum() == null || pageDTO.getPageNum() < 1) {
            pageDTO.setPageNum(1);
        }
        if (pageDTO.getPageSize() == null || pageDTO.getPageSize() < 1) {
            pageDTO.setPageSize(10);
        }
        if (pageDTO.getPageSize() > 100) {
            pageDTO.setPageSize(100);
        }

        // 1. 置顶公告（唯一一条 is_top=1）固定排最前
        Message pinned = messageMapper.selectPinnedAnnouncement();
        int totalOthers = messageMapper.countByUserId(userId, isRead, type);
        boolean showPinned = pinned != null && (type == null || type == TYPE_ANNOUNCEMENT);
        int total = totalOthers + (showPinned ? 1 : 0);

        List<Message> messages = new java.util.ArrayList<>();
        int pageNum = pageDTO.getPageNum();
        int pageSize = pageDTO.getPageSize();

        if (pinned != null && showPinned) {
            int read = messageMapper.existsUserMessageRead(userId, pinned.getMessageId());
            pinned.setIsRead(read > 0 ? 1 : 0);
        } else {
            pinned = null;
        }
        if (pinned != null && pageNum == 1) {
            messages.add(pinned);
        }
        // 2. 个人消息分页：第一页取 (pageSize-1) 条，后续每页取 pageSize 条
        int needOthers = (pinned != null && pageNum == 1) ? (pageSize - 1) : pageSize;
        int offsetOthers = (pinned != null && pageNum == 1) ? 0 : ((pageNum - 1) * pageSize - (pinned != null ? 1 : 0));
        if (needOthers > 0 && offsetOthers >= 0) {
            List<Message> others = messageMapper.selectByUserId(userId, isRead, type, offsetOthers, needOthers);
            messages.addAll(others);
        }

        return R.ok()
                .data("messages", messages)
                .data("total", total)
                .data("pageNum", pageNum)
                .data("pageSize", pageSize)
                .data("totalPages", (total + pageSize - 1) / pageSize);
    }

    @Override
    public R getUnreadCount(Long userId) {
        if (userId == null || userId <= 0) {
            throw new BusinessException(400, "用户ID不能为空");
        }
        int count = messageMapper.countUnread(userId);
        Message pinned = messageMapper.selectPinnedAnnouncement();
        if (pinned != null && messageMapper.existsUserMessageRead(userId, pinned.getMessageId()) == 0) {
            count += 1;
        }
        return R.ok().data("unreadCount", count);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R markAsRead(Long messageId, Long userId) {
        if (messageId == null || messageId <= 0) {
            throw new BusinessException(400, "消息ID不能为空");
        }
        if (userId == null || userId <= 0) {
            throw new BusinessException(400, "用户ID不能为空");
        }

        Message msg = messageMapper.selectById(messageId);
        if (msg == null) {
            throw new BusinessException(404, "消息不存在");
        }
        if (msg.getIsTop() != null && msg.getIsTop() == 1) {
            messageMapper.insertUserMessageRead(userId, messageId, LocalDateTime.now());
            return R.ok().msg("标记已读成功");
        }

        int result = messageMapper.markAsRead(messageId, userId, LocalDateTime.now());
        if (result <= 0) {
            throw new BusinessException(404, "消息不存在或无权限操作");
        }
        return R.ok().msg("标记已读成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R markAllAsRead(Long userId) {
        if (userId == null || userId <= 0) {
            throw new BusinessException(400, "用户ID不能为空");
        }
        int count = messageMapper.markAllAsRead(userId, LocalDateTime.now());
        Message pinned = messageMapper.selectPinnedAnnouncement();
        if (pinned != null) {
            messageMapper.insertUserMessageRead(userId, pinned.getMessageId(), LocalDateTime.now());
        }
        return R.ok().msg("已标记全部消息为已读").data("count", count);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R deleteMessage(Long messageId, Long userId) {
        if (messageId == null || messageId <= 0) {
            throw new BusinessException(400, "消息ID不能为空");
        }
        if (userId == null || userId <= 0) {
            throw new BusinessException(400, "用户ID不能为空");
        }
        Message msg = messageMapper.selectById(messageId);
        if (msg == null) {
            throw new BusinessException(404, "消息不存在");
        }
        if (msg.getIsTop() != null && msg.getIsTop() == 1) {
            throw new BusinessException(400, "置顶公告不可删除");
        }
        int result = messageMapper.deleteById(messageId, userId);
        if (result <= 0) {
            throw new BusinessException(404, "消息不存在或无权限操作");
        }
        return R.ok().msg("删除成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendAnnouncement(String title, String content) {
        if (title == null || title.trim().isEmpty()) {
            throw new BusinessException(400, "公告标题不能为空");
        }
        if (content == null || content.trim().isEmpty()) {
            throw new BusinessException(400, "公告内容不能为空");
        }
        LocalDateTime now = LocalDateTime.now();
        Message pinned = messageMapper.selectPinnedAnnouncement();
        if (pinned == null) {
            Message message = new Message();
            message.setTitle(title.trim());
            message.setContent(content.trim());
            message.setType(TYPE_ANNOUNCEMENT);
            message.setCreateTime(now);
            messageMapper.insertPinnedAnnouncement(message);
        } else {
            messageMapper.updatePinnedAnnouncement(title.trim(), content.trim(), now);
        }
    }
}

