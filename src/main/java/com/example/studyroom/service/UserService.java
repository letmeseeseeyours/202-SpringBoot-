package com.example.studyroom.service;

import com.example.spring_seatreservation.Bean.R;
import com.example.spring_seatreservation.Bean.dto.LoginDTO;
import com.example.spring_seatreservation.Bean.dto.RegisterDTO;
import com.example.spring_seatreservation.Bean.dto.UpdateProfileDTO;
import com.example.spring_seatreservation.Bean.dto.UpdatePasswordDTO;

/**
 * 用户服务接口
 */
public interface UserService {

    /**
     * 用户登录
     * @param loginDTO 登录信息
     * @return 登录结果（包含Token）
     */
    R login(LoginDTO loginDTO);

    /**
     * 用户注册
     * @param registerDTO 注册信息
     * @return 注册结果
     */
    R register(RegisterDTO registerDTO);

    /**
     * 根据用户ID获取用户信息
     * @param userId 用户ID
     * @return 用户信息
     */
    R getUserInfo(Long userId);

    /**
     * 修改个人信息
     * @param userId 用户ID
     * @param updateProfileDTO 个人信息更新数据
     * @return 更新结果
     */
    R updateProfile(Long userId, UpdateProfileDTO updateProfileDTO);

    /**
     * 修改密码
     * @param userId 用户ID
     * @param updatePasswordDTO 密码更新数据
     * @return 更新结果
     */
    R updatePassword(Long userId, UpdatePasswordDTO updatePasswordDTO);

    /**
     * 更新用户头像 URL
     * @param userId 用户ID
     * @param avatar 头像访问 URL
     * @return 更新结果
     */
    R updateAvatar(Long userId, String avatar);
}


