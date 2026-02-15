package com.example.spring_seatreservation.Bean;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户违规统计实体类
 */
@Data
@ApiModel(description = "用户违规统计")
public class UserViolationSummary implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "统计ID")
    private Long summaryId;

    @ApiModelProperty(value = "用户ID")
    private Long userId;

    @ApiModelProperty(value = "累计违规积分（扣分总和）")
    private Integer totalScore;

    @ApiModelProperty(value = "违规次数")
    private Integer violationCount;

    @ApiModelProperty(value = "最近一次违规时间")
    private LocalDateTime lastViolationTime;

    @ApiModelProperty(value = "是否在黑名单（0-否，1-是）")
    private Integer isBlacklisted;

    @ApiModelProperty(value = "加入黑名单原因")
    private String blacklistReason;

    @ApiModelProperty(value = "加入黑名单时间")
    private LocalDateTime blacklistTime;

    @ApiModelProperty(value = "更新时间")
    private LocalDateTime updateTime;

    // 关联查询字段
    @ApiModelProperty(value = "用户名")
    private String username;

    @ApiModelProperty(value = "真实姓名")
    private String realName;

    @ApiModelProperty(value = "学号/工号")
    private String studentId;
}




































































