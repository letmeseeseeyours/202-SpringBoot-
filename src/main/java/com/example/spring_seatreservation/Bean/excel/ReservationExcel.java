package com.example.spring_seatreservation.Bean.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 预约记录导出Excel实体类
 */
@Data
public class ReservationExcel {

    @ExcelProperty(value = "预约ID", index = 0)
    private Long recordId;

    @ExcelProperty(value = "用户名", index = 1)
    private String username;

    @ExcelProperty(value = "真实姓名", index = 2)
    private String realName;

    @ExcelProperty(value = "学号/工号", index = 3)
    private String studentId;

    @ExcelProperty(value = "座位编号", index = 4)
    private String seatNumber;

    @ExcelProperty(value = "区域", index = 5)
    private String area;

    @ExcelProperty(value = "楼层", index = 6)
    private Integer floor;

    @ExcelProperty(value = "预约开始时间", index = 7)
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @ExcelProperty(value = "预约结束时间", index = 8)
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    @ExcelProperty(value = "预约状态", index = 9)
    private String status;

    @ExcelProperty(value = "是否已签到", index = 10)
    private String isCheckedIn;

    @ExcelProperty(value = "签到时间", index = 11)
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private LocalDateTime checkInTime;

    @ExcelProperty(value = "取消时间", index = 12)
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private LocalDateTime cancelTime;

    @ExcelProperty(value = "取消原因", index = 13)
    private String cancelReason;

    @ExcelProperty(value = "创建时间", index = 14)
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}





































































