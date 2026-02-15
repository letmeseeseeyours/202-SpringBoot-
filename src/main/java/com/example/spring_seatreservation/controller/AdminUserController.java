package com.example.spring_seatreservation.controller;

import com.example.spring_seatreservation.Bean.R;
import com.example.spring_seatreservation.annotation.OperationLog;
import com.example.spring_seatreservation.exception.BusinessException;
import com.example.spring_seatreservation.util.AdminUtil;
import com.example.spring_seatreservation.util.PasswordUtil;
import com.example.studyroom.mapper.UserMapper;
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
 * 管理端 - 用户管理接口
 * 对应前端 /admin/users 相关接口
 */
@Api(tags = "用户管理（管理端）")
@RestController
@RequestMapping("/admin/users")
public class AdminUserController {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordUtil passwordUtil;

    @Autowired
    private AdminUtil adminUtil;

    /**
     * 获取用户列表（分页）
     */
    @ApiOperation(value = "获取用户列表", notes = "需要管理员权限")
    @GetMapping
    public R getUsers(
            @ApiParam("用户名关键字") @RequestParam(required = false) String username,
            @ApiParam("角色：0-普通用户，1-管理员") @RequestParam(required = false) Integer role,
            @ApiParam("状态：0-正常，1-禁用") @RequestParam(required = false) Integer status,
            @ApiParam("页码") @RequestParam(required = false, defaultValue = "1") Integer page,
            @ApiParam("每页数量") @RequestParam(required = false, defaultValue = "20") Integer pageSize,
            HttpServletRequest request) {
        adminUtil.checkAdmin(request);

        if (page == null || page <= 0) {
            page = 1;
        }
        if (pageSize == null || pageSize <= 0) {
            pageSize = 20;
        }
        int offset = (page - 1) * pageSize;

        List<Map<String, Object>> list = userMapper.selectAdminUserList(username, role, status, offset, pageSize);
        int total = userMapper.countAdminUserList(username, role, status);

        return R.ok()
                .data("list", list)
                .data("total", total)
                .data("page", page)
                .data("pageSize", pageSize)
                .msg("查询成功");
    }

    /**
     * 重置用户密码
     */
    @ApiOperation(value = "重置用户密码", notes = "需要管理员权限，将密码重置为默认值")
    @OperationLog(operationType = "USER_PASSWORD_RESET", operationDesc = "重置用户密码", module = "用户管理")
    @PutMapping("/{userId}/reset-password")
    public R resetPassword(
            @ApiParam(value = "用户ID", required = true) @PathVariable Long userId,
            HttpServletRequest request) {
        adminUtil.checkAdmin(request);
        if (userId == null) {
            throw new BusinessException(400, "用户ID不能为空");
        }

        com.example.spring_seatreservation.Bean.User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }

        // 默认密码可以后续改为从配置读取
        String defaultPassword = "123456";
        String encoded = passwordUtil.encode(defaultPassword);
        int result = userMapper.updatePassword(userId, encoded);
        if (result > 0) {
            return R.ok().msg("密码重置成功，默认密码为：" + defaultPassword);
        } else {
            throw new BusinessException(500, "密码重置失败");
        }
    }

    /**
     * 更新用户状态
     */
    @ApiOperation(value = "更新用户状态", notes = "需要管理员权限，启用/禁用用户")
    @OperationLog(operationType = "USER_STATUS_UPDATE", operationDesc = "更新用户状态", module = "用户管理")
    @PutMapping("/{userId}/status")
    public R updateUserStatus(
            @ApiParam(value = "用户ID", required = true) @PathVariable Long userId,
            @ApiParam(value = "状态：0-正常，1-禁用", required = true) @RequestBody Map<String, Integer> body,
            HttpServletRequest request) {
        adminUtil.checkAdmin(request);
        if (userId == null) {
            throw new BusinessException(400, "用户ID不能为空");
        }
        Integer status = body != null ? body.get("status") : null;
        if (status == null) {
            throw new BusinessException(400, "状态不能为空");
        }

        int result = userMapper.updateStatus(userId, status);
        if (result > 0) {
            return R.ok().msg("状态更新成功");
        } else {
            throw new BusinessException(500, "状态更新失败");
        }
    }
}

