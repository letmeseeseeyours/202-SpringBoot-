package com.example.spring_seatreservation.Bean.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 【新增】带位置验证的签到请求体：签到码 + 经纬度或手动选择自习室
 */
@Data
@ApiModel(description = "带位置验证的签到参数")
public class CheckInWithLocationDTO {
    @ApiModelProperty(value = "预约记录ID", required = true)
    private Long recordId;
    @ApiModelProperty(value = "6位签到码", required = true)
    private String signCode;
    @ApiModelProperty("纬度（定位成功时传）")
    private Double latitude;
    @ApiModelProperty("经度（定位成功时传）")
    private Double longitude;
    @ApiModelProperty("手动选择的自习室ID（定位失败时传，需与预约座位所在区域对应）")
    private Long manualRoomId;
}
