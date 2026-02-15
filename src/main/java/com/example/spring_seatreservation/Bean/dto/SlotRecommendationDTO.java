package com.example.spring_seatreservation.Bean.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 个性化预约时段推荐结果 DTO
 */
@ApiModel(description = "预约时段推荐结果")
@Data
public class SlotRecommendationDTO {

    @ApiModelProperty(value = "推荐类型：personalized-个性化，global-全局兜底")
    private String type;

    @ApiModelProperty(value = "展示给用户的提示文案")
    private String message;

    @ApiModelProperty(value = "推荐时段（可为空，表示当日已约满）")
    private SlotTime slot;

    @ApiModelProperty(value = "该时段当前空位数量")
    private Integer freeCount;

    @ApiModelProperty(value = "当日是否已约满")
    private Boolean full;

    @Data
    public static class SlotTime {
        @ApiModelProperty(value = "开始时间 HH:mm:ss")
        private String startTime;
        @ApiModelProperty(value = "结束时间 HH:mm:ss")
        private String endTime;
        @ApiModelProperty(value = "展示用时段，如 14:00-18:00")
        private String label;
    }
}
