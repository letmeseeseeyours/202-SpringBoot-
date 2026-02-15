package com.example.spring_seatreservation.Bean.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

/**
 * 注册请求DTO
 */
@ApiModel(description = "用户注册请求参数")
@Data
public class RegisterDTO {

    /**
     * 用户名
     */
    @ApiModelProperty(value = "用户名", required = true, example = "student001")
    @NotBlank(message = "用户名不能为空")
    private String username;

    /**
     * 密码
     */
    @ApiModelProperty(value = "密码（6-20位）", required = true, example = "123456")
    @NotBlank(message = "密码不能为空")
    @Pattern(regexp = "^.{6,20}$", message = "密码长度必须在6-20位之间")
    private String password;

    /**
     * 真实姓名
     */
    @ApiModelProperty(value = "真实姓名", example = "张三")
    private String realName;

    /**
     * 学号/工号
     */
    @ApiModelProperty(value = "学号/工号", example = "2024002")
    private String studentId;

    /**
     * 手机号
     */
    @ApiModelProperty(value = "手机号", example = "13800000002")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    /**
     * 邮箱
     */
    @ApiModelProperty(value = "邮箱", example = "zhangsan@example.com")
    @Pattern(regexp = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$", message = "邮箱格式不正确")
    private String email;
}

