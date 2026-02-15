package com.example.studyroom.mapper;

import com.example.spring_seatreservation.Bean.Seat;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 座位Mapper接口
 */
@Mapper
public interface SeatMapper {

    /**
     * 根据座位ID查询座位
     * @param seatId 座位ID
     * @return 座位信息
     */
    Seat selectById(@Param("seatId") Long seatId);

    /**
     * 根据区域查询座位列表
     * @param area 区域名称
     * @return 座位列表
     */
    List<Seat> selectByArea(@Param("area") String area);

    /**
     * 根据座位ID和区域查询座位
     * @param seatNumber 座位编号
     * @param area 区域名称
     * @return 座位信息
     */
    Seat selectBySeatNumberAndArea(@Param("seatNumber") String seatNumber, @Param("area") String area);

    /**
     * 查询所有座位
     * @return 座位列表
     */
    List<Seat> selectAll();

    /**
     * 插入座位
     * @param seat 座位信息
     * @return 影响行数
     */
    int insert(Seat seat);

    /**
     * 更新座位信息
     * @param seat 座位信息
     * @return 影响行数
     */
    int update(Seat seat);

    /**
     * 根据座位ID更新座位状态
     * @param seatId 座位ID
     * @param status 座位状态（0-空闲，1-已预约，2-维护中）
     * @return 影响行数
     */
    int updateStatus(@Param("seatId") Long seatId, @Param("status") Integer status);

    /**
     * 根据座位ID删除座位
     * @param seatId 座位ID
     * @return 影响行数
     */
    int deleteById(@Param("seatId") Long seatId);

    /**
     * 条件查询座位列表（分页）
     * @param area 区域名称（可选）
     * @param status 座位状态（可选）
     * @param seatType 座位类型（可选）
     * @param floor 楼层（可选）
     * @param offset 偏移量
     * @param pageSize 每页数量
     * @return 座位列表
     */
    List<Seat> selectSeatList(@Param("area") String area, 
                              @Param("status") Integer status, 
                              @Param("seatType") Integer seatType,
                              @Param("floor") Integer floor,
                              @Param("offset") Integer offset,
                              @Param("pageSize") Integer pageSize);

    /**
     * 统计符合条件的座位数量
     * @param area 区域名称（可选）
     * @param status 座位状态（可选）
     * @param seatType 座位类型（可选）
     * @param floor 楼层（可选）
     * @return 总数
     */
    int countSeatList(@Param("area") String area, 
                     @Param("status") Integer status, 
                     @Param("seatType") Integer seatType,
                     @Param("floor") Integer floor);

    /**
     * 高级筛选查询座位列表（支持时间段筛选可用座位）
     * @param area 区域名称（可选）
     * @param status 座位状态（可选）
     * @param seatType 座位类型（可选）
     * @param floor 楼层（可选）
     * @param keyword 关键字（座位编号或描述，可选）
     * @param startTime 预约开始时间（可选，用于筛选可用座位）
     * @param endTime 预约结束时间（可选，用于筛选可用座位）
     * @param offset 偏移量
     * @param pageSize 每页数量
     * @return 座位列表
     */
    List<Seat> selectAvailableSeats(
            @Param("area") String area,
            @Param("status") Integer status,
            @Param("seatType") Integer seatType,
            @Param("floor") Integer floor,
            @Param("keyword") String keyword,
            @Param("startTime") java.time.LocalDateTime startTime,
            @Param("endTime") java.time.LocalDateTime endTime,
            @Param("offset") Integer offset,
            @Param("pageSize") Integer pageSize);

    /**
     * 统计符合条件的座位数量（支持时间段筛选）
     * @param area 区域名称（可选）
     * @param status 座位状态（可选）
     * @param seatType 座位类型（可选）
     * @param floor 楼层（可选）
     * @param keyword 关键字（座位编号或描述，可选）
     * @param startTime 预约开始时间（可选，用于筛选可用座位）
     * @param endTime 预约结束时间（可选，用于筛选可用座位）
     * @return 总数
     */
    int countAvailableSeats(
            @Param("area") String area,
            @Param("status") Integer status,
            @Param("seatType") Integer seatType,
            @Param("floor") Integer floor,
            @Param("keyword") String keyword,
            @Param("startTime") java.time.LocalDateTime startTime,
            @Param("endTime") java.time.LocalDateTime endTime);

    /**
     * 统计座位总数
     */
    @org.apache.ibatis.annotations.Select("SELECT COUNT(*) FROM seat")
    int countAll();
}

