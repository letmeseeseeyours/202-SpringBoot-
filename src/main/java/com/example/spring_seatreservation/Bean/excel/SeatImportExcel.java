package com.example.spring_seatreservation.Bean.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

/**
 * 座位信息导入Excel实体类
 * 用于从Excel导入座位数据
 */
@Data
public class SeatImportExcel {

    @ExcelProperty(value = "座位编号", index = 0)
    private String seatNumber;

    @ExcelProperty(value = "区域", index = 1)
    private String area;

    @ExcelProperty(value = "楼层", index = 2)
    private Integer floor;

    @ExcelProperty(value = "座位状态", index = 3)
    private String status;

    @ExcelProperty(value = "座位类型", index = 4)
    private String seatType;

    @ExcelProperty(value = "座位描述", index = 5)
    private String description;

    // 显式提供 getter/setter，避免在未启用 Lombok 注解处理器时编译失败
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getSeatType() {
        return seatType;
    }

    public void setSeatType(String seatType) {
        this.seatType = seatType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}





























































