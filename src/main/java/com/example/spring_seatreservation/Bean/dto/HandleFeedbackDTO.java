package com.example.spring_seatreservation.Bean.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 处理反馈DTO
 */
@Data
@ApiModel(description = "处理反馈DTO")
public class HandleFeedbackDTO {

    @ApiModelProperty(value = "处理状态（0-待处理，1-处理中，2-已处理，3-已关闭）", required = true)
    @NotNull(message = "处理状态不能为空")
    private Integer status;

    @ApiModelProperty(value = "处理备注")
    private String handleRemark;
}




































































