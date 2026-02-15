package com.example.spring_seatreservation.controller;

import com.example.spring_seatreservation.Bean.R;
import com.example.spring_seatreservation.Bean.dto.LoginDTO;
import com.example.spring_seatreservation.Bean.dto.RegisterDTO;
import com.example.spring_seatreservation.Bean.dto.UpdatePasswordDTO;
import com.example.spring_seatreservation.Bean.dto.UpdateProfileDTO;
import com.example.spring_seatreservation.util.RequestUtil;
import com.example.studyroom.mapper.PasswordResetRequestMapper;
import com.example.studyroom.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.Map;

/**
 * 用户认证控制器
 */
@Api(tags = "用户认证")
@RestController
@RequestMapping("/auth")
@Validated
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordResetRequestMapper passwordResetRequestMapper;

    /**
     * 用户登录
     */
    @ApiOperation(value = "用户登录", notes = "用户登录接口，返回JWT Token")
    @PostMapping("/login")
    public R login(
            @ApiParam(value = "登录信息", required = true) @Valid @RequestBody LoginDTO loginDTO) {
        return userService.login(loginDTO);
    }

    /**
     * 用户注册
     */
    @ApiOperation(value = "用户注册", notes = "新用户注册接口")
    @PostMapping("/register")
    public R register(
            @ApiParam(value = "注册信息", required = true) @Valid @RequestBody RegisterDTO registerDTO) {
        return userService.register(registerDTO);
    }

    /**
     * 获取当前用户信息
     */
    @ApiOperation(value = "获取当前用户信息", notes = "需要Token，从Token中解析用户信息")
    @GetMapping("/user/info")
    public R getUserInfo(HttpServletRequest request) {
        Long userId = RequestUtil.getUserId(request);
        if (userId == null) {
            return R.error().code(401).msg("未登录或Token无效");
        }
        return userService.getUserInfo(userId);
    }

    /**
     * 修改个人信息
     */
    @ApiOperation(value = "修改个人信息", notes = "需要Token，用户可以修改真实姓名、学号、手机号、邮箱等信息")
    @PutMapping("/user/profile")
    public R updateProfile(
            HttpServletRequest request,
            @ApiParam(value = "个人信息更新数据", required = true) @Valid @RequestBody UpdateProfileDTO updateProfileDTO) {
        Long userId = RequestUtil.getUserId(request);
        if (userId == null) {
            return R.error().code(401).msg("未登录或Token无效");
        }
        return userService.updateProfile(userId, updateProfileDTO);
    }

    /**
     * 修改密码
     */
    @ApiOperation(value = "修改密码", notes = "需要Token，用户需要提供原密码和新密码")
    @PutMapping("/user/password")
    public R updatePassword(
            HttpServletRequest request,
            @ApiParam(value = "密码更新数据", required = true) @Valid @RequestBody UpdatePasswordDTO updatePasswordDTO) {
        Long userId = RequestUtil.getUserId(request);
        if (userId == null) {
            return R.error().code(401).msg("未登录或Token无效");
        }
        return userService.updatePassword(userId, updatePasswordDTO);
    }

    /**
     * 更新用户头像（上传后把 URL 存库，刷新/重登后仍保留）
     */
    @ApiOperation(value = "更新用户头像", notes = "需要Token，传入头像 URL（通常由上传接口返回）")
    @PutMapping("/user/avatar")
    public R updateAvatar(HttpServletRequest request, @RequestBody Map<String, String> body) {
        Long userId = RequestUtil.getUserId(request);
        if (userId == null) {
            return R.error().code(401).msg("未登录或Token无效");
        }
        String avatar = body != null ? body.get("avatar") : null;
        return userService.updateAvatar(userId, avatar);
    }

    /**
     * 申请重置密码（忘记原密码时向管理员申请）
     */
    @ApiOperation(value = "申请重置密码", notes = "需要Token，提交后由管理员在管理端处理")
    @PostMapping("/password-reset-request")
    public R requestPasswordReset(HttpServletRequest request, @RequestBody(required = false) Map<String, String> body) {
        Long userId = RequestUtil.getUserId(request);
        if (userId == null) {
            return R.error().code(401).msg("未登录或Token无效");
        }
        String reason = (body != null && body.containsKey("reason")) ? body.get("reason") : null;
        if (reason != null && reason.length() > 200) {
            reason = reason.substring(0, 200);
        }
        int rows = passwordResetRequestMapper.insert(userId, reason);
        if (rows > 0) {
            return R.ok().msg("申请已提交，请等待管理员处理。处理后将把密码重置为默认密码，请注意查收消息或联系管理员。");
        }
        return R.error().code(500).msg("提交失败，请重试");
    }
}

