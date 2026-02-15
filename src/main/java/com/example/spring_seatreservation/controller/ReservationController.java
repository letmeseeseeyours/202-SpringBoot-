package com.example.spring_seatreservation.controller;

import com.example.spring_seatreservation.Bean.R;
import com.example.spring_seatreservation.Bean.dto.CheckInWithLocationDTO;
import com.example.spring_seatreservation.Bean.dto.PageDTO;
import com.example.spring_seatreservation.Bean.dto.SeatFilterDTO;
import com.example.spring_seatreservation.util.RequestUtil;
import com.example.studyroom.service.RecommendationService;
import com.example.studyroom.service.ReservationService;
import com.example.studyroom.service.SeatService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 座位预约控制器
 * 处理预约相关的HTTP请求
 */
@Api(tags = "预约管理")
@RestController
@RequestMapping("/reservation")
public class ReservationController {

    private static final Logger logger = LoggerFactory.getLogger(ReservationController.class);

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private SeatService seatService;

    @Autowired
    private com.example.studyroom.mapper.ReservationMapper reservationMapper;
    @Autowired
    private com.example.studyroom.mapper.StudyRoomMapper studyRoomMapper;
    @Autowired
    private RecommendationService recommendationService;

    /**
     * 提交座位预约
     */
    @ApiOperation(value = "提交座位预约", notes = "提交座位预约，需要Token，自动从Token获取用户ID")
    @PostMapping("/submit")
    public R submitReservation(
            HttpServletRequest request,
            @ApiParam(value = "座位ID", required = true) @RequestParam Long seatId,
            @ApiParam(value = "预约开始时间", required = true, example = "2024-01-01 08:00:00") 
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @ApiParam(value = "预约结束时间", required = true, example = "2024-01-01 12:00:00") 
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        Long userId = RequestUtil.getUserId(request);
        if (userId == null) {
            return R.error().code(401).msg("未登录或Token无效");
        }
        return reservationService.submitReservation(userId, seatId, startTime, endTime);
    }

    /**
     * 取消座位预约
     */
    @ApiOperation(value = "取消座位预约", notes = "取消自己的预约，需要Token")
    @PostMapping("/cancel")
    public R cancelReservation(
            HttpServletRequest request,
            @ApiParam(value = "预约记录ID", required = true) @RequestParam Long recordId) {
        Long userId = RequestUtil.getUserId(request);
        if (userId == null) {
            return R.error().code(401).msg("未登录或Token无效");
        }
        return reservationService.cancelReservation(recordId, userId);
    }

    /**
     * 查询用户的预约记录
     */
    @ApiOperation(value = "查询用户预约记录", notes = "查询当前用户的预约记录，需要Token，支持分页")
    @GetMapping("/user")
    public R getUserReservations(
            HttpServletRequest request,
            @ApiParam("分页参数") PageDTO pageDTO,
            @ApiParam(value = "预约状态：0-正常，1-已取消，2-已过期，不传则查询全部") 
            @RequestParam(required = false) Integer status) {
        Long userId = RequestUtil.getUserId(request);
        if (userId == null) {
            return R.error().code(401).msg("未登录或Token无效");
        }
        return reservationService.getUserReservations(userId, status, pageDTO);
    }

    /**
     * 签到（按钮签到）
     */
    @ApiOperation(value = "签到（按钮签到）", notes = "对预约进行签到，需要在预约开始前30分钟到预约结束前的时间内签到，需要Token")
    @PostMapping("/checkin")
    public R checkIn(
            HttpServletRequest request,
            @ApiParam(value = "预约记录ID", required = true) @RequestParam Long recordId) {
        Long userId = RequestUtil.getUserId(request);
        if (userId == null) {
            return R.error().code(401).msg("未登录或Token无效");
        }
        return reservationService.checkIn(recordId, userId);
    }

    /**
     * 生成签到二维码
     */
    @ApiOperation(value = "生成签到二维码", notes = "为预约生成签到二维码，二维码有效期为30分钟，需要Token")
    @GetMapping("/checkin/qrcode")
    public R generateCheckInQrCode(
            HttpServletRequest request,
            @ApiParam(value = "预约记录ID", required = true) @RequestParam Long recordId) {
        Long userId = RequestUtil.getUserId(request);
        if (userId == null) {
            return R.error().code(401).msg("未登录或Token无效");
        }
        return reservationService.generateCheckInQrCode(recordId, userId);
    }

    /**
     * 通过二维码签到
     */
    @ApiOperation(value = "二维码签到", notes = "扫描二维码完成签到，二维码内容格式：CHECKIN:recordId:timestamp:signature，需要Token")
    @PostMapping("/checkin/qrcode")
    public R checkInByQrCode(
            HttpServletRequest request,
            @ApiParam(value = "二维码内容", required = true) @RequestParam String qrCodeContent) {
        Long userId = RequestUtil.getUserId(request);
        if (userId == null) {
            return R.error().code(401).msg("未登录或Token无效");
        }
        return reservationService.checkInByQrCode(qrCodeContent, userId);
    }

