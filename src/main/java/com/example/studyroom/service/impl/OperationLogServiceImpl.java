package com.example.studyroom.service.impl;

import com.example.spring_seatreservation.Bean.OperationLog;
import com.example.spring_seatreservation.Bean.R;
import com.example.spring_seatreservation.Bean.dto.PageDTO;
import com.example.spring_seatreservation.exception.BusinessException;
import com.example.studyroom.mapper.OperationLogMapper;
import com.example.studyroom.service.OperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 操作日志服务实现类
 */
@Service
public class OperationLogServiceImpl implements OperationLogService {

    @Autowired
    private OperationLogMapper operationLogMapper;

    @Override
    public void recordOperation(Long operatorId, String operatorName, String operationType,
                                String operationDesc, String module, String requestMethod,
                                String requestUrl, String requestParams, String ipAddress,
                                Integer operationStatus, String errorMsg) {
        OperationLog operationLog = new OperationLog();
        operationLog.setOperatorId(operatorId);
        operationLog.setOperatorName(operatorName);
        operationLog.setOperationType(operationType);
        operationLog.setOperationDesc(operationDesc);
        operationLog.setModule(module);
        operationLog.setRequestMethod(requestMethod);
        operationLog.setRequestUrl(requestUrl);
        operationLog.setRequestParams(requestParams);
        operationLog.setIpAddress(ipAddress);
        operationLog.setOperationStatus(operationStatus != null ? operationStatus : 1);
        operationLog.setErrorMsg(errorMsg);
        operationLog.setOperationTime(LocalDateTime.now());

        operationLogMapper.insert(operationLog);
    }

    @Override
    public R getOperationLogList(PageDTO pageDTO, Long operatorId, String operationType,
                                String module, String startTime, String endTime) {
        // 参数校验和默认值设置
        if (pageDTO == null) {
            pageDTO = new PageDTO();
        }
        if (pageDTO.getPageNum() == null || pageDTO.getPageNum() < 1) {
            pageDTO.setPageNum(1);
        }
        if (pageDTO.getPageSize() == null || pageDTO.getPageSize() < 1) {
            pageDTO.setPageSize(10);
        }
        if (pageDTO.getPageSize() > 100) {
            pageDTO.setPageSize(100);
        }

        // 查询操作日志列表
        List<OperationLog> logs = operationLogMapper.selectOperationLogList(
                operatorId, operationType, module, startTime, endTime,
                pageDTO.getOffset(), pageDTO.getPageSize());

        // 统计总数
        int total = operationLogMapper.countOperationLogList(
                operatorId, operationType, module, startTime, endTime);

        // 直接按前端预期结构返回：data.list / data.total / data.page / data.pageSize
        return R.ok()
                .data("list", logs)
                .data("total", total)
                .data("page", pageDTO.getPageNum())
                .data("pageSize", pageDTO.getPageSize());
    }

    @Override
    public R getOperationLogDetail(Long logId) {
        if (logId == null || logId <= 0) {
            throw new BusinessException(400, "日志ID不能为空");
        }

        OperationLog operationLog = operationLogMapper.selectById(logId);
        if (operationLog == null) {
            throw new BusinessException(404, "操作日志不存在");
        }

        return R.ok().data("log", operationLog);
    }
}



































































