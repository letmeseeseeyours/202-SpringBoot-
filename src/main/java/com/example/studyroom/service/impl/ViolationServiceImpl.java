package com.example.studyroom.service.impl;

import com.example.spring_seatreservation.Bean.UserViolationSummary;
import com.example.studyroom.mapper.UserViolationSummaryMapper;
import com.example.studyroom.mapper.ViolationMapper;
import com.example.studyroom.service.ViolationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 违规服务实现类
 */
@Service
public class ViolationServiceImpl implements ViolationService {

    @Autowired
    private ViolationMapper violationMapper;

    @Autowired
    private UserViolationSummaryMapper userViolationSummaryMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recordViolation(Long userId, Integer violationType, Integer violationScore, String description, Long relatedId) {
        if (userId == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        if (violationType == null) {
            throw new IllegalArgumentException("违规类型不能为空");
        }
        if (violationScore == null) {
            violationScore = 0;
        }

        // 1）记录单次违规
        violationMapper.insert(userId, violationType, violationScore, description, relatedId);

        // 2）更新用户违规统计（user_violation_summary）
        UserViolationSummary summary = userViolationSummaryMapper.selectByUserId(userId);
        if (summary == null) {
            summary = new UserViolationSummary();
            summary.setUserId(userId);
            summary.setTotalScore(violationScore);
            summary.setViolationCount(1);
            summary.setLastViolationTime(java.time.LocalDateTime.now());
            summary.setIsBlacklisted(0);
            userViolationSummaryMapper.insert(summary);
        } else {
            int currentScore = summary.getTotalScore() != null ? summary.getTotalScore() : 0;
            int currentCount = summary.getViolationCount() != null ? summary.getViolationCount() : 0;
            summary.setTotalScore(currentScore + violationScore);
            summary.setViolationCount(currentCount + 1);
            summary.setLastViolationTime(java.time.LocalDateTime.now());
        }

        // 3）根据违规次数和积分作出自动惩罚（梯度处罚）
        int count = summary.getViolationCount();

        // 示例规则（可根据需要调整）：
        // - 第 1 次：仅记录，不限制
        // - 第 2 次：标记为“轻度黑名单”，后续预约时限制可预约次数
        // - 第 3 次及以上：标记为黑名单，直接禁止预约一段时间
        if (count >= 3) {
            // 标记为黑名单
            summary.setIsBlacklisted(1);
            if (summary.getBlacklistTime() == null) {
                summary.setBlacklistTime(java.time.LocalDateTime.now());
            }
            if (summary.getBlacklistReason() == null || summary.getBlacklistReason().isEmpty()) {
                summary.setBlacklistReason("多次违规，已自动加入黑名单");
            }
        }

        userViolationSummaryMapper.update(summary);
    }
}
