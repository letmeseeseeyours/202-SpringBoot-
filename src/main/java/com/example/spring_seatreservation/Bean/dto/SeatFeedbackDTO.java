package com.example.spring_seatreservation.Bean.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 座位问题反馈DTO
 */
@Data
@ApiModel(description = "座位问题反馈DTO")
public class SeatFeedbackDTO {

    @ApiModelProperty(value = "座位ID", required = true)
    @NotNull(message = "座位ID不能为空")
    private Long seatId;

    @ApiModelProperty(value = "预约记录ID（可选）")
    private Long recordId;

    @ApiModelProperty(value = "反馈类型（1-设施损坏，2-环境问题，3-噪音问题，4-其他）", required = true)
    @NotNull(message = "反馈类型不能为空")
    private Integer feedbackType;

    @ApiModelProperty(value = "反馈标题", required = true)
    @NotBlank(message = "反馈标题不能为空")
    private String title;

    @ApiModelProperty(value = "反馈内容", required = true)
    @NotBlank(message = "反馈内容不能为空")
    private String content;

    @ApiModelProperty(value = "反馈图片（多个图片URL，逗号分隔）")
    private String images;
}




































































