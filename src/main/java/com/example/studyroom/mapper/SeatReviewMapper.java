package com.example.studyroom.mapper;

import com.example.spring_seatreservation.Bean.SeatReview;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 座位评价Mapper接口
 */
@Mapper
public interface SeatReviewMapper {

    /**
     * 根据评价ID查询
     * @param reviewId 评价ID
     * @return 评价信息
     */
    SeatReview selectById(@Param("reviewId") Long reviewId);

    /**
     * 根据座位ID查询评价列表
     * @param seatId 座位ID
     * @param offset 偏移量
     * @param pageSize 每页数量
     * @return 评价列表
     */
    List<SeatReview> selectBySeatId(@Param("seatId") Long seatId,
                                     @Param("offset") Integer offset,
                                     @Param("pageSize") Integer pageSize);

    /**
     * 统计座位的评价数量
     * @param seatId 座位ID
     * @return 数量
     */
    int countBySeatId(@Param("seatId") Long seatId);

    /**
     * 计算座位的平均评分
     * @param seatId 座位ID
     * @return 平均评分（保留2位小数）
     */
    Double getAverageRating(@Param("seatId") Long seatId);

    /**
     * 根据用户ID查询评价列表
     * @param userId 用户ID
     * @param offset 偏移量
     * @param pageSize 每页数量
     * @return 评价列表
     */
    List<SeatReview> selectByUserId(@Param("userId") Long userId,
                                     @Param("offset") Integer offset,
                                     @Param("pageSize") Integer pageSize);

    /**
     * 统计用户的评价数量
     * @param userId 用户ID
     * @return 数量
     */
    int countByUserId(@Param("userId") Long userId);

    /**
     * 根据用户ID查询评价列表（支持座位号模糊、评分筛选）
     */
    List<SeatReview> selectByUserIdWithFilter(@Param("userId") Long userId,
                                              @Param("seatNumber") String seatNumber,
                                              @Param("rating") Integer rating,
                                              @Param("offset") Integer offset,
                                              @Param("pageSize") Integer pageSize);

    /**
     * 统计用户的评价数量（支持座位号模糊、评分筛选）
     */
    int countByUserIdWithFilter(@Param("userId") Long userId,
                                @Param("seatNumber") String seatNumber,
                                @Param("rating") Integer rating);

    /**
     * 检查用户是否已评价该座位（针对特定预约）
     * @param userId 用户ID
     * @param seatId 座位ID
     * @param recordId 预约记录ID（可为null）
     * @return 评价信息
     */
    SeatReview selectByUserSeatRecord(@Param("userId") Long userId,
                                       @Param("seatId") Long seatId,
                                       @Param("recordId") Long recordId);

    /**
     * 插入评价
     * @param review 评价信息
     * @return 影响行数
     */
    int insert(SeatReview review);

    /**
     * 更新评价
     * @param review 评价信息
     * @return 影响行数
     */
    int update(SeatReview review);

    /**
     * 根据评价ID删除
     * @param reviewId 评价ID
     * @return 影响行数
     */
    int deleteById(@Param("reviewId") Long reviewId);

    /**
     * 统计座位评价情况
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 统计结果
     */
    List<java.util.Map<String, Object>> getSeatReviewStatistics(@Param("startDate") String startDate,
                                                                  @Param("endDate") String endDate);

    /**
     * 管理员查询评价列表（支持条件筛选）
     * @param seatId 座位ID（可选）
     * @param rating 评分（可选）
     * @param offset 偏移量
     * @param pageSize 每页数量
     * @return 评价列表
     */
    List<SeatReview> selectReviewList(@Param("seatId") Long seatId,
                                       @Param("rating") Integer rating,
                                       @Param("offset") Integer offset,
                                       @Param("pageSize") Integer pageSize);

    /**
     * 统计评价列表数量（管理员用）
     * @param seatId 座位ID（可选）
     * @param rating 评分（可选）
     * @return 数量
     */
    int countReviewList(@Param("seatId") Long seatId,
                        @Param("rating") Integer rating);
}


