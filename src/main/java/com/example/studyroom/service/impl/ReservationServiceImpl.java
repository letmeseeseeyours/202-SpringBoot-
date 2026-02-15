package com.example.studyroom.service.impl;

import com.example.spring_seatreservation.Bean.R;
import com.example.spring_seatreservation.Bean.Reservation;
import com.example.spring_seatreservation.Bean.Seat;
import com.example.spring_seatreservation.Bean.StudyRoom;
import com.example.spring_seatreservation.Bean.User;
import com.example.spring_seatreservation.Bean.dto.PageDTO;
import com.example.spring_seatreservation.exception.BusinessException;
import com.example.spring_seatreservation.util.GeoUtil;
import com.example.spring_seatreservation.util.QrCodeUtil;
import com.example.spring_seatreservation.Bean.UserViolationSummary;
import com.example.studyroom.mapper.ReservationMapper;
import com.example.studyroom.mapper.SeatMapper;
import com.example.studyroom.mapper.StudyRoomMapper;
import com.example.studyroom.mapper.UserMapper;
import com.example.studyroom.mapper.UserViolationSummaryMapper;
import com.example.studyroom.mapper.ViolationMapper;
import com.example.studyroom.service.ReservationConfigService;
import com.example.studyroom.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 预约服务实现类
 */
@Service
public class ReservationServiceImpl implements ReservationService {

    @Autowired
    private ReservationMapper reservationMapper;

    @Autowired
    private SeatMapper seatMapper;

    @Autowired
    private UserViolationSummaryMapper userViolationSummaryMapper;

    @Autowired
    private ViolationMapper violationMapper;
    @Autowired
    private ReservationConfigService configService;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private StudyRoomMapper studyRoomMapper;

    @Value("${frontend.base-url:http://localhost:8080}")
    private String frontendBaseUrl;

    @Value("${jwt.secret:seatreservation_secret_key_2024_change_in_production}")
    private String qrCodeSecret;

