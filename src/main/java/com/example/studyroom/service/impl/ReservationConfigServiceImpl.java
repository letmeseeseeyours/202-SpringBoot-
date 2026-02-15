package com.example.studyroom.service.impl;

import com.example.spring_seatreservation.Bean.R;
import com.example.spring_seatreservation.Bean.ReservationConfig;
import com.example.spring_seatreservation.Bean.dto.ReservationConfigDTO;
import com.example.spring_seatreservation.exception.BusinessException;
import com.example.studyroom.mapper.ReservationConfigMapper;
import com.example.studyroom.service.ReservationConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 预约规则配置服务实现类
 */
@Service
public class ReservationConfigServiceImpl implements ReservationConfigService {

    @Autowired
    private ReservationConfigMapper configMapper;

    @Override
    public R getConfigList(Integer isEnabled) {
        List<ReservationConfig> configs = configMapper.selectAll(isEnabled);
        return R.ok().data("list", configs).msg("查询成功");
    }

    @Override
    public R getConfigByKey(String configKey) {
        if (!StringUtils.hasText(configKey)) {
            throw new BusinessException(400, "配置键不能为空");
        }
        ReservationConfig config = configMapper.selectByKey(configKey);
        if (config == null) {
            return R.error().code(404).msg("配置不存在");
        }
        return R.ok().data("config", config).msg("查询成功");
    }

    @Override
    @Transactional
    public R addConfig(ReservationConfigDTO configDTO) {
        // 参数校验
        if (!StringUtils.hasText(configDTO.getConfigKey())) {
            throw new BusinessException(400, "配置键不能为空");
        }
        if (!StringUtils.hasText(configDTO.getConfigValue())) {
            throw new BusinessException(400, "配置值不能为空");
        }
        if (!StringUtils.hasText(configDTO.getConfigName())) {
            throw new BusinessException(400, "配置名称不能为空");
        }
        if (!StringUtils.hasText(configDTO.getConfigType())) {
            throw new BusinessException(400, "配置类型不能为空");
        }
        if (configDTO.getIsEnabled() == null) {
            throw new BusinessException(400, "是否启用不能为空");
        }

        // 检查配置键是否已存在
        ReservationConfig existing = configMapper.selectByKey(configDTO.getConfigKey());
        if (existing != null) {
            throw new BusinessException(400, "配置键已存在");
        }

        // 转换为实体类
        ReservationConfig config = new ReservationConfig();
        config.setConfigKey(configDTO.getConfigKey());
        config.setConfigValue(configDTO.getConfigValue());
        config.setConfigName(configDTO.getConfigName());
        config.setConfigType(configDTO.getConfigType());
        config.setIsEnabled(configDTO.getIsEnabled());
        config.setRemark(configDTO.getRemark());
        config.setCreateTime(LocalDateTime.now());
        config.setUpdateTime(LocalDateTime.now());

        // 插入数据库
        int result = configMapper.insert(config);
        if (result > 0) {
            return R.ok().data("config", config).msg("添加成功");
        } else {
            throw new BusinessException(500, "添加失败");
        }
    }

    @Override
    @Transactional
    public R updateConfig(ReservationConfigDTO configDTO) {
        // 参数校验
        if (configDTO.getConfigId() == null) {
            throw new BusinessException(400, "配置ID不能为空");
        }

        // 查询原配置
        ReservationConfig existing = configMapper.selectById(configDTO.getConfigId());
        if (existing == null) {
            throw new BusinessException(404, "配置不存在");
        }

        // 如果修改了配置键，检查新键是否已存在
        if (StringUtils.hasText(configDTO.getConfigKey()) 
            && !configDTO.getConfigKey().equals(existing.getConfigKey())) {
            ReservationConfig duplicate = configMapper.selectByKey(configDTO.getConfigKey());
            if (duplicate != null && !duplicate.getConfigId().equals(configDTO.getConfigId())) {
                throw new BusinessException(400, "配置键已存在");
            }
        }

        // 更新配置
        if (StringUtils.hasText(configDTO.getConfigKey())) {
            existing.setConfigKey(configDTO.getConfigKey());
        }
        if (StringUtils.hasText(configDTO.getConfigValue())) {
            existing.setConfigValue(configDTO.getConfigValue());
        }
        if (StringUtils.hasText(configDTO.getConfigName())) {
            existing.setConfigName(configDTO.getConfigName());
        }
        if (StringUtils.hasText(configDTO.getConfigType())) {
            existing.setConfigType(configDTO.getConfigType());
        }
        if (configDTO.getIsEnabled() != null) {
            existing.setIsEnabled(configDTO.getIsEnabled());
        }
        if (configDTO.getRemark() != null) {
            existing.setRemark(configDTO.getRemark());
        }
        existing.setUpdateTime(LocalDateTime.now());

        // 更新数据库
        int result = configMapper.update(existing);
        if (result > 0) {
            return R.ok().data("config", existing).msg("更新成功");
        } else {
            throw new BusinessException(500, "更新失败");
        }
    }

    @Override
    @Transactional
    public R deleteConfig(Long configId) {
        if (configId == null) {
            throw new BusinessException(400, "配置ID不能为空");
        }

        // 检查配置是否存在
        ReservationConfig config = configMapper.selectById(configId);
        if (config == null) {
            throw new BusinessException(404, "配置不存在");
        }

        // 删除配置
        int result = configMapper.deleteById(configId);
        if (result > 0) {
            return R.ok().msg("删除成功");
        } else {
            throw new BusinessException(500, "删除失败");
        }
    }

    @Override
    public String getStringValue(String configKey, String defaultValue) {
        ReservationConfig config = configMapper.selectByKey(configKey);
        if (config == null || !StringUtils.hasText(config.getConfigValue())) {
            return defaultValue;
        }
        return config.getConfigValue();
    }

    @Override
    public Integer getIntegerValue(String configKey, Integer defaultValue) {
        ReservationConfig config = configMapper.selectByKey(configKey);
        if (config == null || !StringUtils.hasText(config.getConfigValue())) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(config.getConfigValue());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    @Override
    public Boolean getBooleanValue(String configKey, Boolean defaultValue) {
        ReservationConfig config = configMapper.selectByKey(configKey);
        if (config == null || !StringUtils.hasText(config.getConfigValue())) {
            return defaultValue;
        }
        String value = config.getConfigValue().trim().toLowerCase();
        if ("true".equals(value) || "1".equals(value) || "yes".equals(value)) {
            return true;
        } else if ("false".equals(value) || "0".equals(value) || "no".equals(value)) {
            return false;
        } else {
            return defaultValue;
        }
    }

    /**
     * 根据配置键更新配置值（用于管理端简化接口）
     */
    @Override
    @Transactional
    public R updateConfigValueByKey(String configKey, String value) {
        if (!StringUtils.hasText(configKey)) {
            throw new BusinessException(400, "配置键不能为空");
        }
        if (!StringUtils.hasText(value)) {
            throw new BusinessException(400, "配置值不能为空");
        }

        ReservationConfig existing = configMapper.selectByKey(configKey);
        if (existing == null) {
            throw new BusinessException(404, "配置不存在");
        }

        existing.setConfigValue(value);
        existing.setUpdateTime(LocalDateTime.now());

        int result = configMapper.update(existing);
        if (result > 0) {
            return R.ok().msg("更新成功");
        } else {
            throw new BusinessException(500, "更新失败");
        }
    }
}
