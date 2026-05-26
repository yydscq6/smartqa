package com.smartqa.controller;

import com.smartqa.common.Result;
import com.smartqa.dto.SystemConfigDTO;
import com.smartqa.service.SystemConfigService;
import com.smartqa.vo.SystemConfigVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * System Configuration Controller
 */
@RestController
@RequestMapping("/config")
@RequiredArgsConstructor
public class SystemConfigController {

    private final SystemConfigService systemConfigService;

    /**
     * Set config value (create or update)
     */
    @PostMapping
    public Result<SystemConfigVO> setConfig(@Valid @RequestBody SystemConfigDTO dto) {
        SystemConfigVO vo = systemConfigService.setConfig(dto);
        return Result.success(vo);
    }

    /**
     * Get config value by key
     */
    @GetMapping("/{key}")
    public Result<SystemConfigVO> getConfig(@PathVariable("key") String key) {
        SystemConfigVO vo = systemConfigService.getConfig(key);
        return Result.success(vo);
    }

    /**
     * List configs by group
     */
    @GetMapping
    public Result<List<SystemConfigVO>> listConfigs(
            @RequestParam(value = "group", required = false) String group) {
        List<SystemConfigVO> list = systemConfigService.listConfigs(group);
        return Result.success(list);
    }

    /**
     * Delete config by key
     */
    @DeleteMapping("/{key}")
    public Result<Void> deleteConfig(@PathVariable("key") String key) {
        systemConfigService.deleteConfig(key);
        return Result.success();
    }

    /**
     * Batch update configs
     */
    @PostMapping("/batch")
    public Result<Void> batchUpdate(@RequestBody Map<String, String> configs) {
        systemConfigService.batchUpdateConfigs(configs);
        return Result.success();
    }
}