    @Override
    @Transactional
    public R submitReservation(Long userId, Long seatId, LocalDateTime startTime, LocalDateTime endTime) {
        // 参数校验
        if (userId == null) {
            throw new BusinessException(400, "用户ID不能为空");
        }
        if (seatId == null) {
            throw new BusinessException(400, "座位ID不能为空");
        }
        if (startTime == null || endTime == null) {
            throw new BusinessException(400, "预约时间不能为空");
        }
        if (startTime.isAfter(endTime) || startTime.isEqual(endTime)) {
            throw new BusinessException(400, "开始时间必须早于结束时间");
        }

        // ===== 0. 基于违规记录的自动惩罚校验 =====
        // 规则设计（更精细、人性化）：
        // - 最近 7 天内违规次数 >= 3：自动进入黑名单，3 天内禁止任何预约；
        // - 最近 7 天内违规次数 = 2：当天最多只能预约 1 次（已经有1条正常预约则拒绝新的预约）。

        LocalDateTime now = LocalDateTime.now();

        // 0.1 黑名单强限制：is_blacklisted=1 且未超过 3 天，直接禁止预约
        UserViolationSummary summary = userViolationSummaryMapper.selectByUserId(userId);
        if (summary != null && summary.getIsBlacklisted() != null && summary.getIsBlacklisted() == 1) {
            // 简单实现：黑名单生效期 3 天
            LocalDateTime blacklistTime = summary.getBlacklistTime();
            if (blacklistTime != null && blacklistTime.plusDays(3).isAfter(now)) {
                throw new BusinessException(403, "由于多次违规，您的账号已被暂时限制预约，请在 3 天后再试。");
            }
        }

        // 0.2 最近7天内的违规次数
        LocalDateTime sevenDaysAgo = now.minusDays(7);
        int recentViolationCount = violationMapper.countRecentViolations(userId, sevenDaysAgo);

        // 0.3 软限制：最近7天有2次违规，当天仅允许1次正常预约
        if (recentViolationCount >= 2) {
            LocalDateTime todayStart = now.toLocalDate().atStartOfDay();
            LocalDateTime todayEnd = todayStart.plusDays(1);
            int todayReservations = reservationMapper.countUserReservationsOnDate(userId, todayStart, todayEnd);
            if (todayReservations >= 1) {
                throw new BusinessException(403, "近期存在多次违规记录，系统已限制您今日仅可预约 1 次，已达到上限。");
            }
        }

        // 同一用户相同时段只能有一条有效预约：检查该用户在该时段是否已有其他预约（任意座位）
        List<Reservation> userOverlap = reservationMapper.selectUserOverlappingReservations(userId, startTime, endTime);
        if (userOverlap != null && !userOverlap.isEmpty()) {
            throw new BusinessException(400, "您在该时段已有预约，无法重复预约同一时段");
        }

        // 查询座位信息
        Seat seat = seatMapper.selectById(seatId);
        if (seat == null) {
            throw new BusinessException(404, "座位不存在");
        }
        if (seat.getStatus() != null && seat.getStatus() != 0) {
            throw new BusinessException(400, "该座位不可预约");
        }

        // 检查该座位在该时段是否已被他人预约
        List<Reservation> conflicts = reservationMapper.selectConflictReservations(seatId, startTime, endTime);
        if (conflicts != null && !conflicts.isEmpty()) {
            throw new BusinessException(400, "该时间段已被预约，请选择其他时间");
        }

        // 获取预约规则配置（可选，如果没有配置则使用默认值）
        Integer maxAdvanceDays = configService.getIntegerValue("MAX_ADVANCE_DAYS", 7);
        Integer minAdvanceHours = configService.getIntegerValue("MIN_ADVANCE_HOURS", 1);
        Integer maxDurationHours = configService.getIntegerValue("MAX_DURATION_HOURS", 8);

        // 检查预约时间是否在允许的范围内
        if (startTime.isBefore(now.plusHours(minAdvanceHours))) {
            throw new BusinessException(400, "预约开始时间至少需要提前" + minAdvanceHours + "小时");
        }
        if (startTime.isAfter(now.plusDays(maxAdvanceDays))) {
            throw new BusinessException(400, "最多只能提前" + maxAdvanceDays + "天预约");
        }

        // 检查预约时长
        long durationHours = java.time.Duration.between(startTime, endTime).toHours();
        if (durationHours > maxDurationHours) {
            throw new BusinessException(400, "单次预约时长不能超过" + maxDurationHours + "小时");
        }

        // 创建预约记录
        Reservation reservation = new Reservation();
        reservation.setUserId(userId);
        reservation.setSeatId(seatId);
        reservation.setStartTime(startTime);
        reservation.setEndTime(endTime);
        reservation.setStatus(0); // 0-正常
        reservation.setIsCheckedIn(0); // 0-未签到
        reservation.setCreateTime(now);
        reservation.setUpdateTime(now);

        int result = reservationMapper.insert(reservation);
        if (result > 0) {
            return R.ok().data("reservation", reservation).msg("预约成功");
        } else {
            throw new BusinessException(500, "预约失败，请重试");
        }
    }

    @Override
    @Transactional
    public R cancelReservation(Long recordId, Long userId) {
        if (recordId == null) {
            throw new BusinessException(400, "预约记录ID不能为空");
        }
        if (userId == null) {
            throw new BusinessException(400, "用户ID不能为空");
        }

        // 查询预约记录
        Reservation reservation = reservationMapper.selectById(recordId);
        if (reservation == null) {
            throw new BusinessException(404, "预约记录不存在");
        }

        // 检查是否是自己的预约
        if (!reservation.getUserId().equals(userId)) {
            throw new BusinessException(403, "只能取消自己的预约");
        }

        // 检查预约状态
        if (reservation.getStatus() != null && reservation.getStatus() != 0) {
            throw new BusinessException(400, "该预约已取消或已过期，无法再次取消");
        }

        // 检查是否可以取消（例如：已经开始且已签到的预约不能取消）
        LocalDateTime now = LocalDateTime.now();
        if (reservation.getStartTime().isBefore(now) && reservation.getIsCheckedIn() != null && reservation.getIsCheckedIn() == 1) {
            throw new BusinessException(400, "已签到的预约不能取消");
        }

        // 取消预约
        LocalDateTime cancelTime = LocalDateTime.now();
        String cancelReason = "用户主动取消";
        int result = reservationMapper.cancelReservation(recordId, userId, cancelTime, cancelReason);
        if (result > 0) {
            return R.ok().msg("取消成功");
        } else {
            throw new BusinessException(500, "取消失败，请重试");
        }
    }

