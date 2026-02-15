package com.example.spring_seatreservation.controller;

import com.example.spring_seatreservation.Bean.R;
import com.example.spring_seatreservation.annotation.OperationLog;
import com.example.spring_seatreservation.exception.BusinessException;
import com.example.spring_seatreservation.util.AdminUtil;
import com.example.studyroom.mapper.UserViolationSummaryMapper;
import com.example.studyroom.mapper.ViolationMapper;
import com.example.studyroom.mapper.UserMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 管理端 - 违规管理接口
 * 对应前端 /admin/violations 相关接口
 */
@Api(tags = "违规管理（管理端）")
@RestController
@RequestMapping("/admin/violations")
public class ViolationController {

    @Autowired
    private ViolationMapper violationMapper;

    @Autowired
    private com.example.studyroom.service.ViolationService violationService;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserViolationSummaryMapper userViolationSummaryMapper;

    @Autowired
    private AdminUtil adminUtil;

    /**
     * 管理端：获取违规列表（分页）
     * 对应前端 /admin/violations 列表接口
     */
    @ApiOperation(value = "获取违规列表（分页）", notes = "需要管理员权限")
    @GetMapping
    public R getViolationList(
            @ApiParam("页码") @RequestParam(defaultValue = "1") Integer page,
            @ApiParam("每页数量") @RequestParam(defaultValue = "20") Integer pageSize,
            @ApiParam("用户ID") @RequestParam(required = false) Long userId,
            @ApiParam("违规类型") @RequestParam(required = false) Integer type,
            @ApiParam("处理状态") @RequestParam(required = false) Integer status,
            HttpServletRequest request) {
        adminUtil.checkAdmin(request);
        if (page == null || page <= 0) {
            page = 1;
        }
        if (pageSize == null || pageSize <= 0) {
            pageSize = 20;
        }
        int offset = (page - 1) * pageSize;
        List<Map<String, Object>> list = violationMapper.selectAdminViolationList(userId, type, status, offset, pageSize);
        int total = violationMapper.countAdminViolationList(userId, type, status);
        return R.ok()
                .data("list", list)
                .data("total", total)
                .data("page", page)
                .data("pageSize", pageSize)
                .msg("查询成功");
    }

    /**
     * 黑名单列表（分页）
     */
    @ApiOperation(value = "黑名单列表", notes = "需要管理员权限")
    @GetMapping("/blacklist")
    public R getBlacklist(
            @ApiParam("页码") @RequestParam(defaultValue = "1") Integer page,
            @ApiParam("每页数量") @RequestParam(defaultValue = "20") Integer pageSize,
            HttpServletRequest request) {
        adminUtil.checkAdmin(request);
        if (page == null || page <= 0) page = 1;
        if (pageSize == null || pageSize <= 0) pageSize = 20;
        int offset = (page - 1) * pageSize;
        List<Map<String, Object>> list = userViolationSummaryMapper.selectBlacklistPage(offset, pageSize);
        int total = userViolationSummaryMapper.countBlacklist();
        return R.ok().data("list", list).data("total", total).data("page", page).data("pageSize", pageSize).msg("查询成功");
    }

    /**
     * 解除黑名单
     */
    @ApiOperation(value = "解除黑名单", notes = "需要管理员权限")
    @PutMapping("/blacklist/{userId}/clear")
    public R clearBlacklist(
            @ApiParam(value = "用户ID", required = true) @PathVariable Long userId,
            HttpServletRequest request) {
        adminUtil.checkAdmin(request);
        if (userId == null) throw new BusinessException(400, "用户ID不能为空");
        int n = userViolationSummaryMapper.clearBlacklist(userId);
        if (n > 0) return R.ok().msg("已解除黑名单");
        return R.error().msg("该用户不在黑名单或解除失败");
    }

    /**
     * 获取违规统计（简单版，按类型聚合）
     */
    @ApiOperation(value = "获取违规统计", notes = "需要管理员权限")
    @GetMapping("/statistics")
    public R getViolationStatistics(
            @ApiParam("开始日期（yyyy-MM-dd）") @RequestParam(required = false) String startDate,
            @ApiParam("结束日期（yyyy-MM-dd）") @RequestParam(required = false) String endDate,
            HttpServletRequest request) {
        adminUtil.checkAdmin(request);
        if (startDate == null || startDate.isEmpty()) {
            startDate = java.time.LocalDate.now().minusDays(30).toString();
        }
        if (endDate == null || endDate.isEmpty()) {
            endDate = java.time.LocalDate.now().toString();
        }
        List<Map<String, Object>> statistics = violationMapper.getViolationStatistics(startDate, endDate);
        return R.ok().data("list", statistics).msg("查询成功");
    }

    /**
     * 处理违规（示例实现）
     */
    @ApiOperation(value = "处理违规", notes = "需要管理员权限")
    @OperationLog(operationType = "VIOLATION_HANDLE", operationDesc = "处理违规记录", module = "违规管理")
    @PostMapping("/{violationId}/handle")
    public R handleViolation(
            @ApiParam(value = "违规记录ID", required = true) @org.springframework.web.bind.annotation.PathVariable Long violationId,
            @ApiParam(value = "处理动作", required = true, allowableValues = "CONFIRM,CANCEL,WARN,SUSPEND,BAN")
            @org.springframework.web.bind.annotation.RequestBody java.util.Map<String, String> body,
            HttpServletRequest request) {
        adminUtil.checkAdmin(request);
        if (violationId == null) {
            throw new BusinessException(400, "违规记录ID不能为空");
        }
        String action = body != null ? body.get("action") : null;
        if (action == null || action.trim().isEmpty()) {
            throw new BusinessException(400, "处理动作不能为空");
        }
        // 查询违规记录
        Map<String, Object> record = violationMapper.selectById(violationId);
        if (record == null || record.isEmpty()) {
            throw new BusinessException(404, "违规记录不存在");
        }
        Long userId = record.get("user_id") != null ? ((Number) record.get("user_id")).longValue() : null;
        if (userId == null) {
            throw new BusinessException(500, "违规记录缺少用户信息");
        }

        // 获取当前管理员ID，用于记录到违规记录中
        Long operatorId = com.example.spring_seatreservation.util.RequestUtil.getUserId(request);

        // 梯度处罚规则：
        // warn    -> 仅标记违规已处理
        // suspend -> 标记已处理 + 禁用账号
        // ban     -> 标记已处理 + 禁用账号（视为严重违规）
        String actionLower = action.trim().toLowerCase();
        switch (actionLower) {
            case "warn":
                // 只更新违规记录为已处理
                violationMapper.updateHandleInfo(violationId, 1, operatorId);
                break;
            case "suspend":
            case "ban":
                // 更新违规记录为已处理
                violationMapper.updateHandleInfo(violationId, 1, operatorId);
                // 禁用用户账号（0-正常，1-禁用）
                userMapper.updateStatus(userId, 1);
                break;
            default:
                throw new BusinessException(400, "不支持的处理动作: " + action);
        }

        return R.ok().msg("处理成功");
    }
}
