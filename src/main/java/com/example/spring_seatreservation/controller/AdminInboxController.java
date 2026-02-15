package com.example.spring_seatreservation.controller;

import com.example.spring_seatreservation.Bean.Message;
import com.example.spring_seatreservation.Bean.R;
import com.example.spring_seatreservation.Bean.UserInbox;
import com.example.spring_seatreservation.exception.BusinessException;
import com.example.spring_seatreservation.util.AdminUtil;
import com.example.spring_seatreservation.util.RequestUtil;
import com.example.studyroom.mapper.MessageMapper;
import com.example.studyroom.mapper.UserInboxMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理端 - 用户留言（用户发给管理员的留言，管理员可回复）
 */
@Api(tags = "管理端-用户留言")
@RestController
@RequestMapping("/admin/inbox")
public class AdminInboxController {

    @Autowired
    private UserInboxMapper userInboxMapper;

    @Autowired
    private MessageMapper messageMapper;

    @Autowired
    private AdminUtil adminUtil;

    /** 消息类型：管理员回复 */
    private static final int MESSAGE_TYPE_ADMIN_REPLY = 6;

    /**
     * 分页获取用户留言列表
     */
    @ApiOperation(value = "用户留言列表", notes = "需要管理员权限")
    @GetMapping
    public R getInboxList(
            @ApiParam("页码") @RequestParam(defaultValue = "1") Integer page,
            @ApiParam("每页数量") @RequestParam(defaultValue = "20") Integer pageSize,
            HttpServletRequest request) {
        adminUtil.checkAdmin(request);
        if (page == null || page < 1) page = 1;
        if (pageSize == null || pageSize < 1) pageSize = 20;
        int offset = (page - 1) * pageSize;
        List<UserInbox> list = userInboxMapper.selectPage(offset, pageSize);
        int total = userInboxMapper.count();
        Map<String, Object> data = new HashMap<>();
        data.put("list", list);
        data.put("total", total);
        data.put("page", page);
        data.put("pageSize", pageSize);
        return R.ok().data("list", list).data("total", total).data("page", page).data("pageSize", pageSize).msg("查询成功");
    }

    /**
     * 管理员回复用户留言（回复内容会以系统消息形式发给该用户）
     */
    @ApiOperation(value = "回复用户留言", notes = "需要管理员权限，回复后将作为系统消息发送给该用户")
    @PostMapping("/{id}/reply")
    public R reply(
            @ApiParam(value = "留言ID", required = true) @PathVariable Long id,
            @RequestBody Map<String, String> body,
            HttpServletRequest request) {
        adminUtil.checkAdmin(request);
        Long adminUserId = RequestUtil.getUserId(request);
        if (adminUserId == null) {
            throw new BusinessException(401, "未登录");
        }
        String content = body != null ? body.get("content") : null;
        if (content == null || content.trim().isEmpty()) {
            throw new BusinessException(400, "请输入回复内容");
        }
        UserInbox inbox = userInboxMapper.selectById(id);
        if (inbox == null) {
            throw new BusinessException(404, "留言不存在");
        }
        if (inbox.getStatus() != null && inbox.getStatus() == 1) {
            throw new BusinessException(400, "该留言已回复过");
        }
        LocalDateTime now = LocalDateTime.now();
        userInboxMapper.updateReply(id, content.trim(), now, adminUserId);

        // 给用户发一条系统消息（管理员回复）
        Message msg = new Message();
        msg.setUserId(inbox.getFromUserId());
        msg.setTitle("管理员回复：" + inbox.getTitle());
        msg.setContent(content.trim());
        msg.setType(MESSAGE_TYPE_ADMIN_REPLY);
        msg.setIsRead(0);
        msg.setRelatedId(id);
        msg.setCreateTime(now);
        messageMapper.insert(msg);

        return R.ok().msg("回复成功，用户将收到消息通知");
    }
}
