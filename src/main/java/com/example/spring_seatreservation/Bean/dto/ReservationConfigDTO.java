package com.example.spring_seatreservation.Bean.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 预约规则配置DTO
 */
@Data
@ApiModel(description = "预约规则配置DTO")
public class ReservationConfigDTO {

    @ApiModelProperty(value = "配置ID（更新时需要）")
    private Long configId;

    @ApiModelProperty(value = "配置键", required = true)
    @NotBlank(message = "配置键不能为空")
    private String configKey;

    @ApiModelProperty(value = "配置值", required = true)
    @NotBlank(message = "配置值不能为空")
    private String configValue;

    @ApiModelProperty(value = "配置名称（描述）", required = true)
    @NotBlank(message = "配置名称不能为空")
    private String configName;

    @ApiModelProperty(value = "配置类型（STRING-字符串，INTEGER-整数，BOOLEAN-布尔值，TIME-时间）", required = true)
    @NotBlank(message = "配置类型不能为空")
    private String configType;

    @ApiModelProperty(value = "是否启用（0-禁用，1-启用）", required = true)
    @NotNull(message = "是否启用不能为空")
    private Integer isEnabled;

    @ApiModelProperty(value = "备注说明")
    private String remark;

    // 显式 getter/setter，避免在未启用 Lombok 注解处理器时编译失败
    public Long getConfigId() {
        return configId;
    }

    public void setConfigId(Long configId) {
        this.configId = configId;
    }

    public String getConfigKey() {
        return configKey;
    }

    public void setConfigKey(String configKey) {
        this.configKey = configKey;
    }

    public String getConfigValue() {
        return configValue;
    }

    public void setConfigValue(String configValue) {
        this.configValue = configValue;
    }

    public String getConfigName() {
        return configName;
    }

    public void setConfigName(String configName) {
        this.configName = configName;
    }

    public String getConfigType() {
        return configType;
    }

    public void setConfigType(String configType) {
        this.configType = configType;
    }

    public Integer getIsEnabled() {
        return isEnabled;
    }

    public void setIsEnabled(Integer isEnabled) {
        this.isEnabled = isEnabled;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}





























































