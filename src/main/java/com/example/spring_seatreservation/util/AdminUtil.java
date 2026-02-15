package com.example.spring_seatreservation.util;

import com.example.spring_seatreservation.Bean.User;
import com.example.spring_seatreservation.exception.BusinessException;
import com.example.studyroom.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;

/**
 * 管理员权限工具类
 */
@Component
public class AdminUtil {

    @Autowired
    private UserMapper userMapper;

    /**
     * 检查当前用户是否为管理员
     * @param request HTTP请求
     * @return 是否为管理员
     */
    public boolean isAdmin(HttpServletRequest request) {
        Long userId = RequestUtil.getUserId(request);
        if (userId == null) {
            return false;
        }
        User user = userMapper.selectById(userId);
        return user != null && user.getRole() != null && user.getRole() == 1;
    }

    /**
     * 验证管理员权限，如果不是管理员则抛出异常
     * @param request HTTP请求
     */
    public void checkAdmin(HttpServletRequest request) {
        if (!isAdmin(request)) {
            throw new BusinessException(403, "无权限访问，需要管理员权限");
        }
    }
}






































































