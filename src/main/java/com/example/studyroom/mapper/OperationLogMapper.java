package com.example.studyroom.mapper;

import com.example.spring_seatreservation.Bean.OperationLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 操作日志Mapper接口
 */
@Mapper
public interface OperationLogMapper {

    /**
     * 插入操作日志
     * @param operationLog 操作日志
     * @return 影响行数
     */
    int insert(OperationLog operationLog);

    /**
     * 根据日志ID查询操作日志
     * @param logId 日志ID
     * @return 操作日志
     */
    OperationLog selectById(@Param("logId") Long logId);

    /**
     * 条件查询操作日志列表（分页）
     * @param operatorId 操作员ID（可选）
     * @param operationType 操作类型（可选）
     * @param module 操作模块（可选）
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @param offset 偏移量
     * @param pageSize 每页数量
     * @return 操作日志列表
     */
    List<OperationLog> selectOperationLogList(@Param("operatorId") Long operatorId,
                                               @Param("operationType") String operationType,
                                               @Param("module") String module,
                                               @Param("startTime") String startTime,
                                               @Param("endTime") String endTime,
                                               @Param("offset") Integer offset,
                                               @Param("pageSize") Integer pageSize);

    /**
     * 统计符合条件的操作日志数量
     * @param operatorId 操作员ID（可选）
     * @param operationType 操作类型（可选）
     * @param module 操作模块（可选）
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @return 总数
     */
    int countOperationLogList(@Param("operatorId") Long operatorId,
                              @Param("operationType") String operationType,
                              @Param("module") String module,
                              @Param("startTime") String startTime,
                              @Param("endTime") String endTime);

    /**
     * 删除指定时间之前的操作日志（用于日志清理）
     * @param beforeTime 指定时间
     * @return 影响行数
     */
    int deleteBeforeTime(@Param("beforeTime") String beforeTime);
}



































































