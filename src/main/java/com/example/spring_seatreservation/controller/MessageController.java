package com.example.spring_seatreservation.controller;

import com.example.spring_seatreservation.Bean.R;
import com.example.spring_seatreservation.Bean.UserInbox;
import com.example.spring_seatreservation.Bean.dto.PageDTO;
import com.example.spring_seatreservation.exception.BusinessException;
import com.example.spring_seatreservation.util.RequestUtil;
import com.example.studyroom.mapper.UserInboxMapper;
import com.example.studyroom.service.MessageService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 消息通知控制器
 */
@Api(tags = "消息通知")
@RestController
@RequestMapping("/message")
public class MessageController {

    @Autowired
    private MessageService messageService;

    @Autowired
    private UserInboxMapper userInboxMapper;

    /**
     * 获取消息列表
     */
    @ApiOperation(value = "获取消息列表", notes = "需要Token，支持分页和筛选（已读/未读、消息类型）")
    @GetMapping("/list")
    public R getMessageList(
            HttpServletRequest request,
            @ApiParam("分页参数") PageDTO pageDTO,
            @ApiParam(value = "是否已读：0-未读，1-已读，不传则查询全部") @RequestParam(required = false) Integer isRead,
            @ApiParam(value = "消息类型：0-系统通知，1-预约提醒，2-预约成功，3-预约取消，4-预约过期，5-签到提醒，不传则查询全部") 
            @RequestParam(required = false) Integer type) {
        Long userId = RequestUtil.getUserId(request);
        if (userId == null) {
            return R.error().code(401).msg("未登录或Token无效");
        }
        return messageService.getMessageList(userId, pageDTO, isRead, type);
    }

    /**
     * 获取未读消息数量
     */
    @ApiOperation(value = "获取未读消息数量", notes = "需要Token，返回当前用户的未读消息数量")
    @GetMapping("/unread/count")
    public R getUnreadCount(HttpServletRequest request) {
        Long userId = RequestUtil.getUserId(request);
        if (userId == null) {
            return R.error().code(401).msg("未登录或Token无效");
        }
        return messageService.getUnreadCount(userId);
    }

    /**
     * 标记消息为已读
     */
    @ApiOperation(value = "标记消息为已读", notes = "需要Token，标记指定消息为已读状态")
    @PutMapping("/{messageId}/read")
    public R markAsRead(
            HttpServletRequest request,
            @ApiParam(value = "消息ID", required = true) @PathVariable Long messageId) {
        Long userId = RequestUtil.getUserId(request);
        if (userId == null) {
            return R.error().code(401).msg("未登录或Token无效");
        }
        return messageService.markAsRead(messageId, userId);
    }

    /**
     * 标记所有消息为已读
     */
    @ApiOperation(value = "标记所有消息为已读", notes = "需要Token，将当前用户的所有未读消息标记为已读")
    @PutMapping("/read/all")
    public R markAllAsRead(HttpServletRequest request) {
        Long userId = RequestUtil.getUserId(request);
        if (userId == null) {
            return R.error().code(401).msg("未登录或Token无效");
        }
        return messageService.markAllAsRead(userId);
    }

    /**
     * 删除消息
     */
    @ApiOperation(value = "删除消息", notes = "需要Token，删除指定消息")
    @DeleteMapping("/{messageId}")
    public R deleteMessage(
            HttpServletRequest request,
            @ApiParam(value = "消息ID", required = true) @PathVariable Long messageId) {
        Long userId = RequestUtil.getUserId(request);
        if (userId == null) {
            return R.error().code(401).msg("未登录或Token无效");
        }
        return messageService.deleteMessage(messageId, userId);
    }

    /**
     * 用户给管理员留言
     */
    @ApiOperation(value = "给管理员留言", notes = "需要Token，用户发送留言给管理员，管理员可在管理端回复")
    @PostMapping("/to-admin")
    public R sendToAdmin(
            HttpServletRequest request,
            @RequestBody Map<String, String> body) {
        Long userId = RequestUtil.getUserId(request);
        if (userId == null) {
            return R.error().code(401).msg("未登录或Token无效");
        }
        String title = body != null ? body.get("title") : null;
        String content = body != null ? body.get("content") : null;
        if (title == null || title.trim().isEmpty()) {
            throw new BusinessException(400, "请输入留言标题");
        }
        if (content == null || content.trim().isEmpty()) {
            throw new BusinessException(400, "请输入留言内容");
        }
        UserInbox inbox = new UserInbox();
        inbox.setFromUserId(userId);
        inbox.setTitle(title.trim());
        inbox.setContent(content.trim());
        userInboxMapper.insert(inbox);
        return R.ok().msg("提交成功，管理员将尽快回复");
    }
}





































































