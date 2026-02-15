package com.example.spring_seatreservation.controller;

import com.example.spring_seatreservation.Bean.R;
import com.example.spring_seatreservation.Bean.UserViolationSummary;
import com.example.spring_seatreservation.exception.BusinessException;
import com.example.spring_seatreservation.util.RequestUtil;
import com.example.studyroom.mapper.UserViolationSummaryMapper;
import com.example.studyroom.mapper.ViolationMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户端 - 我的违规
 */
@Api(tags = "用户端-我的违规")
@RestController
@RequestMapping("/violation")
public class UserViolationController {

    @Autowired
    private ViolationMapper violationMapper;

    @Autowired
    private UserViolationSummaryMapper userViolationSummaryMapper;

    @ApiOperation(value = "我的违规记录列表", notes = "需要登录")
    @GetMapping("/my")
    public R getMyViolations(
            @ApiParam("页码") @RequestParam(defaultValue = "1") Integer page,
            @ApiParam("每页数量") @RequestParam(defaultValue = "10") Integer pageSize,
            @ApiParam("违规类型") @RequestParam(required = false) Integer violationType,
            HttpServletRequest request) {
        Long userId = RequestUtil.getUserId(request);
        if (userId == null) {
            throw new BusinessException(401, "未登录或Token无效");
        }
        if (page == null || page <= 0) page = 1;
        if (pageSize == null || pageSize <= 0) pageSize = 10;
        int offset = (page - 1) * pageSize;
        List<Map<String, Object>> list = violationMapper.selectMyViolationList(userId, violationType, offset, pageSize);
        int total = violationMapper.countMyViolationList(userId, violationType);
        return R.ok()
                .data("list", list)
                .data("total", total)
                .data("page", page)
                .data("pageSize", pageSize)
                .msg("查询成功");
    }

    @ApiOperation(value = "我的违规统计", notes = "需要登录；累计扣分与违规次数按违规记录表实时汇总，与列表数据一致")
    @GetMapping("/my/summary")
    public R getMySummary(HttpServletRequest request) {
        Long userId = RequestUtil.getUserId(request);
        if (userId == null) {
            throw new BusinessException(401, "未登录或Token无效");
        }
        // 累计扣分、违规次数：从违规记录表实时汇总，与下方列表数据一致
        Map<String, Object> realSummary = violationMapper.selectMyViolationSummary(userId);
        UserViolationSummary s = userViolationSummaryMapper.selectByUserId(userId);

        Map<String, Object> summary = new HashMap<>();
        summary.put("userId", userId);
        if (realSummary != null && !realSummary.isEmpty()) {
            Object totalScoreObj = realSummary.get("totalScore");
            Object countObj = realSummary.get("violationCount");
            summary.put("totalScore", totalScoreObj != null ? ((Number) totalScoreObj).intValue() : 0);
            summary.put("violationCount", countObj != null ? ((Number) countObj).intValue() : 0);
        } else {
            summary.put("totalScore", 0);
            summary.put("violationCount", 0);
        }
        summary.put("isBlacklisted", s != null && s.getIsBlacklisted() != null ? s.getIsBlacklisted() : 0);
        return R.ok().data("summary", summary).msg("查询成功");
    }
}
