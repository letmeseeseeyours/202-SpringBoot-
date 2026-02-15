package com.example.spring_seatreservation.Bean;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 座位问题反馈实体类
 */
@Data
@ApiModel(description = "座位问题反馈")
public class SeatFeedback implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "反馈ID")
    private Long feedbackId;

    @ApiModelProperty(value = "用户ID（反馈人）")
    private Long userId;

    @ApiModelProperty(value = "座位ID")
    private Long seatId;

    @ApiModelProperty(value = "预约记录ID（关联的预约）")
    private Long recordId;

    @ApiModelProperty(value = "反馈类型（1-设施损坏，2-环境问题，3-噪音问题，4-其他）")
    private Integer feedbackType;

    @ApiModelProperty(value = "反馈标题")
    private String title;

    @ApiModelProperty(value = "反馈内容")
    private String content;

    @ApiModelProperty(value = "反馈图片（多个图片URL，逗号分隔）")
    private String images;

    @ApiModelProperty(value = "处理状态（0-待处理，1-处理中，2-已处理，3-已关闭）")
    private Integer status;

    @ApiModelProperty(value = "处理人ID（管理员）")
    private Long handlerId;

    @ApiModelProperty(value = "处理时间")
    private LocalDateTime handleTime;

    @ApiModelProperty(value = "处理备注")
    private String handleRemark;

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

    @ApiModelProperty(value = "处理人用户名")
    private String handlerUsername;
}




































































