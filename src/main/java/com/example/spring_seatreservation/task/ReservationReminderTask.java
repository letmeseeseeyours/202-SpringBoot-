package com.example.spring_seatreservation.task;

import com.example.spring_seatreservation.Bean.Reservation;
import com.example.spring_seatreservation.Bean.Seat;
import com.example.studyroom.mapper.MessageMapper;
import com.example.studyroom.mapper.ReservationMapper;
import com.example.studyroom.mapper.SeatMapper;
import com.example.studyroom.service.MessageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * 预约提醒定时任务
 * 在预约开始前发送提醒消息给用户
 */
@Component
public class ReservationReminderTask {

    private static final Logger logger = LoggerFactory.getLogger(ReservationReminderTask.class);

    /**
     * 消息类型：预约提醒
     */
    private static final Integer MESSAGE_TYPE_REMINDER = 1;

    @Autowired
    private ReservationMapper reservationMapper;

    @Autowired
    private SeatMapper seatMapper;

    @Autowired
    private MessageService messageService;

    @Autowired
    private MessageMapper messageMapper;

    @Autowired
    private com.example.studyroom.service.ReservationConfigService configService;

    /**
     * 定时发送预约提醒
     * 每隔5分钟执行一次
     * cron表达式：秒 分 时 日 月 星期
     */
    @Scheduled(cron = "0 0/5 * * * ?")
    @Transactional(rollbackFor = Exception.class)
    public void sendReservationReminders() {
        logger.info("开始执行预约提醒任务...");
        LocalDateTime currentTime = LocalDateTime.now();

        try {
            // 从配置中获取提醒时间（默认30分钟）
            Integer reminderMinutes = configService.getIntegerValue("reminder_minutes", 30);
            
            // 查询即将开始的预约记录
            List<Reservation> upcomingReservations = reservationMapper.selectUpcomingReservations(
                    currentTime, reminderMinutes);

            if (upcomingReservations != null && !upcomingReservations.isEmpty()) {
                int sentCount = 0;
                int skippedCount = 0;

                for (Reservation reservation : upcomingReservations) {
                    try {
                        // 检查是否已经发送过提醒消息（避免重复发送）
                        int existingCount = messageMapper.countReminderMessage(
                                reservation.getUserId(), MESSAGE_TYPE_REMINDER, reservation.getRecordId());
                        
                        if (existingCount > 0) {
                            skippedCount++;
                            logger.debug("预约提醒已发送过，跳过。recordId: {}", reservation.getRecordId());
                            continue;
                        }

                        // 查询座位信息
                        Seat seat = seatMapper.selectById(reservation.getSeatId());
                        if (seat == null) {
                            logger.warn("座位不存在，跳过提醒。seatId: {}, recordId: {}", 
                                    reservation.getSeatId(), reservation.getRecordId());
                            continue;
                        }

                        // 计算距离开始时间还有多少分钟
                        long minutesUntilStart = ChronoUnit.MINUTES.between(currentTime, reservation.getStartTime());

                        // 构建提醒消息
                        String messageTitle = "预约即将开始";
                        String messageContent = String.format(
                                "您的预约即将开始：%s-%s，预约时间：%s 至 %s，距离开始还有 %d 分钟，请记得及时签到！",
                                seat.getArea(), seat.getSeatNumber(),
                                reservation.getStartTime().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                                reservation.getEndTime().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                                minutesUntilStart);

                        // 发送提醒消息
                        messageService.sendMessage(
                                reservation.getUserId(),
                                messageTitle,
                                messageContent,
                                MESSAGE_TYPE_REMINDER,
                                reservation.getRecordId());

                        sentCount++;
                        logger.info("已发送预约提醒，recordId: {}, userId: {}, minutesUntilStart: {}", 
                                reservation.getRecordId(), reservation.getUserId(), minutesUntilStart);

                    } catch (Exception e) {
                        logger.warn("发送预约提醒失败，recordId: {}", reservation.getRecordId(), e);
                    }
                }

                logger.info("预约提醒任务执行完成，共处理 {} 条预约，成功发送 {} 条，跳过 {} 条（已发送过）", 
                        upcomingReservations.size(), sentCount, skippedCount);
            } else {
                logger.info("当前没有需要发送提醒的预约记录");
            }

        } catch (Exception e) {
            logger.error("执行预约提醒任务时发生错误", e);
        }
    }
}

