package com.example.spring_seatreservation.controller;

import com.example.spring_seatreservation.Bean.R;
import com.example.spring_seatreservation.annotation.OperationLog;
import com.example.spring_seatreservation.exception.BusinessException;
import com.example.spring_seatreservation.util.AdminUtil;
import com.example.studyroom.mapper.SeatReviewMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 管理端 - 座位评价管理接口
 * 对应前端 /admin/reviews 相关接口
 */
@Api(tags = "座位评价管理（管理端）")
@RestController
@RequestMapping("/admin/reviews")
public class SeatReviewController {

    @Autowired
    private SeatReviewMapper seatReviewMapper;

    @Autowired
    private AdminUtil adminUtil;

    /**
     * 获取评价列表（分页）
     */
    @ApiOperation(value = "获取评价列表", notes = "需要管理员权限")
    @GetMapping
    public R getReviews(
            @ApiParam("座位ID") @RequestParam(required = false) Long seatId,
            @ApiParam("评分") @RequestParam(required = false) Integer rating,
            @ApiParam("页码") @RequestParam(required = false, defaultValue = "1") Integer page,
            @ApiParam("每页数量") @RequestParam(required = false, defaultValue = "20") Integer pageSize,
            HttpServletRequest request) {
        adminUtil.checkAdmin(request);
        if (page == null || page <= 0) {
            page = 1;
        }
        if (pageSize == null || pageSize <= 0) {
            pageSize = 20;
        }
        int offset = (page - 1) * pageSize;

        List<com.example.spring_seatreservation.Bean.SeatReview> list =
                seatReviewMapper.selectReviewList(seatId, rating, offset, pageSize);
        int total = seatReviewMapper.countReviewList(seatId, rating);

        return R.ok()
                .data("list", list)
                .data("total", total)
                .data("page", page)
                .data("pageSize", pageSize)
                .msg("查询成功");
    }

    /**
     * 删除评价
     */
    @ApiOperation(value = "删除评价", notes = "需要管理员权限")
    @OperationLog(operationType = "REVIEW_DELETE", operationDesc = "删除座位评价", module = "评价管理")
    @DeleteMapping("/{reviewId}")
    public R deleteReview(
            @ApiParam(value = "评价ID", required = true) @PathVariable Long reviewId,
            HttpServletRequest request) {
        adminUtil.checkAdmin(request);
        if (reviewId == null) {
            throw new BusinessException(400, "评价ID不能为空");
        }
        int result = seatReviewMapper.deleteById(reviewId);
        if (result > 0) {
            return R.ok().msg("删除成功");
        } else {
            throw new BusinessException(500, "删除失败");
        }
    }
}