    @Override
    public R getUserReservations(Long userId, Integer status, PageDTO pageDTO) {
        if (userId == null) {
            throw new BusinessException(400, "用户ID不能为空");
        }
        
        // 处理分页参数
        if (pageDTO == null) {
            pageDTO = new PageDTO();
        }
        if (pageDTO.getPageNum() == null || pageDTO.getPageNum() < 1) {
            pageDTO.setPageNum(1);
        }
        if (pageDTO.getPageSize() == null || pageDTO.getPageSize() < 1) {
            pageDTO.setPageSize(10);
        }
        if (pageDTO.getPageSize() > 100) {
            pageDTO.setPageSize(100);
        }

        int offset = pageDTO.getOffset();
        List<Reservation> reservations = reservationMapper.selectByUserIdWithPageJoinSeat(userId, status, offset, pageDTO.getPageSize());
        int total = reservationMapper.countByUserId(userId, status);
        
        return R.ok()
                .data("list", reservations)
                .data("total", total)
                .data("pageNum", pageDTO.getPageNum())
                .data("pageSize", pageDTO.getPageSize())
                .msg("查询成功");
    }

    @Override
    @Transactional
    public R checkIn(Long recordId, Long userId) {
        if (recordId == null) {
            throw new BusinessException(400, "预约记录ID不能为空");
        }
        if (userId == null) {
            throw new BusinessException(400, "用户ID不能为空");
        }

        // 查询预约记录
        Reservation reservation = reservationMapper.selectById(recordId);
        if (reservation == null) {
            throw new BusinessException(404, "预约记录不存在");
        }

        // 检查是否是自己的预约
        if (!reservation.getUserId().equals(userId)) {
            throw new BusinessException(403, "只能对自己的预约进行签到");
        }

        // 检查预约状态
        if (reservation.getStatus() != null && reservation.getStatus() != 0) {
            throw new BusinessException(400, "该预约已取消或已过期，无法签到");
        }

        // 检查是否已签到
        if (reservation.getIsCheckedIn() != null && reservation.getIsCheckedIn() == 1) {
            throw new BusinessException(400, "该预约已完成签到");
        }

        // 检查签到时间（可以在预约开始前30分钟到预约结束前签到）
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime checkInStartTime = reservation.getStartTime().minusMinutes(30);
        if (now.isBefore(checkInStartTime)) {
            throw new BusinessException(400, "签到时间未到，请在预约开始前30分钟内签到");
        }
        if (now.isAfter(reservation.getEndTime())) {
            throw new BusinessException(400, "预约已结束，无法签到");
        }

        // 执行签到
        LocalDateTime checkInTime = LocalDateTime.now();
        int result = reservationMapper.checkIn(recordId, userId, checkInTime);
        if (result > 0) {
            return R.ok().msg("签到成功");
        } else {
            throw new BusinessException(500, "签到失败，请重试");
        }
    }

    @Override
    public R generateCheckInQrCode(Long recordId, Long userId) {
        if (recordId == null) {
            throw new BusinessException(400, "预约记录ID不能为空");
        }
        if (userId == null) {
            throw new BusinessException(400, "用户ID不能为空");
        }

        // 查询预约记录
        Reservation reservation = reservationMapper.selectById(recordId);
        if (reservation == null) {
            throw new BusinessException(404, "预约记录不存在");
        }

        // 检查是否是自己的预约
        if (!reservation.getUserId().equals(userId)) {
            throw new BusinessException(403, "只能生成自己预约的签到二维码");
        }

        // 检查预约状态
        if (reservation.getStatus() != null && reservation.getStatus() != 0) {
            throw new BusinessException(400, "该预约已取消或已过期，无法生成签到二维码");
        }

        // 生成二维码内容
        Long timestamp = System.currentTimeMillis();
        String qrCodeContent = QrCodeUtil.generateCheckInQrCode(recordId, timestamp, qrCodeSecret);
        String qrUrl = QrCodeUtil.generateCheckInQrUrl(recordId, timestamp, qrCodeSecret, frontendBaseUrl);

        // 生成二维码图片（Base64）
        String qrCodeImage = QrCodeUtil.generateQrCodeBase64(qrUrl);

        // 返回结果
        java.util.Map<String, Object> data = new java.util.HashMap<>();
        data.put("qrCodeImage", qrCodeImage);
        data.put("qrUrl", qrUrl);
        data.put("qrCodeContent", qrCodeContent);
        data.put("recordId", recordId);
        data.put("expireTime", timestamp + 30 * 60 * 1000); // 30分钟后过期

        return R.ok().data("qrCode", data).msg("生成成功");
    }

