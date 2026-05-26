package com.smartqa.controller;

import com.smartqa.common.Result;
import com.smartqa.dto.ModelConfigDTO;
import com.smartqa.service.ModelConfigService;
import com.smartqa.vo.ModelConfigVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Model Configuration Controller
 */
@RestController
@RequestMapping("/models")
@RequiredArgsConstructor
public class ModelConfigController {

    private final ModelConfigService modelConfigService;

    /**
     * Add a new model configuration
     */
    @PostMapping
    public Result<ModelConfigVO> add(@Valid @RequestBody ModelConfigDTO dto) {
        ModelConfigVO vo = modelConfigService.addModel(dto);
        return Result.success(vo);
    }

    /**
     * Update model configuration
     */
    @PutMapping("/{id}")
    public Result<ModelConfigVO> update(
            @PathVariable("id") Long id,
            @Valid @RequestBody ModelConfigDTO dto) {
        ModelConfigVO vo = modelConfigService.updateModel(id, dto);
        return Result.success(vo);
    }

    /**
     * List all model configurations
     */
    @GetMapping
    public Result<List<ModelConfigVO>> list() {
        List<ModelConfigVO> list = modelConfigService.listModels();
        return Result.success(list);
    }

    /**
     * Get model by ID
     */
    @GetMapping("/{id}")
    public Result<ModelConfigVO> get(@PathVariable("id") Long id) {
        ModelConfigVO vo = modelConfigService.getModel(id);
        return Result.success(vo);
    }

    /**
     * Delete model configuration
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable("id") Long id) {
        modelConfigService.deleteModel(id);
        return Result.success();
    }

    /**
     * Set model as default
     */
    @PutMapping("/{id}/default")
    public Result<Void> setDefault(@PathVariable("id") Long id) {
        modelConfigService.setDefaultModel(id);
        return Result.success();
    }

    /**
     * Get default model
     */
    @GetMapping("/default")
    public Result<ModelConfigVO> getDefault() {
        ModelConfigVO vo = modelConfigService.getDefaultModel();
        return Result.success(vo);
    }
}