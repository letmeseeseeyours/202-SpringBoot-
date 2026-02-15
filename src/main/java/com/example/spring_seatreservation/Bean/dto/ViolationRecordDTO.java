package com.example.spring_seatreservation.Bean.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 违规记录DTO
 */
@Data
@ApiModel(description = "违规记录DTO")
public class ViolationRecordDTO {

    @ApiModelProperty(value = "用户ID", required = true)
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @ApiModelProperty(value = "违规类型（1-未签到，2-频繁取消，3-恶意占用，4-其他）", required = true)
    @NotNull(message = "违规类型不能为空")
    private Integer violationType;

    @ApiModelProperty(value = "违规扣分（默认0）")
    private Integer violationScore;

    @ApiModelProperty(value = "违规描述")
    private String description;

    @ApiModelProperty(value = "关联ID（如预约记录ID）")
    private Long relatedId;
}




































































