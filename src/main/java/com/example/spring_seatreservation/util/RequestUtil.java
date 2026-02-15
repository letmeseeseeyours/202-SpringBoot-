package com.example.spring_seatreservation.util;

import javax.servlet.http.HttpServletRequest;

/**
 * 请求工具类
 * 用于从请求中获取用户信息
 */
public class RequestUtil {

    /**
     * 从请求中获取用户ID
     * @param request HTTP请求
     * @return 用户ID
     */
    public static Long getUserId(HttpServletRequest request) {
        Object userId = request.getAttribute("userId");
        if (userId != null) {
            if (userId instanceof Long) {
                return (Long) userId;
            } else if (userId instanceof String) {
                return Long.valueOf((String) userId);
            } else if (userId instanceof Number) {
                return ((Number) userId).longValue();
            }
        }
        return null;
    }

    /**
     * 从请求中获取用户名
     * @param request HTTP请求
     * @return 用户名
     */
    public static String getUsername(HttpServletRequest request) {
        Object username = request.getAttribute("username");
        return username != null ? username.toString() : null;
    }

    /**
     * 从请求中获取Token
     * @param request HTTP请求
     * @return Token
     */
    public static String getToken(HttpServletRequest request) {
        Object token = request.getAttribute("token");
        return token != null ? token.toString() : null;
    }
}






































































