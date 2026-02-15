package com.example.spring_seatreservation.Bean;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 自习室位置配置（用于签到位置验证，与 seat.area 对应）
 * 【新增】限时单次签到码+位置验证 双重签到功能
 */
public class StudyRoom implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    /** 自习室/区域名称，与 seat.area 一致（如：东区、西区） */
    private String name;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public BigDecimal getLatitude() { return latitude; }
    public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }
    public BigDecimal getLongitude() { return longitude; }
    public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}
