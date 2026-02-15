package com.example.studyroom.service;

import com.example.spring_seatreservation.Bean.R;

import java.time.LocalDateTime;

/**
 * 预约服务接口
 */
public interface ReservationService {

    /**
     * 提交座位预约
     * @param userId 用户ID
     * @param seatId 座位ID
     * @param startTime 预约开始时间
     * @param endTime 预约结束时间
     * @return 预约结果
     */
    R submitReservation(Long userId, Long seatId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 取消座位预约
     * @param recordId 预约记录ID
     * @param userId 用户ID
     * @return 取消结果
     */
    R cancelReservation(Long recordId, Long userId);

    /**
     * 查询用户的预约记录
     * @param userId 用户ID
     * @param status 预约状态（0-正常，1-已取消，2-已过期，null-查询全部）
     * @param pageDTO 分页参数
     * @return 预约记录列表
     */
    R getUserReservations(Long userId, Integer status, com.example.spring_seatreservation.Bean.dto.PageDTO pageDTO);

    /**
     * 签到
     * @param recordId 预约记录ID
     * @param userId 用户ID
     * @return 签到结果
     */
    R checkIn(Long recordId, Long userId);

    /**
     * 生成签到二维码
     * @param recordId 预约记录ID
     * @param userId 用户ID
     * @return 二维码图片（Base64编码）
     */
    R generateCheckInQrCode(Long recordId, Long userId);

    /**
     * 通过二维码签到
     * @param qrCodeContent 二维码内容
     * @param userId 用户ID
     * @return 签到结果
     */
    R checkInByQrCode(String qrCodeContent, Long userId);

    /**
     * 【新增】获取或生成限时单次签到码（仅在预约开始前10分钟至开始后15分钟内有效）
     * 用于预约详情页展示，返回签到码及水印信息（姓名+学号+时间）
     */
    R getOrCreateSignCode(Long recordId, Long userId);

    /**
     * 【新增】带位置验证的签到：先校验签到码，再校验位置（≤50米或手动选择自习室）
     * @param manualRoomId 定位失败时前端传的自习室ID，与预约座位所在区域对应即通过
     */
    R checkInWithLocation(Long recordId, Long userId, String signCode,
                          Double latitude, Double longitude, Long manualRoomId);
}


