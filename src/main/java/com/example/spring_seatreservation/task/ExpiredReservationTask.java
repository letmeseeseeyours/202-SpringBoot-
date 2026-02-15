package com.example.spring_seatreservation.task;

import com.example.spring_seatreservation.Bean.Reservation;
import com.example.spring_seatreservation.Bean.Seat;
import com.example.studyroom.mapper.ReservationMapper;
import com.example.studyroom.mapper.SeatMapper;
import com.example.studyroom.service.MessageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.scheduling.annotation.Scheduled;  // 已禁用
// import org.springframework.stereotype.Component;  // 已禁用
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 过期预约处理定时任务
 * 定期扫描并更新已过期的预约记录状态
 * 
 * @deprecated 已废弃，请使用 ReservationExpireTask 类（每小时执行一次）
 */
// @Component  // 已禁用，改用 ReservationExpireTask
public class ExpiredReservationTask {

    private static final Logger logger = LoggerFactory.getLogger(ExpiredReservationTask.class);

    @Autowired
    private ReservationMapper reservationMapper;

    @Autowired
    private SeatMapper seatMapper;

    @Autowired
    private MessageService messageService;

    /**
     * 定时更新过期预约状态
     * 每隔5分钟执行一次（可以根据实际需求调整）
     * cron表达式：秒 分 时 日 月 星期
     * 例如：0 0/5 * * * ? 表示每5分钟执行一次
     * 
     * @deprecated 已废弃，请使用 ReservationExpireTask 类（每小时执行一次）
     */
    // @Scheduled(cron = "0 0/5 * * * ?")  // 已禁用，改用 ReservationExpireTask
    @Transactional(rollbackFor = Exception.class)
    public void updateExpiredReservations() {
        logger.info("开始执行过期预约更新任务...");
        LocalDateTime currentTime = LocalDateTime.now();

        try {
            // 先查询将要过期的预约记录（状态为0但结束时间已过期）
            List<Reservation> expiredReservations = reservationMapper.selectExpiredReservations(currentTime);
            
            if (expiredReservations != null && !expiredReservations.isEmpty()) {
                // 收集所有受影响的座位ID（去重）
                Set<Long> affectedSeatIds = new HashSet<>();
                for (Reservation reservation : expiredReservations) {
                    affectedSeatIds.add(reservation.getSeatId());
                }
                
                // 批量更新过期预约状态为已过期（2）
                int updatedCount = reservationMapper.updateExpiredReservations(currentTime);
                logger.info("更新了 {} 条过期预约记录", updatedCount);

                // 发送预约过期消息
                for (Reservation reservation : expiredReservations) {
                    try {
                        Seat seat = seatMapper.selectById(reservation.getSeatId());
                        if (seat != null) {
                            String messageTitle = "预约已过期";
                            String messageContent = String.format("您的预约已过期：%s-%s，预约时间：%s 至 %s",
                                    seat.getArea(), seat.getSeatNumber(),
                                    reservation.getStartTime().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                                    reservation.getEndTime().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
                            messageService.sendMessage(reservation.getUserId(), messageTitle, messageContent, 4, reservation.getRecordId());
                        }
                    } catch (Exception e) {
                        logger.warn("发送预约过期消息失败，recordId: {}", reservation.getRecordId(), e);
                    }
                }

                // 更新相关座位的状态
                for (Long seatId : affectedSeatIds) {
                    updateSeatStatusIfNeeded(seatId, currentTime);
                }

                logger.info("过期预约更新任务执行完成，共处理 {} 个座位", affectedSeatIds.size());
            } else {
                logger.info("当前没有过期的预约记录需要更新");
            }

        } catch (Exception e) {
            logger.error("更新过期预约状态时发生错误", e);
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
                    logger.info("座位状态已更新为空闲，seatId: {}, area: {}", seatId, seat.getArea());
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

