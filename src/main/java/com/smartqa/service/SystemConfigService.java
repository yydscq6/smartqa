package com.smartqa.service;

import com.smartqa.dto.SystemConfigDTO;
import com.smartqa.vo.SystemConfigVO;

import java.util.List;
import java.util.Map;

/**
 * System Configuration Service
 */
public interface SystemConfigService {

    /**
     * Set config value (create or update)
     */
    SystemConfigVO setConfig(SystemConfigDTO dto);

    /**
     * Get config value by key
     */
    SystemConfigVO getConfig(String key);

    /**
     * Get config value as string
     */
    String getConfigValue(String key, String defaultValue);

    /**
     * Get config value as integer
     */
    Integer getIntConfig(String key, Integer defaultValue);

    /**
     * Get config value as boolean
     */
    Boolean getBoolConfig(String key, Boolean defaultValue);

    /**
     * List configs by group
     */
    List<SystemConfigVO> listConfigs(String group);

    /**
     * Delete config by key
     */
    void deleteConfig(String key);

    /**
     * Batch update configs
     */
    void batchUpdateConfigs(Map<String, String> configs);
}