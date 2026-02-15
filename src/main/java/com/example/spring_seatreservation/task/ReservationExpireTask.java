package com.example.spring_seatreservation.task;

import com.example.spring_seatreservation.Bean.Reservation;
import com.example.spring_seatreservation.Bean.Seat;
import com.example.studyroom.mapper.ReservationMapper;
import com.example.studyroom.mapper.SeatMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 预约过期自动处理定时任务
 * 每小时执行一次，自动处理过期的预约记录
 */
@Component
public class ReservationExpireTask {

    private static final Logger logger = LoggerFactory.getLogger(ReservationExpireTask.class);

    @Autowired
    private ReservationMapper reservationMapper;

    @Autowired
    private SeatMapper seatMapper;

    /**
     * 定时处理过期预约
     * 每小时执行一次
     * cron表达式：秒 分 时 日 月 星期
     * 0 0 * * * ? 表示每小时的第0分0秒执行
     */
    @Scheduled(cron = "0 0 * * * ?")
    @Transactional(rollbackFor = Exception.class)
    public void processExpiredReservations() {
        logger.info("开始执行预约过期自动处理任务...");
        LocalDateTime now = LocalDateTime.now();

        try {
            // 查询status=0且endTime < 当前时间的过期记录
            List<Reservation> expiredReservations = reservationMapper.selectExpired(now);

            if (expiredReservations != null && !expiredReservations.isEmpty()) {
                logger.info("发现 {} 条过期预约记录，开始处理...", expiredReservations.size());

                // 先收集所有需要处理的座位ID（去重）
                Set<Long> affectedSeatIds = new HashSet<>();
                for (Reservation reservation : expiredReservations) {
                    affectedSeatIds.add(reservation.getSeatId());
                }

                // 处理每条过期预约
                for (Reservation reservation : expiredReservations) {
                    try {
                        // 更新预约状态为2（已过期）
                        reservation.setStatus(2);
                        reservation.setUpdateTime(now);
                        reservationMapper.update(reservation);
                        logger.info("预约记录已标记为过期，recordId: {}", reservation.getRecordId());
                    } catch (Exception e) {
                        logger.error("更新过期预约记录失败，recordId: {}", reservation.getRecordId(), e);
                    }
                }

                // 处理每个受影响的座位（检查是否需要更新座位状态）
                for (Long seatId : affectedSeatIds) {
                    updateSeatStatusIfNeeded(seatId, now);
                }

                logger.info("预约过期自动处理任务执行完成，共处理 {} 条过期记录", expiredReservations.size());
            } else {
                logger.info("当前没有过期的预约记录需要处理");
            }

        } catch (Exception e) {
            logger.error("执行预约过期自动处理任务时发生错误", e);
            throw e; // 重新抛出异常以触发事务回滚
        }
    }

    /**
     * 更新座位状态（如果该座位没有其他有效预约，则更新为空闲）
     * @param seatId 座位ID
     * @param currentTime 当前时间
     */
    private void updateSeatStatusIfNeeded(Long seatId, LocalDateTime currentTime) {
        try {
            Seat seat = seatMapper.selectById(seatId);
            if (seat == null) {
                logger.warn("座位不存在，seatId: {}", seatId);
                return;
            }

            // 查询该座位的所有正常状态的预约记录
            List<Reservation> activeReservations = reservationMapper.selectBySeatId(seatId, 0);

            // 检查是否还有有效的预约（结束时间在当前时间之后）
            boolean hasActiveReservation = false;
            for (Reservation reservation : activeReservations) {
                if (reservation.getEndTime().isAfter(currentTime)) {
                    hasActiveReservation = true;
                    break;
                }
            }

            // 如果没有有效预约且座位状态不是空闲，则更新为空闲
            if (!hasActiveReservation && seat.getStatus() != null && seat.getStatus() != 0) {
                // 排除维护中的座位（状态为2）
                if (seat.getStatus() != 2) {
                    seatMapper.updateStatus(seatId, 0);
                    logger.info("座位状态已更新为空闲，seatId: {}, 座位编号: {}, 区域: {}", 
                            seatId, seat.getSeatNumber(), seat.getArea());
                }
            }
        } catch (Exception e) {
            logger.error("更新座位状态时发生错误，seatId: {}", seatId, e);
        }
    }

    /**
     * 座位状态更新消息（用于WebSocket推送）
     */
    private static class SeatStatusUpdate {
        private Long seatId;
        private Integer status;
        private String message;

        public SeatStatusUpdate(Long seatId, Integer status, String message) {
            this.seatId = seatId;
            this.status = status;
            this.message = message;
        }

        public Long getSeatId() {
            return seatId;
        }

        public Integer getStatus() {
            return status;
        }

        public String getMessage() {
            return message;
        }
    }
}


