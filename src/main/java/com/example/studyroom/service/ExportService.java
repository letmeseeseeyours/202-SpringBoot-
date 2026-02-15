package com.example.studyroom.service;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 导出服务接口
 */
public interface ExportService {

    /**
     * 导出预约记录
     * @param userId 用户ID（可选）
     * @param seatId 座位ID（可选）
     * @param status 预约状态（可选）
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @param response HTTP响应
     * @throws IOException IO异常
     */
    void exportReservations(Long userId, Long seatId, Integer status, 
                           String startDate, String endDate, 
                           HttpServletResponse response) throws IOException;

    /**
     * 导出用户列表
     * @param keyword 关键字（可选，搜索用户名、姓名、学号）
     * @param status 用户状态（可选）
     * @param response HTTP响应
     * @throws IOException IO异常
     */
    void exportUsers(String keyword, Integer status, HttpServletResponse response) throws IOException;

    /**
     * 导出座位列表
     * @param area 区域名称（可选）
     * @param status 座位状态（可选）
     * @param seatType 座位类型（可选）
     * @param floor 楼层（可选）
     * @param response HTTP响应
     * @throws IOException IO异常
     */
    void exportSeats(String area, Integer status, Integer seatType, Integer floor,
                    HttpServletResponse response) throws IOException;
}





















