package com.example.spring_seatreservation.controller;

import com.example.spring_seatreservation.Bean.R;
import com.example.spring_seatreservation.Bean.StudyRoom;
import com.example.spring_seatreservation.util.AdminUtil;
import com.example.studyroom.mapper.StudyRoomMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.List;

/**
 * 【新增】自习室位置配置管理（用于签到位置验证，≤50米允许签到）
 */
@Api(tags = "自习室位置配置")
@RestController
@RequestMapping("/admin/study-rooms")
public class AdminStudyRoomController {

    @Autowired
    private StudyRoomMapper studyRoomMapper;
    @Autowired
    private AdminUtil adminUtil;

    @ApiOperation(value = "获取自习室列表", notes = "需要管理员权限，用于配置经纬度")
    @GetMapping
    public R list(HttpServletRequest request) {
        adminUtil.checkAdmin(request);
        List<StudyRoom> list = studyRoomMapper.selectAll();
        return R.ok().data("list", list).msg("查询成功");
    }

    @ApiOperation(value = "更新自习室经纬度", notes = "需要管理员权限")
    @PutMapping("/{id}")
    public R update(
            HttpServletRequest request,
            @ApiParam("自习室ID") @PathVariable Long id,
            @RequestBody java.util.Map<String, Object> body) {
        adminUtil.checkAdmin(request);
        StudyRoom room = studyRoomMapper.selectById(id);
        if (room == null) {
            return R.error().code(404).msg("自习室不存在");
        }
        if (body.get("latitude") != null) {
            room.setLatitude(new BigDecimal(body.get("latitude").toString()));
        }
        if (body.get("longitude") != null) {
            room.setLongitude(new BigDecimal(body.get("longitude").toString()));
        }
        if (body.get("name") != null) {
            room.setName(body.get("name").toString());
        }
        int n = studyRoomMapper.update(room);
        return n > 0 ? R.ok().msg("更新成功") : R.error().code(500).msg("更新失败");
    }
}
