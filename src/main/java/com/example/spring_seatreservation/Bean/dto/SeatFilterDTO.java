package com.example.spring_seatreservation.Bean.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 座位筛选DTO
 */
@ApiModel(description = "座位筛选请求参数")
@Data
@EqualsAndHashCode(callSuper = false)
public class SeatFilterDTO extends PageDTO {

    /**
     * 区域名称（可选）
     */
    @ApiModelProperty(value = "区域名称", example = "东区")
    private String area;

    /**
     * 座位状态（0-空闲，1-已预约，2-维护中）
     */
    @ApiModelProperty(value = "座位状态：0-空闲，1-已预约，2-维护中")
    private Integer status;

    /**
     * 座位类型（0-普通座位，1-带电源座位，2-静音区座位）
     */
    @ApiModelProperty(value = "座位类型：0-普通，1-带电源，2-静音区")
    private Integer seatType;

    /**
     * 楼层（可选）
     */
    @ApiModelProperty(value = "楼层", example = "1")
    private Integer floor;

    /**
     * 预约开始时间（用于查询该时间段内可用的座位）
     */
    @ApiModelProperty(value = "预约开始时间（用于查询可用座位）", example = "2024-01-01 08:00:00")
    private LocalDateTime startTime;

    /**
     * 预约结束时间（用于查询该时间段内可用的座位）
     */
    @ApiModelProperty(value = "预约结束时间（用于查询可用座位）", example = "2024-01-01 12:00:00")
    private LocalDateTime endTime;

    /**
     * 是否只查询可用座位（当提供了startTime和endTime时，自动排除已被预约的座位）
     */
    @ApiModelProperty(value = "是否只查询可用座位（有时间段时自动生效）", example = "true")
    private Boolean onlyAvailable = false;

    /**
     * 关键字搜索（座位编号或描述）
     */
    @ApiModelProperty(value = "关键字搜索（座位编号或描述）", example = "A01")
    private String keyword;

    // 显式提供 getter/setter，避免在未启用 Lombok 注解处理器时编译失败
    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getSeatType() {
        return seatType;
    }

    public void setSeatType(Integer seatType) {
        this.seatType = seatType;
    }

    public Integer getFloor() {
        return floor;
    }

    public void setFloor(Integer floor) {
        this.floor = floor;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public Boolean getOnlyAvailable() {
        return onlyAvailable;
    }

    public void setOnlyAvailable(Boolean onlyAvailable) {
        this.onlyAvailable = onlyAvailable;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }
}

