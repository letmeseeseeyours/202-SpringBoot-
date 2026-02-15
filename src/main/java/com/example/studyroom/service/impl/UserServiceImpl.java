package com.example.studyroom.service.impl;

import com.example.spring_seatreservation.Bean.R;
import com.example.spring_seatreservation.Bean.User;
import com.example.spring_seatreservation.Bean.dto.LoginDTO;
import com.example.spring_seatreservation.Bean.dto.RegisterDTO;
import com.example.spring_seatreservation.Bean.dto.UpdatePasswordDTO;
import com.example.spring_seatreservation.Bean.dto.UpdateProfileDTO;
import com.example.spring_seatreservation.exception.BusinessException;
import com.example.spring_seatreservation.util.JwtUtil;
import com.example.spring_seatreservation.util.PasswordUtil;
import com.example.studyroom.mapper.UserMapper;
import com.example.studyroom.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordUtil passwordUtil;

    /**
     * 用户登录
     */
    @Override
    public R login(LoginDTO loginDTO) {
        if (loginDTO == null || !StringUtils.hasText(loginDTO.getUsername())
                || !StringUtils.hasText(loginDTO.getPassword())) {
            throw new BusinessException(400, "用户名和密码不能为空");
        }

        User user = userMapper.selectByUsername(loginDTO.getUsername());
        if (user == null) {
            throw new BusinessException(401, "用户名或密码错误");
        }

        // 校验密码
        if (!passwordUtil.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }

        // 校验用户状态
        if (user.getStatus() != null && user.getStatus() == 1) {
            throw new BusinessException(403, "账号已被禁用，请联系管理员");
        }

        // 生成 Token
        String token = jwtUtil.generateToken(user.getUserId(), user.getUsername());

        return R.ok()
                .msg("登录成功")
                .data("token", token)
                .data("userInfo", user);
    }

    /**
     * 用户注册
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public R register(RegisterDTO registerDTO) {
        if (registerDTO == null || !StringUtils.hasText(registerDTO.getUsername())
                || !StringUtils.hasText(registerDTO.getPassword())) {
            throw new BusinessException(400, "用户名和密码不能为空");
        }

        // 检查用户名是否已存在
        User existing = userMapper.selectByUsername(registerDTO.getUsername());
        if (existing != null) {
            throw new BusinessException(400, "用户名已存在");
        }

        // 检查学号唯一
        if (StringUtils.hasText(registerDTO.getStudentId())) {
            existing = userMapper.selectByStudentId(registerDTO.getStudentId());
            if (existing != null) {
                throw new BusinessException(400, "学号已存在");
            }
        }

        // 检查手机号唯一
        if (StringUtils.hasText(registerDTO.getPhone())) {
            existing = userMapper.selectByPhone(registerDTO.getPhone());
            if (existing != null) {
                throw new BusinessException(400, "手机号已存在");
            }
        }

        // 构建用户实体
        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(passwordUtil.encode(registerDTO.getPassword()));
        user.setRealName(registerDTO.getRealName());
        user.setStudentId(registerDTO.getStudentId());
        user.setPhone(registerDTO.getPhone());
        user.setEmail(registerDTO.getEmail());
        user.setStatus(0); // 默认正常
        user.setRole(0);   // 默认普通用户
        LocalDateTime now = LocalDateTime.now();
        user.setCreateTime(now);
        user.setUpdateTime(now);

        int result = userMapper.insert(user);
        if (result <= 0) {
            throw new BusinessException(500, "注册失败，请重试");
        }

        return R.ok().msg("注册成功");
    }

    /**
     * 根据用户ID获取用户信息
     */
    @Override
    public R getUserInfo(Long userId) {
        if (userId == null) {
            throw new BusinessException(400, "用户ID不能为空");
        }
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        return R.ok().data("userInfo", user);
    }

    /**
     * 修改个人信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public R updateProfile(Long userId, UpdateProfileDTO updateProfileDTO) {
        if (userId == null) {
            throw new BusinessException(400, "用户ID不能为空");
        }
        if (updateProfileDTO == null) {
            throw new BusinessException(400, "更新数据不能为空");
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }

        // 避免 null 导致 SQL 或驱动异常，统一转为空字符串
        String realName = StringUtils.hasText(updateProfileDTO.getRealName()) ? updateProfileDTO.getRealName().trim() : "";
        String studentId = updateProfileDTO.getStudentId() != null ? updateProfileDTO.getStudentId().trim() : "";
        String phone = updateProfileDTO.getPhone() != null ? updateProfileDTO.getPhone().trim() : "";
        String email = updateProfileDTO.getEmail() != null ? updateProfileDTO.getEmail().trim() : "";

        // 学号唯一性校验：只检查是否有「其他用户」占用该学号（排除当前用户，且 LIMIT 1 避免库中重复数据导致 selectOne 多结果异常）
        if (StringUtils.hasText(studentId)) {
            User other = userMapper.selectByStudentIdExcludingUserId(studentId, userId);
            if (other != null) {
                throw new BusinessException(400, "学号已被其他用户使用");
            }
        }

        // 手机号唯一性校验：只检查是否有「其他用户」占用该手机号（排除当前用户，且 LIMIT 1 避免库中重复数据导致 selectOne 多结果异常）
        if (StringUtils.hasText(phone)) {
            User other = userMapper.selectByPhoneExcludingUserId(phone, userId);
            if (other != null) {
                throw new BusinessException(400, "手机号已被其他用户使用");
            }
        }

        int result = userMapper.updateProfile(userId, realName, studentId, phone, email);
        if (result <= 0) {
            throw new BusinessException(500, "更新个人信息失败，请重试");
        }

        return R.ok().msg("更新成功");
    }

    /**
     * 更新用户头像 URL
     */
    @Override
    public R updateAvatar(Long userId, String avatar) {
        if (userId == null) {
            throw new BusinessException(400, "用户ID不能为空");
        }
        String url = (avatar != null && !avatar.trim().isEmpty()) ? avatar.trim() : null;
        int result = userMapper.updateAvatar(userId, url);
        if (result <= 0) {
            throw new BusinessException(500, "更新头像失败，请重试");
        }
        return R.ok().msg("头像已更新");
    }

    /**
     * 修改密码
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public R updatePassword(Long userId, UpdatePasswordDTO updatePasswordDTO) {
        if (userId == null) {
            throw new BusinessException(400, "用户ID不能为空");
        }
        if (updatePasswordDTO == null) {
            throw new BusinessException(400, "请求数据不能为空");
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }

        // 校验原密码
        if (!passwordUtil.matches(updatePasswordDTO.getOldPassword(), user.getPassword())) {
            throw new BusinessException(400, "原密码不正确");
        }

        // 更新新密码
        String encodedNewPassword = passwordUtil.encode(updatePasswordDTO.getNewPassword());
        int result = userMapper.updatePassword(userId, encodedNewPassword);
        if (result <= 0) {
            throw new BusinessException(500, "修改密码失败，请重试");
        }

        return R.ok().msg("密码修改成功");
    }
}
