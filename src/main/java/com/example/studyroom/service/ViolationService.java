package com.example.studyroom.service;

/**
 * 违规服务接口
 */
public interface ViolationService {

    /**
     * 记录违规
     * @param userId 用户ID
     * @param violationType 违规类型（1-未签到，2-频繁取消，3-恶意占用，4-其他）
     * @param violationScore 扣分
     * @param description 违规描述
     * @param relatedId 关联ID（如预约记录ID）
     */
    void recordViolation(Long userId, Integer violationType, Integer violationScore, String description, Long relatedId);
}
