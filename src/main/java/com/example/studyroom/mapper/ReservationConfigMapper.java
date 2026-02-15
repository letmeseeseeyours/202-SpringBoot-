package com.example.studyroom.mapper;

import com.example.spring_seatreservation.Bean.ReservationConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 预约规则配置Mapper接口
 */
@Mapper
public interface ReservationConfigMapper {

    /**
     * 根据配置ID查询
     * @param configId 配置ID
     * @return 配置信息
     */
    ReservationConfig selectById(@Param("configId") Long configId);

    /**
     * 根据配置键查询
     * @param configKey 配置键
     * @return 配置信息
     */
    ReservationConfig selectByKey(@Param("configKey") String configKey);

    /**
     * 查询所有配置（可选是否启用）
     * @param isEnabled 是否启用（null表示查询全部）
     * @return 配置列表
     */
    List<ReservationConfig> selectAll(@Param("isEnabled") Integer isEnabled);

    /**
     * 插入配置
     * @param config 配置信息
     * @return 影响行数
     */
    int insert(ReservationConfig config);

    /**
     * 更新配置
     * @param config 配置信息
     * @return 影响行数
     */
    int update(ReservationConfig config);

    /**
     * 根据配置ID删除
     * @param configId 配置ID
     * @return 影响行数
     */
    int deleteById(@Param("configId") Long configId);
}




































































