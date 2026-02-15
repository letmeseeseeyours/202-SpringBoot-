package com.example.studyroom.service;

import com.example.spring_seatreservation.Bean.R;
import com.example.spring_seatreservation.Bean.dto.ReservationConfigDTO;

/**
 * 预约规则配置服务接口
 */
public interface ReservationConfigService {

    /**
     * 获取所有配置列表
     * @param isEnabled 是否启用（可选，null表示查询全部）
     * @return 配置列表
     */
    R getConfigList(Integer isEnabled);

    /**
     * 根据配置键获取配置值
     * @param configKey 配置键
     * @return 配置信息
     */
    R getConfigByKey(String configKey);

    /**
     * 添加配置
     * @param configDTO 配置信息
     * @return 操作结果
     */
    R addConfig(ReservationConfigDTO configDTO);

    /**
     * 更新配置
     * @param configDTO 配置信息
     * @return 操作结果
     */
    R updateConfig(ReservationConfigDTO configDTO);

    /**
     * 删除配置
     * @param configId 配置ID
     * @return 操作结果
     */
    R deleteConfig(Long configId);

    /**
     * 获取配置值（字符串类型）
     * @param configKey 配置键
     * @param defaultValue 默认值
     * @return 配置值
     */
    String getStringValue(String configKey, String defaultValue);

    /**
     * 获取配置值（整数类型）
     * @param configKey 配置键
     * @param defaultValue 默认值
     * @return 配置值
     */
    Integer getIntegerValue(String configKey, Integer defaultValue);

    /**
     * 获取配置值（布尔类型）
     * @param configKey 配置键
     * @param defaultValue 默认值
     * @return 配置值
     */
    Boolean getBooleanValue(String configKey, Boolean defaultValue);

    /**
     * 根据配置键更新配置值（用于管理端简化接口）
     * @param configKey 配置键
     * @param value 新的配置值
     * @return 操作结果
     */
    R updateConfigValueByKey(String configKey, String value);
}




































































