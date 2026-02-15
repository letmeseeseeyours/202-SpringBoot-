package com.example.spring_seatreservation.Bean;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 座位评价实体类
 */
@Data
@ApiModel(description = "座位评价")
public class SeatReview implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "评价ID")
    private Long reviewId;

    @ApiModelProperty(value = "用户ID（评价人）")
    private Long userId;

    @ApiModelProperty(value = "座位ID")
    private Long seatId;

    @ApiModelProperty(value = "预约记录ID（关联的预约）")
    private Long recordId;

    @ApiModelProperty(value = "评分（1-5星）")
    private Integer rating;

    @ApiModelProperty(value = "评价内容")
    private String content;

    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createTime;

    @ApiModelProperty(value = "更新时间")
    private LocalDateTime updateTime;

    // 关联查询字段
    @ApiModelProperty(value = "用户名")
    private String username;

    @ApiModelProperty(value = "真实姓名")
    private String realName;

    @ApiModelProperty(value = "座位编号")
    private String seatNumber;

    @ApiModelProperty(value = "区域")
    private String area;
}




































































