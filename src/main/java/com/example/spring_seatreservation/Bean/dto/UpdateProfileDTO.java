package com.example.spring_seatreservation.Bean.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Size;

/**
 * 修改个人信息请求 DTO
 */
@Data
@ApiModel("修改个人信息请求参数")
public class UpdateProfileDTO {

    @ApiModelProperty(value = "真实姓名/昵称", example = "张三")
    @Size(max = 50, message = "真实姓名长度不能超过50个字符")
    private String realName;

    @ApiModelProperty(value = "学号/工号", example = "20230001")
    @Size(max = 50, message = "学号/工号长度不能超过50个字符")
    private String studentId;

    @ApiModelProperty(value = "手机号", example = "13800000000")
    @Size(max = 20, message = "手机号长度不能超过20个字符")
    private String phone;

    @ApiModelProperty(value = "邮箱", example = "user@example.com")
    @Size(max = 100, message = "邮箱长度不能超过100个字符")
    private String email;
}
