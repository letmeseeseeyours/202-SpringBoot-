package com.example.spring_seatreservation.Bean.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 座位管理DTO
 */
@ApiModel(description = "座位管理参数")
@Data
public class SeatManageDTO {
    /**
     * 座位ID（更新时需要）
     */
    @ApiModelProperty(value = "座位ID（更新时需要）")
    private Long seatId;

    /**
     * 座位编号
     */
    @ApiModelProperty(value = "座位编号", required = true, example = "1F-E-001")
    @NotBlank(message = "座位编号不能为空")
    private String seatNumber;

    /**
     * 区域名称
     */
    @ApiModelProperty(value = "区域名称", required = true, example = "东区")
    @NotBlank(message = "区域名称不能为空")
    private String area;

    /**
     * 座位状态（0-空闲，1-已预约，2-维护中）
     */
    @ApiModelProperty(value = "座位状态：0-空闲，1-已预约，2-维护中", required = true, example = "0")
    @NotNull(message = "座位状态不能为空")
    private Integer status;

    /**
     * 座位类型（0-普通座位，1-带电源座位，2-静音区座位）
     */
    @ApiModelProperty(value = "座位类型：0-普通座位，1-带电源座位，2-静音区座位", required = true, example = "0")
    @NotNull(message = "座位类型不能为空")
    private Integer seatType;

    /**
     * 座位描述
     */
    @ApiModelProperty(value = "座位描述", example = "普通座位")
    private String description;

    /**
     * 楼层
     */
    @ApiModelProperty(value = "楼层", example = "1")
    private Integer floor;
}

