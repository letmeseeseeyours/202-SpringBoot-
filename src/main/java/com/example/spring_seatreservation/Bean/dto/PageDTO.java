package com.example.spring_seatreservation.Bean.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 分页请求DTO
 */
@ApiModel(description = "分页请求参数")
@Data
public class PageDTO {
    /**
     * 当前页码，默认1
     */
    @ApiModelProperty(value = "当前页码", example = "1")
    private Integer pageNum = 1;

    /**
     * 每页数量，默认10
     */
    @ApiModelProperty(value = "每页数量", example = "10")
    private Integer pageSize = 10;

    /**
     * 计算偏移量
     * @return 偏移量
     */
    public Integer getOffset() {
        return (pageNum - 1) * pageSize;
    }

    // 显式提供 getter/setter，避免在未启用 Lombok 注解处理器时编译失败
    public Integer getPageNum() {
        return pageNum;
    }

    public void setPageNum(Integer pageNum) {
        this.pageNum = pageNum;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }
}

