package com.example.spring_seatreservation.Bean.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * 座位评价DTO
 */
@Data
@ApiModel(description = "座位评价DTO")
public class SeatReviewDTO {

    @ApiModelProperty(value = "座位ID", required = true)
    @NotNull(message = "座位ID不能为空")
    private Long seatId;

    @ApiModelProperty(value = "预约记录ID（可选，如果是对特定预约的评价）")
    private Long recordId;

    @ApiModelProperty(value = "评分（1-5星）", required = true)
    @NotNull(message = "评分不能为空")
    @Min(value = 1, message = "评分最低为1星")
    @Max(value = 5, message = "评分最高为5星")
    private Integer rating;

    @ApiModelProperty(value = "评价内容")
    private String content;
}




































