    /**
     * 【新增】获取或生成限时单次签到码（仅在开始前10分钟至开始后15分钟内有效，用于预约详情页展示+水印）
     */
    @ApiOperation(value = "获取签到码", notes = "限时单次签到码：仅在预约开始前10分钟至开始后15分钟内可用，返回签到码及水印信息（姓名+学号+时间）")
    @GetMapping("/checkin/sign-code")
    public R getOrCreateSignCode(
            HttpServletRequest request,
            @ApiParam(value = "预约记录ID", required = true) @RequestParam Long recordId) {
        Long userId = RequestUtil.getUserId(request);
        if (userId == null) {
            return R.error().code(401).msg("未登录或Token无效");
        }
        return reservationService.getOrCreateSignCode(recordId, userId);
    }

    /**
     * 【新增】带位置验证的签到：先校验签到码，再校验位置（≤50米或手动选择自习室）
     */
    @ApiOperation(value = "签到（签到码+位置验证）", notes = "先校验签到码，再校验位置；定位失败时可传 manualRoomId 手动选择自习室")
    @PostMapping("/checkin/verify")
    public R checkInWithLocation(HttpServletRequest request, @RequestBody CheckInWithLocationDTO dto) {
        Long userId = RequestUtil.getUserId(request);
        if (userId == null) {
            return R.error().code(401).msg("未登录或Token无效");
        }
        if (dto == null || dto.getRecordId() == null) {
            return R.error().code(400).msg("预约记录ID不能为空");
        }
        return reservationService.checkInWithLocation(
                dto.getRecordId(), userId, dto.getSignCode(),
                dto.getLatitude(), dto.getLongitude(), dto.getManualRoomId());
    }

    /**
     * 【新增】获取自习室列表（用于签到页手动选择自习室、管理员配置）
     */
    @ApiOperation(value = "自习室列表", notes = "返回所有自习室（含经纬度），用于签到位置校验与手动选择")
    @GetMapping("/study-rooms")
    public R getStudyRooms() {
        List<com.example.spring_seatreservation.Bean.StudyRoom> list = studyRoomMapper.selectAll();
        return R.ok().data("list", list).msg("查询成功");
    }

    /**
     * 查询座位列表（支持多条件筛选）
     */
    @ApiOperation(value = "查询座位列表", notes = "支持多条件筛选和时间段筛选可用座位，不需要Token")
    @GetMapping("/seats")
    public R getSeats(
            @ApiParam(value = "区域名称") @RequestParam(required = false) String area,
            @ApiParam(value = "座位状态：0-空闲，1-已预约，2-维护中") @RequestParam(required = false) Integer status,
            @ApiParam(value = "座位类型：0-普通，1-带电源，2-静音区") @RequestParam(required = false) Integer seatType,
            @ApiParam(value = "楼层") @RequestParam(required = false) Integer floor,
            @ApiParam(value = "关键字（座位编号或描述）") @RequestParam(required = false) String keyword,
            @ApiParam(value = "预约日期（格式：yyyy-MM-dd）") @RequestParam(required = false) String date,
            @ApiParam(value = "预约开始时间", example = "2024-01-01 08:00:00") 
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @ApiParam(value = "预约结束时间", example = "2024-01-01 12:00:00") 
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            @ApiParam(value = "当前页码", example = "1") @RequestParam(required = false) Integer page,
            @ApiParam(value = "当前页码（pageNum，优先使用）", example = "1") @RequestParam(required = false) Integer pageNum,
            @ApiParam(value = "每页数量", example = "20") @RequestParam(required = false) Integer pageSize) {
        
        // ✅ 修复：添加调试日志，确认接收到的参数
        logger.info("=== 座位查询接口接收参数 ===");
        logger.info("area: {}, status: {}, seatType: {}, floor: {}", area, status, seatType, floor);
        logger.info("keyword: {}, date: {}, startTime: {}, endTime: {}", keyword, date, startTime, endTime);
        logger.info("page: {}, pageNum: {}, pageSize: {}", page, pageNum, pageSize);
        
        // 构建筛选DTO
        SeatFilterDTO filterDTO = new SeatFilterDTO();
        filterDTO.setArea(area);
        filterDTO.setStatus(status);
        filterDTO.setSeatType(seatType);
        filterDTO.setFloor(floor);
        filterDTO.setKeyword(keyword);
        
        // 如果传了date但没有传startTime和endTime，可以根据date构建时间段
        if (date != null && !date.isEmpty() && startTime == null && endTime == null) {
            // 如果只传了日期，可以设置默认时间段（可选，这里先不处理）
            // 前端应该会传startTime和endTime
        }
        
        filterDTO.setStartTime(startTime);
        filterDTO.setEndTime(endTime);
        
        // ✅ 修复：处理分页参数（前端可能传page，也可能传pageNum，优先使用pageNum）
        if (pageNum != null && pageNum > 0) {
            filterDTO.setPageNum(pageNum);
        } else if (page != null && page > 0) {
            filterDTO.setPageNum(page);
        }
        if (pageSize != null && pageSize > 0) {
            filterDTO.setPageSize(pageSize);
        }
        
        logger.info("构建的 filterDTO: area={}, status={}, seatType={}, floor={}, pageNum={}, pageSize={}", 
                filterDTO.getArea(), filterDTO.getStatus(), filterDTO.getSeatType(), 
                filterDTO.getFloor(), filterDTO.getPageNum(), filterDTO.getPageSize());
        
        R result = seatService.filterSeats(filterDTO);
        
        logger.info("查询结果: 返回 {} 条数据", result.getData() != null ? 
                (result.getData() instanceof java.util.Map ? 
                        ((java.util.Map<?, ?>) result.getData()).get("total") : "未知") : "null");
        
        return result;
    }

