package com.example.spring_seatreservation.controller;

import com.example.spring_seatreservation.Bean.R;
import com.example.spring_seatreservation.util.AdminUtil;
import com.example.studyroom.service.MessageService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 管理端 - 发布公告（向所有用户发送公告消息，学生端置顶展示）
 */
@Api(tags = "管理端-发布公告")
@RestController
@RequestMapping("/admin")
public class AdminAnnouncementController {

    @Autowired
    private MessageService messageService;

    @Autowired
    private AdminUtil adminUtil;

    @ApiOperation(value = "发布公告", notes = "需要管理员权限，向所有正常用户发送公告，学生端消息中心会置顶显示")
    @PostMapping("/announcement")
    public R publishAnnouncement(
            @RequestBody Map<String, String> body,
            HttpServletRequest request) {
        adminUtil.checkAdmin(request);
        String title = body != null ? body.get("title") : null;
        String content = body != null ? body.get("content") : null;
        messageService.sendAnnouncement(title, content);
        return R.ok().msg("公告已更新，将在消息中心置顶展示");
    }
}
