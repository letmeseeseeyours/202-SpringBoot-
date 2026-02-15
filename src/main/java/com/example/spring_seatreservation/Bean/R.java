package com.example.spring_seatreservation.Bean;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * 统一返回结果类
 */
@ApiModel(description = "统一响应结果")
public class R implements Serializable {
    @ApiModelProperty(value = "状态码：200-成功，其他-失败")
    private Integer code; // 状态码
    
    @ApiModelProperty(value = "提示消息")
    private String msg;   // 消息
    
    @ApiModelProperty(value = "响应数据")
    private Map<String, Object> data = new HashMap<>(); // 响应数据

    // 私有构造方法，禁止外部直接创建
    private R() {}

    // 成功返回
    public static R ok() {
        R r = new R();
        r.setCode(200);
        r.setMsg("成功");
        return r;
    }

    // 失败返回
    public static R error() {
        R r = new R();
        r.setCode(500);
        r.setMsg("失败");
        return r;
    }

    // 链式编程设置数据
    public R data(String key, Object value) {
        this.data.put(key, value);
        return this;
    }

    public R msg(String msg) {
        this.setMsg(msg);
        return this;
    }

    public R code(Integer code) {
        this.setCode(code);
        return this;
    }

    // Getter 和 Setter 方法
    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public Map<String, Object> getData() {
        return data;
    }

    public void setData(Map<String, Object> data) {
        this.data = data;
    }
}