    /**
     * 高级筛选查询座位列表（POST方式）
     */
    @ApiOperation(value = "高级筛选查询座位（POST方式）", notes = "支持多条件筛选和时间段筛选可用座位，不需要Token。通过POST请求体传递筛选参数，适合复杂查询场景")
    @PostMapping("/seats/filter")
    public R filterSeats(
            @ApiParam(value = "筛选条件", required = true) 
            @RequestBody SeatFilterDTO filterDTO) {
        return seatService.filterSeats(filterDTO);
    }

    /**
     * 高级筛选查询座位列表（GET方式）
     */
    @ApiOperation(value = "高级筛选查询座位（GET方式）", notes = "支持多条件筛选和时间段筛选可用座位，不需要Token。适合简单查询场景。时间参数格式：yyyy-MM-dd HH:mm:ss")
    @GetMapping("/seats/filter")
    public R filterSeatsGet(
            @ApiParam(value = "区域名称") @RequestParam(required = false) String area,
            @ApiParam(value = "座位状态：0-空闲，1-已预约，2-维护中") @RequestParam(required = false) Integer status,
            @ApiParam(value = "座位类型：0-普通，1-带电源，2-静音区") @RequestParam(required = false) Integer seatType,
            @ApiParam(value = "楼层") @RequestParam(required = false) Integer floor,
            @ApiParam(value = "关键字（座位编号或描述）") @RequestParam(required = false) String keyword,
            @ApiParam(value = "预约开始时间", example = "2024-01-01 08:00:00") 
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @ApiParam(value = "预约结束时间", example = "2024-01-01 12:00:00") 
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            @ApiParam(value = "当前页码", example = "1") @RequestParam(required = false) Integer pageNum,
            @ApiParam(value = "每页数量", example = "10") @RequestParam(required = false) Integer pageSize) {
        SeatFilterDTO filterDTO = new SeatFilterDTO();
        filterDTO.setArea(area);
        filterDTO.setStatus(status);
        filterDTO.setSeatType(seatType);
        filterDTO.setFloor(floor);
        filterDTO.setKeyword(keyword);
        filterDTO.setStartTime(startTime);
        filterDTO.setEndTime(endTime);
        if (pageNum != null) {
            filterDTO.setPageNum(pageNum);
        }
        if (pageSize != null) {
            filterDTO.setPageSize(pageSize);
        }
        return seatService.filterSeats(filterDTO);
    }

    /**
     * 个性化预约时段推荐（首页用）
     * 有历史：推荐最常预约时段或同天空位最多时段；无历史：推荐当日空位最多时段。
     */
    @ApiOperation(value = "预约时段推荐", notes = "首页进入时调用，返回个性化或全局时段推荐及空位数量")
    @GetMapping("/recommendation/slot")
    public R getSlotRecommendation(
            HttpServletRequest request,
            @ApiParam(value = "预约日期 yyyy-MM-dd", example = "2026-02-16") @RequestParam(required = false) String date) {
        Long userId = RequestUtil.getUserId(request);
        if (date == null || date.isEmpty()) {
            date = java.time.LocalDate.now().toString();
        }
        com.example.spring_seatreservation.Bean.dto.SlotRecommendationDTO dto = recommendationService.getSlotRecommendation(userId, date);
        return R.ok().data("recommendation", dto).msg("查询成功");
    }

    /**
     * 获取推荐座位（热门座位）
     */
    @ApiOperation(value = "获取推荐座位", notes = "获取最近7天的热门座位排行，不需要Token。根据预约次数排序，帮助用户快速找到受欢迎的座位")
    @GetMapping("/seats/recommend")
    public R getRecommendedSeats(
            @ApiParam(value = "返回数量（默认10，最大50）", example = "10") @RequestParam(required = false) Integer limit) {
        // 默认查询最近7天的热门座位
        String startDate = java.time.LocalDateTime.now().minusDays(7).toString().substring(0, 10);
        String endDate = java.time.LocalDateTime.now().toString().substring(0, 10);
        if (limit == null || limit <= 0) {
            limit = 10;
        }
        if (limit > 50) {
            limit = 50;
        }
        
        // 直接调用mapper获取热门座位数据
        List<java.util.Map<String, Object>> statistics = reservationMapper.getPopularSeats(startDate, endDate, limit);
        return R.ok()
                .msg("获取推荐座位成功")
                .data("seats", statistics);
    }
}