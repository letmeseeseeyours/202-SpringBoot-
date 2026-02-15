package com.example.spring_seatreservation.controller;

import com.example.spring_seatreservation.Bean.R;
import com.example.spring_seatreservation.Bean.SeatFeedback;
import com.example.spring_seatreservation.Bean.SeatReview;
import com.example.spring_seatreservation.exception.BusinessException;
import com.example.spring_seatreservation.util.RequestUtil;
import com.example.studyroom.mapper.SeatFeedbackMapper;
import com.example.studyroom.mapper.SeatReviewMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户端 - 我的评价、我的反馈
 */
@Api(tags = "用户端-我的评价/我的反馈")
@RestController
@RequestMapping("/seat-review")
public class UserSeatReviewController {

    @Autowired
    private SeatReviewMapper seatReviewMapper;

    @Autowired
    private SeatFeedbackMapper seatFeedbackMapper;

    @ApiOperation(value = "提交座位评价", notes = "需要登录，body: seatId, rating(1-5), comment(可选), recordId(可选)")
    @PostMapping("/submit")
    public R submitReview(
            @RequestBody java.util.Map<String, Object> body,
            HttpServletRequest request) {
        Long userId = RequestUtil.getUserId(request);
        if (userId == null) {
            throw new BusinessException(401, "未登录或Token无效");
        }
        Object seatIdObj = body.get("seatId");
        Object ratingObj = body.get("rating");
        if (seatIdObj == null) {
            throw new BusinessException(400, "座位ID不能为空");
        }
        if (ratingObj == null) {
            throw new BusinessException(400, "请选择评分");
        }
        long seatId = seatIdObj instanceof Number ? ((Number) seatIdObj).longValue() : Long.parseLong(seatIdObj.toString());
        int rating = ratingObj instanceof Number ? ((Number) ratingObj).intValue() : Integer.parseInt(ratingObj.toString());
        if (rating < 1 || rating > 5) {
            throw new BusinessException(400, "评分须为1-5星");
        }
        String content = body.get("comment") != null ? body.get("comment").toString().trim() : null;
        Long recordId = null;
        if (body.get("recordId") != null) {
            Object ro = body.get("recordId");
            recordId = ro instanceof Number ? ((Number) ro).longValue() : Long.parseLong(ro.toString());
        }
        // 同一用户对同一座位+同一预约只能评价一次，先查是否已评价
        SeatReview existing = seatReviewMapper.selectByUserSeatRecord(userId, seatId, recordId);
        if (existing != null) {
            throw new BusinessException(400, "您已评价过该预约，无需重复提交");
        }

        SeatReview review = new SeatReview();
        review.setUserId(userId);
        review.setSeatId(seatId);
        review.setRecordId(recordId);
        review.setRating(rating);
        review.setContent(StringUtils.hasText(content) ? content : null);
        review.setCreateTime(LocalDateTime.now());
        review.setUpdateTime(LocalDateTime.now());
        try {
            seatReviewMapper.insert(review);
        } catch (org.springframework.dao.DuplicateKeyException e) {
            throw new BusinessException(400, "您已评价过该预约，无需重复提交");
        }
        return R.ok().data("data", review).msg("评价提交成功");
    }

    @ApiOperation(value = "我的评价列表", notes = "需要登录；支持按座位号模糊、评分筛选")
    @GetMapping("/my-reviews")
    public R getMyReviews(
            @ApiParam("页码") @RequestParam(defaultValue = "1") Integer page,
            @ApiParam("每页数量") @RequestParam(defaultValue = "10") Integer pageSize,
            @ApiParam("座位号（模糊）") @RequestParam(required = false) String seatNumber,
            @ApiParam("评分（1-5）") @RequestParam(required = false) Integer rating,
            HttpServletRequest request) {
        Long userId = RequestUtil.getUserId(request);
        if (userId == null) {
            throw new BusinessException(401, "未登录或Token无效");
        }
        if (page == null || page <= 0) page = 1;
        if (pageSize == null || pageSize <= 0) pageSize = 10;
        int offset = (page - 1) * pageSize;
        String seatNumberTrim = StringUtils.hasText(seatNumber) ? seatNumber.trim() : null;
        List<SeatReview> list;
        int total;
        if (seatNumberTrim != null || (rating != null && rating >= 1 && rating <= 5)) {
            list = seatReviewMapper.selectByUserIdWithFilter(userId, seatNumberTrim, rating, offset, pageSize);
            total = seatReviewMapper.countByUserIdWithFilter(userId, seatNumberTrim, rating);
        } else {
            list = seatReviewMapper.selectByUserId(userId, offset, pageSize);
            total = seatReviewMapper.countByUserId(userId);
        }
        return R.ok()
                .data("list", list)
                .data("total", total)
                .data("page", page)
                .data("pageSize", pageSize)
                .msg("查询成功");
    }

