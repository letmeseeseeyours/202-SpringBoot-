package com.example.spring_seatreservation.Bean.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 座位信息导出Excel实体类
 */
@Data
public class SeatExcel {

    @ExcelProperty(value = "座位ID", index = 0)
    private Long seatId;

    @ExcelProperty(value = "座位编号", index = 1)
    private String seatNumber;

    @ExcelProperty(value = "区域", index = 2)
    private String area;

    @ExcelProperty(value = "楼层", index = 3)
    private Integer floor;

    @ExcelProperty(value = "座位状态", index = 4)
    private String status;

    @ExcelProperty(value = "座位类型", index = 5)
    private String seatType;

    @ExcelProperty(value = "座位描述", index = 6)
    private String description;

    @ExcelProperty(value = "创建时间", index = 7)
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @ExcelProperty(value = "更新时间", index = 8)
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}





































































