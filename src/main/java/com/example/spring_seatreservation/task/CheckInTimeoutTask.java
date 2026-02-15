package com.example.spring_seatreservation.task;

import com.example.spring_seatreservation.Bean.Reservation;
import com.example.spring_seatreservation.Bean.Seat;
import com.example.studyroom.mapper.ReservationMapper;
import com.example.studyroom.mapper.SeatMapper;
import com.example.studyroom.service.MessageService;
import com.example.studyroom.service.ReservationConfigService;
import com.example.studyroom.service.ViolationService;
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
 * 签到超时处理定时任务
 * 定期扫描超时未签到的预约记录并自动取消
 */
@Component
public class CheckInTimeoutTask {

    private static final Logger logger = LoggerFactory.getLogger(CheckInTimeoutTask.class);

    @Autowired
    private ReservationMapper reservationMapper;

    @Autowired
    private SeatMapper seatMapper;

    @Autowired
    private MessageService messageService;

    @Autowired
    private ReservationConfigService configService;

    @Autowired
    private ViolationService violationService;

    /**
     * 定时检查超时未签到的预约
     * 每隔5分钟执行一次
     * cron表达式：秒 分 时 日 月 星期
     */
    @Scheduled(cron = "0 0/5 * * * ?")
    @Transactional(rollbackFor = Exception.class)
    public void checkUncheckedReservations() {
        logger.info("开始执行签到超时检查任务...");
        LocalDateTime currentTime = LocalDateTime.now();

        try {
            // 从配置中获取签到超时时间（默认15分钟）
            Integer checkInTimeoutMinutes = configService.getIntegerValue("check_in_timeout_minutes", 15);
            
            // 查询超时未签到的预约记录
            List<Reservation> uncheckedReservations = reservationMapper.selectUncheckedReservations(
                    currentTime, checkInTimeoutMinutes);

            if (uncheckedReservations != null && !uncheckedReservations.isEmpty()) {
                // 收集所有受影响的座位ID（去重）
                Set<Long> affectedSeatIds = new HashSet<>();
                for (Reservation reservation : uncheckedReservations) {
                    affectedSeatIds.add(reservation.getSeatId());
                }

                // 批量取消超时未签到的预约
                int cancelledCount = reservationMapper.cancelUncheckedReservations(
                        currentTime, checkInTimeoutMinutes);
                logger.info("取消了 {} 条超时未签到的预约记录", cancelledCount);

                // 发送超时未签到取消消息并记录违规
                for (Reservation reservation : uncheckedReservations) {
                    try {
                        Seat seat = seatMapper.selectById(reservation.getSeatId());
                        if (seat != null) {
                            String messageTitle = "预约已自动取消";
                            String messageContent = String.format("您的预约因超时未签到已自动取消：%s-%s，预约时间：%s 至 %s",
                                    seat.getArea(), seat.getSeatNumber(),
                                    reservation.getStartTime().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                                    reservation.getEndTime().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
                            messageService.sendMessage(reservation.getUserId(), messageTitle, messageContent, 3, reservation.getRecordId());
                            
                            // 记录未签到违规
                            violationService.recordViolation(
                                    reservation.getUserId(),
                                    1, // 违规类型：1-未签到
                                    20, // 扣分：20分
                                    String.format("预约超时未签到，座位：%s-%s", seat.getArea(), seat.getSeatNumber()),
                                    reservation.getRecordId()
                            );
                        }
                    } catch (Exception e) {
                        logger.warn("处理超时未签到预约失败，recordId: {}", reservation.getRecordId(), e);
                    }
                }

                // 更新相关座位的状态
                for (Long seatId : affectedSeatIds) {
                    updateSeatStatusIfNeeded(seatId, currentTime);
                }

                logger.info("签到超时检查任务执行完成，共处理 {} 个座位", affectedSeatIds.size());
            } else {
                logger.info("当前没有超时未签到的预约记录需要处理");
            }

        } catch (Exception e) {
            logger.error("执行签到超时检查任务时发生错误", e);
        }
    }

    /**
     * 更新座位状态（如果需要）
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

            // 查询该座位在当前时间之后的有效预约（状态为0）
            List<Reservation> activeReservations = reservationMapper.selectAllReservations(seatId, 0);

            // 检查是否有在当前时间之后的有效预约
            boolean hasActiveReservation = false;
            if (activeReservations != null) {
                for (Reservation reservation : activeReservations) {
                    // 如果预约还未开始，或者正在进行的预约且已签到
                    if (reservation.getEndTime().isAfter(currentTime)) {
                        // 如果是正在进行的预约，需要检查是否已签到
                        if (reservation.getStartTime().isBefore(currentTime) 
                                && reservation.getEndTime().isAfter(currentTime)) {
                            // 正在进行的预约需要已签到才算有效
                            if (reservation.getIsCheckedIn() != null && reservation.getIsCheckedIn() == 1) {
                                hasActiveReservation = true;
                                break;
                            }
                        } else {
                            // 未开始的预约，算作有效预约
                            hasActiveReservation = true;
                            break;
                        }
                    }
                }
            }

            // 如果没有有效预约且座位状态不是空闲，则更新为空闲
            if (!hasActiveReservation && seat.getStatus() != null && seat.getStatus() != 0) {
                // 排除维护中的座位（状态为2）
                if (seat.getStatus() != 2) {
                    seatMapper.updateStatus(seatId, 0);
                    logger.info("座位状态已更新为空闲（超时未签到自动取消），seatId: {}, area: {}", seatId, seat.getArea());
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