    @ApiOperation(value = "我的反馈列表", notes = "需要登录；支持按反馈类型、处理状态筛选")
    @GetMapping("/my-feedbacks")
    public R getMyFeedbacks(
            @ApiParam("页码") @RequestParam(defaultValue = "1") Integer page,
            @ApiParam("每页数量") @RequestParam(defaultValue = "10") Integer pageSize,
            @ApiParam("反馈类型") @RequestParam(value = "type", required = false) Integer type,
            @ApiParam("处理状态") @RequestParam(value = "status", required = false) Integer status,
            HttpServletRequest request) {
        Long userId = RequestUtil.getUserId(request);
        if (userId == null) {
            throw new BusinessException(401, "未登录或Token无效");
        }
        if (page == null || page <= 0) page = 1;
        if (pageSize == null || pageSize <= 0) pageSize = 10;
        int offset = (page - 1) * pageSize;
        List<SeatFeedback> list;
        int total;
        if (type != null || status != null) {
            list = seatFeedbackMapper.selectByUserIdWithFilter(userId, type, status, offset, pageSize);
            total = seatFeedbackMapper.countByUserIdWithFilter(userId, type, status);
        } else {
            list = seatFeedbackMapper.selectByUserId(userId, offset, pageSize);
            total = seatFeedbackMapper.countByUserId(userId);
        }
        return R.ok()
                .data("list", list)
                .data("total", total)
                .data("page", page)
                .data("pageSize", pageSize)
                .msg("查询成功");
    }

    @ApiOperation(value = "提交问题反馈", notes = "需要登录，body: seatId, type(反馈类型1-4), content, images(可选)")
    @PostMapping("/feedback")
    public R submitFeedback(
            @RequestBody java.util.Map<String, Object> body,
            HttpServletRequest request) {
        Long userId = RequestUtil.getUserId(request);
        if (userId == null) {
            throw new BusinessException(401, "未登录或Token无效");
        }
        Object seatIdObj = body.get("seatId");
        Object typeObj = body.get("type");
        Object contentObj = body.get("content");
        if (seatIdObj == null) {
            throw new BusinessException(400, "座位ID不能为空");
        }
        if (typeObj == null) {
            throw new BusinessException(400, "反馈类型不能为空");
        }
        if (contentObj == null || !StringUtils.hasText(contentObj.toString())) {
            throw new BusinessException(400, "反馈内容不能为空");
        }
        int feedbackType = typeObj instanceof Number ? ((Number) typeObj).intValue() : Integer.parseInt(typeObj.toString());
        long seatId = seatIdObj instanceof Number ? ((Number) seatIdObj).longValue() : Long.parseLong(seatIdObj.toString());
        String content = contentObj.toString().trim();
        if (content.length() < 10) {
            throw new BusinessException(400, "反馈内容至少10个字符");
        }
        if (content.length() > 500) {
            throw new BusinessException(400, "反馈内容不超过500个字符");
        }
        String title = content.length() > 50 ? content.substring(0, 50) + "..." : content;
        String images = null;
        Object imagesObj = body.get("images");
        if (imagesObj instanceof List && !((List<?>) imagesObj).isEmpty()) {
            images = ((List<?>) imagesObj).stream()
                    .map(String::valueOf)
                    .collect(Collectors.joining(","));
        }
        SeatFeedback feedback = new SeatFeedback();
        feedback.setUserId(userId);
        feedback.setSeatId(seatId);
        feedback.setFeedbackType(feedbackType);
        feedback.setTitle(title);
        feedback.setContent(content);
        feedback.setImages(images);
        feedback.setStatus(0);
        feedback.setCreateTime(LocalDateTime.now());
        feedback.setUpdateTime(LocalDateTime.now());
        seatFeedbackMapper.insert(feedback);
        return R.ok().data("data", feedback).msg("反馈提交成功");
    }
}
