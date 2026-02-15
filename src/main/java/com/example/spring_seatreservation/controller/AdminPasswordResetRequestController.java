package com.example.spring_seatreservation.controller;

import com.example.spring_seatreservation.Bean.R;
import com.example.spring_seatreservation.exception.BusinessException;
import com.example.spring_seatreservation.util.AdminUtil;
import com.example.spring_seatreservation.util.PasswordUtil;
import com.example.spring_seatreservation.util.RequestUtil;
import com.example.studyroom.mapper.PasswordResetRequestMapper;
import com.example.studyroom.mapper.UserMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 管理端 - 用户「重置密码申请」列表与处理
 */
@Api(tags = "重置密码申请（管理端）")
@RestController
@RequestMapping("/admin/password-reset-requests")
public class AdminPasswordResetRequestController {

    @Autowired
    private PasswordResetRequestMapper passwordResetRequestMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordUtil passwordUtil;

    @Autowired
    private AdminUtil adminUtil;

    private static final String DEFAULT_PASSWORD = "123456";

    /**
     * 待处理申请列表
     */
    @ApiOperation(value = "待处理的重置密码申请列表", notes = "需要管理员权限")
    @GetMapping
    public R list(HttpServletRequest request) {
        adminUtil.checkAdmin(request);
        List<Map<String, Object>> list = passwordResetRequestMapper.selectPendingList();
        return R.ok().data("list", list).msg("查询成功");
    }

    /**
     * 重置该申请对应用户的密码并标记申请已处理
     */
    @ApiOperation(value = "重置密码并处理申请", notes = "将用户密码重置为默认密码并标记该申请已处理")
    @PutMapping("/{id}/reset-and-process")
    public R resetAndProcess(
            @ApiParam(value = "申请ID", required = true) @PathVariable Long id,
            HttpServletRequest request) {
        adminUtil.checkAdmin(request);
        Long adminId = RequestUtil.getUserId(request);

        Map<String, Object> req = passwordResetRequestMapper.selectById(id);
        if (req == null) {
            throw new BusinessException(404, "申请不存在");
        }
        if (Integer.valueOf(1).equals(req.get("status"))) {
            throw new BusinessException(400, "该申请已处理");
        }

        Object uid = req.get("userId");
        Long userId = uid instanceof Number ? ((Number) uid).longValue() : Long.parseLong(String.valueOf(uid));
        com.example.spring_seatreservation.Bean.User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "对应用户不存在");
        }

        String encoded = passwordUtil.encode(DEFAULT_PASSWORD);
        int up = userMapper.updatePassword(userId, encoded);
        if (up <= 0) {
            throw new BusinessException(500, "密码重置失败");
        }
        passwordResetRequestMapper.markProcessed(id, adminId);
        return R.ok().msg("已将该用户密码重置为：" + DEFAULT_PASSWORD + "，请通知用户登录后修改");
    }

    /**
     * 仅标记申请已处理（不重置密码）
     */
    @ApiOperation(value = "仅标记已处理", notes = "不重置密码，仅将申请标记为已处理")
    @PutMapping("/{id}/dismiss")
    public R dismiss(
            @ApiParam(value = "申请ID", required = true) @PathVariable Long id,
            HttpServletRequest request) {
        adminUtil.checkAdmin(request);
        Long adminId = RequestUtil.getUserId(request);

        Map<String, Object> req = passwordResetRequestMapper.selectById(id);
        if (req == null) {
            throw new BusinessException(404, "申请不存在");
        }
        if (Integer.valueOf(1).equals(req.get("status"))) {
            throw new BusinessException(400, "该申请已处理");
        }

        passwordResetRequestMapper.markProcessed(id, adminId);
        return R.ok().msg("已标记为已处理");
    }
}