    @Override
    @Transactional
    public R checkInByQrCode(String qrCodeContent, Long userId) {
        if (qrCodeContent == null || qrCodeContent.trim().isEmpty()) {
            throw new BusinessException(400, "二维码内容不能为空");
        }
        if (userId == null) {
            throw new BusinessException(400, "用户ID不能为空");
        }

        // 解析二维码内容
        // 格式：CHECKIN:recordId:timestamp:signature
        String[] parts = qrCodeContent.split(":");
        if (parts.length != 4 || !"CHECKIN".equals(parts[0])) {
            throw new BusinessException(400, "二维码格式错误");
        }

        try {
            Long recordId = Long.parseLong(parts[1]);
            Long timestamp = Long.parseLong(parts[2]);
            String signature = parts[3];

            // 验证签名
            String expectedSignature = QrCodeUtil.generateCheckInQrCode(recordId, timestamp, qrCodeSecret).split(":")[3];
            if (!signature.equals(expectedSignature)) {
                throw new BusinessException(400, "二维码签名验证失败");
            }

            // 检查二维码是否过期（30分钟）
            long currentTime = System.currentTimeMillis();
            if (currentTime - timestamp > 30 * 60 * 1000) {
                throw new BusinessException(400, "二维码已过期，请重新生成");
            }

            // 查询预约记录
            Reservation reservation = reservationMapper.selectById(recordId);
            if (reservation == null) {
                throw new BusinessException(404, "预约记录不存在");
            }

            // 检查是否是自己的预约
            if (!reservation.getUserId().equals(userId)) {
                throw new BusinessException(403, "只能对自己的预约进行签到");
            }

            // 检查预约状态
            if (reservation.getStatus() != null && reservation.getStatus() != 0) {
                throw new BusinessException(400, "该预约已取消或已过期，无法签到");
            }

            // 检查是否已签到
            if (reservation.getIsCheckedIn() != null && reservation.getIsCheckedIn() == 1) {
                throw new BusinessException(400, "该预约已完成签到");
            }

            // 执行签到
            LocalDateTime checkInTime = LocalDateTime.now();
            int result = reservationMapper.checkIn(recordId, userId, checkInTime);
            if (result > 0) {
                return R.ok().msg("签到成功");
            } else {
                throw new BusinessException(500, "签到失败，请重试");
            }
        } catch (NumberFormatException e) {
            throw new BusinessException(400, "二维码内容格式错误");
        }
    }

    // ========== 【新增】限时单次签到码 + 位置验证 双重签到 ==========

    private static final int SIGN_CODE_VALID_MINUTES_BEFORE = 10;  // 开始前10分钟可生成
    private static final int SIGN_CODE_VALID_MINUTES_AFTER = 15;    // 开始后15分钟过期
    private static final double MAX_CHECKIN_DISTANCE_METERS = 50;

