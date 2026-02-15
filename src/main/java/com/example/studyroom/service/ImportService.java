package com.example.studyroom.service;

import com.example.spring_seatreservation.Bean.R;
import org.springframework.web.multipart.MultipartFile;

/**
 * 导入服务接口
 */
public interface ImportService {

    /**
     * 导入用户列表
     * @param file Excel文件
     * @param defaultPassword 默认密码（如果Excel中密码为空，则使用此默认密码）
     * @return 导入结果（成功数量、失败数量、错误信息）
     */
    R importUsers(MultipartFile file, String defaultPassword);

    /**
     * 导入座位列表
     * @param file Excel文件
     * @return 导入结果（成功数量、失败数量、错误信息）
     */
    R importSeats(MultipartFile file);
}




































































