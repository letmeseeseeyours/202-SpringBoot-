package com.example.spring_seatreservation.controller;

import com.example.spring_seatreservation.Bean.R;
import com.example.spring_seatreservation.Bean.dto.ReservationConfigDTO;
import com.example.spring_seatreservation.annotation.OperationLog;
import com.example.spring_seatreservation.util.AdminUtil;
import com.example.studyroom.service.ReservationConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;

/**
 * 预约规则配置控制器
 */
@Api(tags = "预约规则配置")
@RestController
@RequestMapping("/admin/config")
@Validated
public class ReservationConfigController {

    @Autowired
    private ReservationConfigService configService;

    @Autowired
    private AdminUtil adminUtil;

    /**
     * 获取所有配置列表（原有接口，路径：/admin/config/list）
     */
    @ApiOperation(value = "获取配置列表", notes = "需要管理员权限，查询所有预约规则配置")
    @GetMapping("/list")
    public R getConfigList(
            @ApiParam(value = "是否启用：0-禁用，1-启用，不传则查询全部") @RequestParam(required = false) Integer isEnabled,
            HttpServletRequest request) {
        adminUtil.checkAdmin(request);
        return configService.getConfigList(isEnabled);
    }

    /**
     * 获取所有配置列表（管理端简化接口，路径：/admin/config）
     * 对应前端 adminApi.getConfigs()
     */
    @ApiOperation(value = "获取配置列表（管理端）", notes = "需要管理员权限，返回全部配置")
    @GetMapping
    public R getAllConfigs(HttpServletRequest request) {
        adminUtil.checkAdmin(request);
        return configService.getConfigList(null);
    }

    /**
     * 根据配置键获取配置
     */
    @ApiOperation(value = "根据配置键获取配置", notes = "需要管理员权限")
    @GetMapping("/key/{configKey}")
    public R getConfigByKey(
            @ApiParam(value = "配置键", required = true) @PathVariable String configKey,
            HttpServletRequest request) {
        adminUtil.checkAdmin(request);
        return configService.getConfigByKey(configKey);
    }

    /**
     * 根据配置键更新配置值（管理端简化接口）
     * 对应前端 adminApi.updateConfig(key, value)
     */
    @OperationLog(operationType = "CONFIG_UPDATE", operationDesc = "根据配置键更新预约规则配置", module = "配置管理")
    @ApiOperation(value = "根据配置键更新配置值", notes = "需要管理员权限")
    @PutMapping("/{configKey}")
    public R updateConfigByKey(
            @ApiParam(value = "配置键", required = true) @PathVariable String configKey,
            @ApiParam(value = "新的配置值", required = true) @RequestBody java.util.Map<String, String> body,
            HttpServletRequest request) {
        adminUtil.checkAdmin(request);
        String value = body != null ? body.get("value") : null;
        return configService.updateConfigValueByKey(configKey, value);
    }

    /**
     * 添加配置
     */
    @OperationLog(operationType = "CONFIG_ADD", operationDesc = "添加预约规则配置", module = "配置管理")
    @ApiOperation(value = "添加配置", notes = "需要管理员权限")
    @PostMapping("/add")
    public R addConfig(
            @ApiParam(value = "配置信息", required = true) @Valid @RequestBody ReservationConfigDTO configDTO,
            HttpServletRequest request) {
        adminUtil.checkAdmin(request);
        return configService.addConfig(configDTO);
    }

    /**
     * 更新配置
     */
    @OperationLog(operationType = "CONFIG_UPDATE", operationDesc = "更新预约规则配置", module = "配置管理")
    @ApiOperation(value = "更新配置", notes = "需要管理员权限")
    @PutMapping("/update")
    public R updateConfig(
            @ApiParam(value = "配置信息（需包含configId）", required = true) @Valid @RequestBody ReservationConfigDTO configDTO,
            HttpServletRequest request) {
        adminUtil.checkAdmin(request);
        return configService.updateConfig(configDTO);
    }

    /**
     * 删除配置
     */
    @OperationLog(operationType = "CONFIG_DELETE", operationDesc = "删除预约规则配置", module = "配置管理")
    @ApiOperation(value = "删除配置", notes = "需要管理员权限")
    @DeleteMapping("/{configId}")
    public R deleteConfig(
            @ApiParam(value = "配置ID", required = true) @PathVariable @NotNull Long configId,
            HttpServletRequest request) {
        adminUtil.checkAdmin(request);
        return configService.deleteConfig(configId);
    }
}


