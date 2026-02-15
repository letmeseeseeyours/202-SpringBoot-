package com.example.spring_seatreservation.controller;

import com.example.spring_seatreservation.Bean.R;
import com.example.spring_seatreservation.Bean.dto.PageDTO;
import com.example.spring_seatreservation.util.AdminUtil;
import com.example.studyroom.service.OperationLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 操作日志控制器
 */
@Api(tags = "操作日志管理")
@RestController
@RequestMapping("/admin/operation-logs")
@Validated
public class OperationLogController {

    @Autowired
    private OperationLogService operationLogService;

    @Autowired
    private AdminUtil adminUtil;

    /**
     * 获取操作日志列表（分页、条件查询）
     * 支持前端传 page/pageSize 或 pageNum/pageSize；日期传 startTime/endTime（或 startDate/endDate 会转成当天 00:00:00 和 23:59:59）
     */
    @ApiOperation(value = "获取操作日志列表", notes = "需要管理员权限，支持分页和多种条件查询")
    @GetMapping
    public R getOperationLogList(
            @ApiParam("页码") @RequestParam(required = false) Integer page,
            @ApiParam("每页数量") @RequestParam(required = false) Integer pageSize,
            @ApiParam(value = "操作员ID") @RequestParam(required = false) Long operatorId,
            @ApiParam(value = "操作类型") @RequestParam(required = false) String operationType,
            @ApiParam(value = "操作模块") @RequestParam(required = false) String module,
            @ApiParam(value = "开始时间", example = "2024-01-01 00:00:00") @RequestParam(required = false) String startTime,
            @ApiParam(value = "结束时间", example = "2024-01-31 23:59:59") @RequestParam(required = false) String endTime,
            @ApiParam(value = "开始日期(yyyy-MM-dd)，若未传 startTime 则用此补全") @RequestParam(required = false) String startDate,
            @ApiParam(value = "结束日期(yyyy-MM-dd)，若未传 endTime 则用此补全") @RequestParam(required = false) String endDate,
            HttpServletRequest request) {
        adminUtil.checkAdmin(request);
        if (startTime == null && startDate != null && !startDate.isEmpty()) {
            startTime = startDate + " 00:00:00";
        }
        if (endTime == null && endDate != null && !endDate.isEmpty()) {
            endTime = endDate + " 23:59:59";
        }
        PageDTO pageDTO = new PageDTO();
        int pageNum = (page != null && page > 0) ? page : 1;
        int size = (pageSize != null && pageSize > 0) ? pageSize : 20;
        if (size > 100) {
            size = 100;
        }
        pageDTO.setPageNum(pageNum);
        pageDTO.setPageSize(size);
        return operationLogService.getOperationLogList(pageDTO, operatorId, operationType, module, startTime, endTime);
    }

    /**
     * 获取操作日志详情
     */
    @ApiOperation(value = "获取操作日志详情", notes = "需要管理员权限")
    @GetMapping("/{logId}")
    public R getOperationLogDetail(
            @ApiParam(value = "日志ID", required = true) @PathVariable Long logId,
            HttpServletRequest request) {
        adminUtil.checkAdmin(request);
        return operationLogService.getOperationLogDetail(logId);
    }
}



































































