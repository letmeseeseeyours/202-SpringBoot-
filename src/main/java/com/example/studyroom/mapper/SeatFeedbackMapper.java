package com.example.studyroom.mapper;

import com.example.spring_seatreservation.Bean.SeatFeedback;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 座位问题反馈Mapper接口
 */
@Mapper
public interface SeatFeedbackMapper {

    /**
     * 根据反馈ID查询
     * @param feedbackId 反馈ID
     * @return 反馈信息
     */
    SeatFeedback selectById(@Param("feedbackId") Long feedbackId);

    /**
     * 根据座位ID查询反馈列表
     * @param seatId 座位ID
     * @param offset 偏移量
     * @param pageSize 每页数量
     * @return 反馈列表
     */
    List<SeatFeedback> selectBySeatId(@Param("seatId") Long seatId,
                                       @Param("offset") Integer offset,
                                       @Param("pageSize") Integer pageSize);

    /**
     * 统计座位的反馈数量
     * @param seatId 座位ID
     * @return 数量
     */
    int countBySeatId(@Param("seatId") Long seatId);

    /**
     * 根据用户ID查询反馈列表
     * @param userId 用户ID
     * @param offset 偏移量
     * @param pageSize 每页数量
     * @return 反馈列表
     */
    List<SeatFeedback> selectByUserId(@Param("userId") Long userId,
                                       @Param("offset") Integer offset,
                                       @Param("pageSize") Integer pageSize);

    /**
     * 统计用户的反馈数量
     * @param userId 用户ID
     * @return 数量
     */
    int countByUserId(@Param("userId") Long userId);

    /**
     * 根据用户ID查询反馈列表（支持反馈类型、处理状态筛选）
     */
    List<SeatFeedback> selectByUserIdWithFilter(@Param("userId") Long userId,
                                                 @Param("feedbackType") Integer feedbackType,
                                                 @Param("status") Integer status,
                                                 @Param("offset") Integer offset,
                                                 @Param("pageSize") Integer pageSize);

    /**
     * 统计用户的反馈数量（支持反馈类型、处理状态筛选）
     */
    int countByUserIdWithFilter(@Param("userId") Long userId,
                                @Param("feedbackType") Integer feedbackType,
                                @Param("status") Integer status);

    /**
     * 条件查询反馈列表（管理员用，支持分页）
     * @param seatId 座位ID（可选）
     * @param feedbackType 反馈类型（可选）
     * @param status 处理状态（可选）
     * @param offset 偏移量
     * @param pageSize 每页数量
     * @return 反馈列表
     */
    List<SeatFeedback> selectFeedbackList(@Param("seatId") Long seatId,
                                          @Param("feedbackType") Integer feedbackType,
                                          @Param("status") Integer status,
                                          @Param("offset") Integer offset,
                                          @Param("pageSize") Integer pageSize);

    /**
     * 统计符合条件的反馈数量
     * @param seatId 座位ID（可选）
     * @param feedbackType 反馈类型（可选）
     * @param status 处理状态（可选）
     * @return 数量
     */
    int countFeedbackList(@Param("seatId") Long seatId,
                         @Param("feedbackType") Integer feedbackType,
                         @Param("status") Integer status);

    /**
     * 插入反馈
     * @param feedback 反馈信息
     * @return 影响行数
     */
    int insert(SeatFeedback feedback);

    /**
     * 更新反馈
     * @param feedback 反馈信息
     * @return 影响行数
     */
    int update(SeatFeedback feedback);

    /**
     * 根据反馈ID删除
     * @param feedbackId 反馈ID
     * @return 影响行数
     */
    int deleteById(@Param("feedbackId") Long feedbackId);
}




































































