package com.example.spring_seatreservation.Bean;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 预约记录实体类
 */
@Data
public class Reservation implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 预约记录ID（主键）
     */
    private Long recordId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 座位ID
     */
    private Long seatId;

    /**
     * 预约开始时间
     */
    private LocalDateTime startTime;

    /**
     * 预约结束时间
     */
    private LocalDateTime endTime;

    /**
     * 预约状态（0-正常，1-已取消，2-已过期）
     */
    private Integer status;

    /**
     * 是否已签到（0-未签到，1-已签到）
     */
    private Integer isCheckedIn;

    /**
     * 签到时间
     */
    private LocalDateTime checkInTime;

    /** 【新增】限时单次签到码：6位，仅在开始前10分钟至开始后15分钟内有效，使用后作废 */
    private String signCode;
    /** 【新增】签到码是否已使用（0-未使用，1-已使用） */
    private Integer signCodeUsed;
    /** 【新增】签到码过期时间（预约开始后15分钟） */
    private LocalDateTime signCodeExpireAt;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 取消时间
     */
    private LocalDateTime cancelTime;

    /**
     * 取消原因
     */
    private String cancelReason;

    // 关联字段（用于查询时关联座位信息）
    /**
     * 座位编号（关联查询）
     */
    private String seatNumber;

    /**
     * 区域名称（关联查询）
     */
    private String area;

    /**
     * 楼层（关联查询）
     */
    private Integer floor;

    /**
     * 用户名（关联查询）
     */
    private String username;

    /**
     * 真实姓名（关联查询）
     */
    private String realName;

    /**
     * 学号/工号（关联查询）
     */
    private String studentId;

    /**
     * 预约日期（关联查询，格式 yyyy-MM-dd，用于列表展示）
     */
    private String date;

    // 显式 getter/setter，避免在未启用 Lombok 注解处理器时编译失败
    public Long getRecordId() {
        return recordId;
    }

    public void setRecordId(Long recordId) {
        this.recordId = recordId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getSeatId() {
        return seatId;
    }

    public void setSeatId(Long seatId) {
        this.seatId = seatId;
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

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getIsCheckedIn() {
        return isCheckedIn;
    }

    public void setIsCheckedIn(Integer isCheckedIn) {
        this.isCheckedIn = isCheckedIn;
    }

    public LocalDateTime getCheckInTime() {
        return checkInTime;
    }

    public void setCheckInTime(LocalDateTime checkInTime) {
        this.checkInTime = checkInTime;
    }

    public String getSignCode() { return signCode; }
    public void setSignCode(String signCode) { this.signCode = signCode; }
    public Integer getSignCodeUsed() { return signCodeUsed; }
    public void setSignCodeUsed(Integer signCodeUsed) { this.signCodeUsed = signCodeUsed; }
    public LocalDateTime getSignCodeExpireAt() { return signCodeExpireAt; }
    public void setSignCodeExpireAt(LocalDateTime signCodeExpireAt) { this.signCodeExpireAt = signCodeExpireAt; }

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

    public LocalDateTime getCancelTime() {
        return cancelTime;
    }

    public void setCancelTime(LocalDateTime cancelTime) {
        this.cancelTime = cancelTime;
    }

    public String getCancelReason() {
        return cancelReason;
    }

    public void setCancelReason(String cancelReason) {
        this.cancelReason = cancelReason;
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

    public Integer getFloor() {
        return floor;
    }

    public void setFloor(Integer floor) {
        this.floor = floor;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}