    @Override
    public R getOrCreateSignCode(Long recordId, Long userId) {
        if (recordId == null || userId == null) {
            throw new BusinessException(400, "参数不能为空");
        }
        Reservation reservation = reservationMapper.selectById(recordId);
        if (reservation == null) {
            throw new BusinessException(404, "预约记录不存在");
        }
        if (!reservation.getUserId().equals(userId)) {
            throw new BusinessException(403, "只能查看本人预约的签到码");
        }
        if (reservation.getStatus() != null && reservation.getStatus() != 0) {
            throw new BusinessException(400, "该预约已取消或已过期");
        }
        if (reservation.getIsCheckedIn() != null && reservation.getIsCheckedIn() == 1) {
            throw new BusinessException(400, "已完成签到，无需签到码");
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime windowStart = reservation.getStartTime().minusMinutes(SIGN_CODE_VALID_MINUTES_BEFORE);
        LocalDateTime windowEnd = reservation.getStartTime().plusMinutes(SIGN_CODE_VALID_MINUTES_AFTER);
        if (now.isBefore(windowStart)) {
            throw new BusinessException(400, "签到码仅在预约开始前10分钟至开始后15分钟内可用，请稍后再试");
        }
        if (now.isAfter(windowEnd)) {
            throw new BusinessException(400, "签到码已过期（超过预约开始后15分钟）");
        }
        // 若已有未使用且未过期的签到码，直接返回
        if (reservation.getSignCode() != null && !reservation.getSignCode().isEmpty()
                && (reservation.getSignCodeUsed() == null || reservation.getSignCodeUsed() == 0)
                && reservation.getSignCodeExpireAt() != null && now.isBefore(reservation.getSignCodeExpireAt())) {
            return buildSignCodeResponse(recordId, reservation.getSignCode(), reservation.getSignCodeExpireAt(), userId);
        }
        String signCode = String.format("%06d", ThreadLocalRandom.current().nextInt(100000, 1000000));
        LocalDateTime expireAt = reservation.getStartTime().plusMinutes(SIGN_CODE_VALID_MINUTES_AFTER);
        reservationMapper.updateSignCode(recordId, signCode, expireAt);
        return buildSignCodeResponse(recordId, signCode, expireAt, userId);
    }

    private R buildSignCodeResponse(Long recordId, String signCode, LocalDateTime expireAt, Long userId) {
        User user = userMapper.selectById(userId);
        String realName = user != null ? (user.getRealName() != null ? user.getRealName() : user.getUsername()) : "";
        String studentId = user != null ? user.getStudentId() : "";
        String displayTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        java.util.Map<String, Object> data = new java.util.HashMap<>();
        data.put("recordId", recordId);
        data.put("signCode", signCode);
        data.put("expireAt", expireAt);
        data.put("realName", realName);
        data.put("studentId", studentId);
        data.put("displayTime", displayTime);
        return R.ok().data("data", data).msg("获取成功");
    }

    @Override
    @Transactional
    public R checkInWithLocation(Long recordId, Long userId, String signCode,
                                  Double latitude, Double longitude, Long manualRoomId) {
        if (recordId == null || userId == null) {
            throw new BusinessException(400, "预约记录与用户不能为空");
        }
        if (signCode == null || signCode.trim().isEmpty()) {
            throw new BusinessException(400, "请输入签到码");
        }
        Reservation reservation = reservationMapper.selectById(recordId);
        if (reservation == null) {
            throw new BusinessException(404, "预约记录不存在");
        }
        if (!reservation.getUserId().equals(userId)) {
            throw new BusinessException(403, "只能对自己的预约进行签到");
        }
        if (reservation.getStatus() != null && reservation.getStatus() != 0) {
            throw new BusinessException(400, "该预约已取消或已过期，无法签到");
        }
        if (reservation.getIsCheckedIn() != null && reservation.getIsCheckedIn() == 1) {
            throw new BusinessException(400, "该预约已完成签到");
        }
        // 1. 校验签到码
        if (!signCode.trim().equals(reservation.getSignCode())) {
            throw new BusinessException(400, "签到码错误，请核对后重试");
        }
        if (reservation.getSignCodeUsed() != null && reservation.getSignCodeUsed() == 1) {
            throw new BusinessException(400, "该签到码已使用，无法重复签到");
        }
        LocalDateTime now = LocalDateTime.now();
        if (reservation.getSignCodeExpireAt() == null || now.isAfter(reservation.getSignCodeExpireAt())) {
            throw new BusinessException(400, "签到码已过期，请刷新预约详情页重新获取");
        }
        // 2. 校验位置：预约座位所在区域对应的自习室
        Seat seat = seatMapper.selectById(reservation.getSeatId());
        if (seat == null) {
            throw new BusinessException(500, "座位信息异常");
        }
        StudyRoom room = studyRoomMapper.selectByName(seat.getArea());
        if (room == null) {
            throw new BusinessException(500, "未配置该自习室位置，暂无法进行位置校验，请联系管理员");
        }
        boolean locationOk = false;
        if (latitude != null && longitude != null && room.getLatitude() != null && room.getLongitude() != null) {
            double dist = GeoUtil.distanceMeters(room.getLatitude(), room.getLongitude(),
                    java.math.BigDecimal.valueOf(latitude), java.math.BigDecimal.valueOf(longitude));
            if (dist <= MAX_CHECKIN_DISTANCE_METERS) {
                locationOk = true;
            } else {
                throw new BusinessException(400, String.format("您当前距离自习室约 %.0f 米，需在 50 米内才能签到", dist));
            }
        } else if (manualRoomId != null && room.getId().equals(manualRoomId)) {
            locationOk = true;
        }
        if (!locationOk) {
            throw new BusinessException(400, "请开启定位并在自习室 50 米内签到，或手动选择对应自习室");
        }
        // 3. 执行签到
        LocalDateTime checkInTime = LocalDateTime.now();
        int result = reservationMapper.checkIn(recordId, userId, checkInTime);
        if (result > 0) {
            return R.ok().msg("签到成功");
        }
        throw new BusinessException(500, "签到失败，请重试");
    }
}
