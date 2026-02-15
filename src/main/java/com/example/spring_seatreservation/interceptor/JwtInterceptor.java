package com.example.spring_seatreservation.interceptor;

import com.example.spring_seatreservation.Bean.R;
import com.example.spring_seatreservation.util.JwtUtil;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;

/**
 * JWT拦截器
 * 用于验证请求中的Token
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 放行OPTIONS请求
        if ("OPTIONS".equals(request.getMethod())) {
            return true;
        }

        // 获取Token（从请求头中获取）
        String token = request.getHeader("Authorization");
        if (!StringUtils.hasText(token)) {
            // 尝试从参数中获取
            token = request.getParameter("token");
        }

        // 如果Token以Bearer开头，去掉前缀
        if (StringUtils.hasText(token) && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // 验证Token
        if (!StringUtils.hasText(token) || !jwtUtil.validateToken(token)) {
            // Token无效，返回401未授权
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            PrintWriter writer = response.getWriter();
            R r = R.error().code(401).msg("未登录或Token已过期，请重新登录");
            writer.write(JSON.toJSONString(r));
            writer.flush();
            writer.close();
            return false;
        }

        // Token有效，将用户信息存入request，供后续使用
        Long userId = jwtUtil.getUserIdFromToken(token);
        String username = jwtUtil.getUsernameFromToken(token);
        request.setAttribute("userId", userId);
        request.setAttribute("username", username);
        request.setAttribute("token", token);

        return true;
    }
}






































































