package com.example.studyroom.service;

import com.example.spring_seatreservation.Bean.R;
import com.example.spring_seatreservation.Bean.dto.PageDTO;

/**
 * 操作日志服务接口
 */
public interface OperationLogService {

    /**
     * 记录操作日志
     * @param operatorId 操作员ID
     * @param operatorName 操作员用户名
     * @param operationType 操作类型
     * @param operationDesc 操作描述
     * @param module 操作模块
     * @param requestMethod 请求方法
     * @param requestUrl 请求URL
     * @param requestParams 请求参数（JSON格式）
     * @param ipAddress IP地址
     * @param operationStatus 操作状态（0-失败，1-成功）
     * @param errorMsg 错误信息（可选）
     */
    void recordOperation(Long operatorId, String operatorName, String operationType,
                        String operationDesc, String module, String requestMethod,
                        String requestUrl, String requestParams, String ipAddress,
                        Integer operationStatus, String errorMsg);

    /**
     * 获取操作日志列表（分页、条件查询）
     * @param pageDTO 分页参数
     * @param operatorId 操作员ID（可选）
     * @param operationType 操作类型（可选）
     * @param module 操作模块（可选）
     * @param startTime 开始时间（可选，格式：yyyy-MM-dd HH:mm:ss）
     * @param endTime 结束时间（可选，格式：yyyy-MM-dd HH:mm:ss）
     * @return 操作日志列表
     */
    R getOperationLogList(PageDTO pageDTO, Long operatorId, String operationType,
                         String module, String startTime, String endTime);

    /**
     * 根据日志ID获取操作日志详情
     * @param logId 日志ID
     * @return 操作日志详情
     */
    R getOperationLogDetail(Long logId);
}



































































