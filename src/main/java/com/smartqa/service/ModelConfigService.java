package com.smartqa.service;

import com.smartqa.dto.ModelConfigDTO;
import com.smartqa.vo.ModelConfigVO;

import java.util.List;

/**
 * Model Configuration Service
 */
public interface ModelConfigService {

    /**
     * Add a new model configuration
     */
    ModelConfigVO addModel(ModelConfigDTO dto);

    /**
     * Update model configuration
     */
    ModelConfigVO updateModel(Long id, ModelConfigDTO dto);

    /**
     * List all model configurations for user
     */
    List<ModelConfigVO> listModels();

    /**
     * Get model by ID
     */
    ModelConfigVO getModel(Long id);

    /**
     * Delete model configuration
     */
    void deleteModel(Long id);

    /**
     * Set default model
     */
    void setDefaultModel(Long id);

    /**
     * Get default model for user
     */
    ModelConfigVO getDefaultModel();

    /**
     * Get model configuration for chat
     */
    ModelConfigVO getModelForChat(String modelName);
}