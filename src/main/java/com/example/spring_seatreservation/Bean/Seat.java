package com.example.spring_seatreservation.Bean;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 座位实体类
 */
@Data
public class Seat implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 座位ID（主键）
     */
    private Long seatId;

    /**
     * 座位编号
     */
    private String seatNumber;

    /**
     * 区域名称（如：东区、西区）
     */
    private String area;

    /**
     * 座位状态（0-空闲，1-已预约，2-维护中）
     */
    private Integer status;

    /**
     * 座位类型（0-普通座位，1-带电源座位，2-静音区座位）
     */
    private Integer seatType;

    /**
     * 座位描述
     */
    private String description;

    /**
     * 楼层
     */
    private Integer floor;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    // 显式 getter/setter，避免在未启用 Lombok 注解处理器时编译失败
    public Long getSeatId() {
        return seatId;
    }

    public void setSeatId(Long seatId) {
        this.seatId = seatId;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber;
    }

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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getFloor() {
        return floor;
    }

    public void setFloor(Integer floor) {
        this.floor = floor;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }
}













