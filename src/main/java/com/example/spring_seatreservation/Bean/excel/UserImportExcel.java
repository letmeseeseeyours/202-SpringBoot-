package com.example.spring_seatreservation.Bean.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

/**
 * 用户信息导入Excel实体类
 * 用于从Excel导入用户数据
 */
@Data
public class UserImportExcel {

    @ExcelProperty(value = "用户名", index = 0)
    private String username;

    @ExcelProperty(value = "密码", index = 1)
    private String password;

    @ExcelProperty(value = "真实姓名", index = 2)
    private String realName;

    @ExcelProperty(value = "学号/工号", index = 3)
    private String studentId;

    @ExcelProperty(value = "手机号", index = 4)
    private String phone;

    @ExcelProperty(value = "邮箱", index = 5)
    private String email;

    @ExcelProperty(value = "用户状态", index = 6)
    private String status;

    @ExcelProperty(value = "用户角色", index = 7)
    private String role;

    // 显式 getter/setter，避免在未启用 Lombok 注解处理器时编译失败
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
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

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}





























































