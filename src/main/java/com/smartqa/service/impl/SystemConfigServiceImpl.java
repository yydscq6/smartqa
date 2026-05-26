package com.smartqa.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartqa.dto.SystemConfigDTO;
import com.smartqa.entity.SystemConfig;
import com.smartqa.mapper.SystemConfigMapper;
import com.smartqa.service.SystemConfigService;
import com.smartqa.vo.SystemConfigVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * System Configuration Service Implementation
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SystemConfigServiceImpl implements SystemConfigService {

    private final SystemConfigMapper systemConfigMapper;

    @Override
    @Transactional
    public SystemConfigVO setConfig(SystemConfigDTO dto) {
        Long userId = StpUtil.getLoginIdAsLong();

        // Check if config exists
        SystemConfig existing = systemConfigMapper.selectOne(
                new LambdaQueryWrapper<SystemConfig>()
                        .eq(SystemConfig::getUserId, userId)
                        .eq(SystemConfig::getConfigKey, dto.getConfigKey())
        );

        if (existing != null) {
            // Update existing
            existing.setConfigValue(dto.getConfigValue());
            existing.setConfigType(dto.getConfigType());
            existing.setDescription(dto.getDescription());
            existing.setConfigGroup(dto.getConfigGroup());
            systemConfigMapper.updateById(existing);
            log.info("Updated config: {} for user: {}", dto.getConfigKey(), userId);
            return toVO(existing);
        } else {
            // Create new
            SystemConfig config = new SystemConfig();
            config.setUserId(userId);
            config.setConfigKey(dto.getConfigKey());
            config.setConfigValue(dto.getConfigValue());
            config.setConfigType(dto.getConfigType());
            config.setDescription(dto.getDescription());
            config.setConfigGroup(dto.getConfigGroup());
            systemConfigMapper.insert(config);
            log.info("Created config: {} for user: {}", dto.getConfigKey(), userId);
            return toVO(config);
        }
    }

    @Override
    public SystemConfigVO getConfig(String key) {
        Long userId = StpUtil.getLoginIdAsLong();

        SystemConfig config = systemConfigMapper.selectOne(
                new LambdaQueryWrapper<SystemConfig>()
                        .eq(SystemConfig::getUserId, userId)
                        .eq(SystemConfig::getConfigKey, key)
        );

        return config != null ? toVO(config) : null;
    }

    @Override
    public String getConfigValue(String key, String defaultValue) {
        SystemConfigVO config = getConfig(key);
        return config != null ? config.getConfigValue() : defaultValue;
    }

    @Override
    public Integer getIntConfig(String key, Integer defaultValue) {
        String value = getConfigValue(key, null);
        if (value == null) return defaultValue;
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    @Override
    public Boolean getBoolConfig(String key, Boolean defaultValue) {
        String value = getConfigValue(key, null);
        if (value == null) return defaultValue;
        return Boolean.parseBoolean(value);
    }

    @Override
    public List<SystemConfigVO> listConfigs(String group) {
        Long userId = StpUtil.getLoginIdAsLong();

        LambdaQueryWrapper<SystemConfig> wrapper = new LambdaQueryWrapper<SystemConfig>()
                .eq(SystemConfig::getUserId, userId);

        if (group != null && !group.isEmpty()) {
            wrapper.eq(SystemConfig::getConfigGroup, group);
        }

        wrapper.orderByAsc(SystemConfig::getConfigGroup, SystemConfig::getConfigKey);

        List<SystemConfig> configs = systemConfigMapper.selectList(wrapper);
        return configs.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteConfig(String key) {
        Long userId = StpUtil.getLoginIdAsLong();

        systemConfigMapper.delete(
                new LambdaQueryWrapper<SystemConfig>()
                        .eq(SystemConfig::getUserId, userId)
                        .eq(SystemConfig::getConfigKey, key)
        );

        log.info("Deleted config: {} for user: {}", key, userId);
    }

    @Override
    @Transactional
    public void batchUpdateConfigs(Map<String, String> configs) {
        for (Map.Entry<String, String> entry : configs.entrySet()) {
            SystemConfigDTO dto = new SystemConfigDTO();
            dto.setConfigKey(entry.getKey());
            dto.setConfigValue(entry.getValue());
            setConfig(dto);
        }
        log.info("Batch updated {} configs", configs.size());
    }

    private SystemConfigVO toVO(SystemConfig entity) {
        SystemConfigVO vo = new SystemConfigVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}