package com.example.spring_seatreservation.annotation;

import java.lang.annotation.*;

/**
 * 操作日志注解
 * 用于标记需要记录操作日志的方法
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OperationLog {

    /**
     * 操作类型（如：USER_STATUS_UPDATE、SEAT_ADD等）
     */
    String operationType();

    /**
     * 操作描述
     */
    String operationDesc();

    /**
     * 操作模块（如：用户管理、座位管理等）
     */
    String module();
}



































































