package com.example.studyroom.service;

import com.example.spring_seatreservation.Bean.dto.SlotRecommendationDTO;

/**
 * 预约时段推荐服务
 */
public interface RecommendationService {

    /**
     * 获取预约时段推荐（个性化优先，无历史则全局空位最多时段）
     * @param userId 用户ID（可为 null，则仅返回全局推荐）
     * @param date 日期 yyyy-MM-dd
     * @return 推荐结果：提示文案、推荐时段、空位数量等
     */
    SlotRecommendationDTO getSlotRecommendation(Long userId, String date);
}
