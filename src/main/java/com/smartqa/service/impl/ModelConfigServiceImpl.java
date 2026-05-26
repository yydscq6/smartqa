package com.smartqa.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.smartqa.common.BusinessException;
import com.smartqa.common.ErrorCode;
import com.smartqa.dto.ModelConfigDTO;
import com.smartqa.entity.AiModelConfig;
import com.smartqa.mapper.AiModelConfigMapper;
import com.smartqa.service.ModelConfigService;
import com.smartqa.vo.ModelConfigVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Model Configuration Service Implementation
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ModelConfigServiceImpl implements ModelConfigService {

    private final AiModelConfigMapper modelConfigMapper;

    @Override
    @Transactional
    public ModelConfigVO addModel(ModelConfigDTO dto) {
        Long userId = StpUtil.getLoginIdAsLong();

        // Check duplicate model name for user
        Long count = modelConfigMapper.selectCount(
                new LambdaQueryWrapper<AiModelConfig>()
                        .eq(AiModelConfig::getUserId, userId)
                        .eq(AiModelConfig::getModelName, dto.getModelName())
        );
        if (count > 0) {
            throw new BusinessException(ErrorCode.MODEL_NAME_DUPLICATE);
        }

        AiModelConfig config = new AiModelConfig();
        config.setUserId(userId);
        config.setModelName(dto.getModelName());
        config.setBaseUrl(dto.getBaseUrl());
        config.setApiKey(dto.getApiKey());
        config.setDisplayName(dto.getDisplayName() != null ? dto.getDisplayName() : dto.getModelName());
        config.setMaxTokens(dto.getMaxTokens());
        config.setTemperature(dto.getTemperature());
        config.setIsDefault(dto.getIsDefault());
        config.setStatus(1);
        modelConfigMapper.insert(config);

        // If set as default, unset others
        if (dto.getIsDefault() != null && dto.getIsDefault() == 1) {
            unsetOtherDefaults(userId, config.getId());
        }

        log.info("Added model config: {} for user: {}", config.getModelName(), userId);
        return toVO(config);
    }

    @Override
    @Transactional
    public ModelConfigVO updateModel(Long id, ModelConfigDTO dto) {
        Long userId = StpUtil.getLoginIdAsLong();

        AiModelConfig config = modelConfigMapper.selectById(id);
        if (config == null || !config.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.MODEL_NOT_FOUND);
        }

        config.setModelName(dto.getModelName());
        config.setBaseUrl(dto.getBaseUrl());
        config.setApiKey(dto.getApiKey());
        config.setDisplayName(dto.getDisplayName());
        config.setMaxTokens(dto.getMaxTokens());
        config.setTemperature(dto.getTemperature());
        config.setIsDefault(dto.getIsDefault());
        modelConfigMapper.updateById(config);

        // If set as default, unset others
        if (dto.getIsDefault() != null && dto.getIsDefault() == 1) {
            unsetOtherDefaults(userId, id);
        }

        log.info("Updated model config: {}", id);
        return toVO(config);
    }

    @Override
    public List<ModelConfigVO> listModels() {
        Long userId = StpUtil.getLoginIdAsLong();

        List<AiModelConfig> configs = modelConfigMapper.selectList(
                new LambdaQueryWrapper<AiModelConfig>()
                        .eq(AiModelConfig::getUserId, userId)
                        .eq(AiModelConfig::getStatus, 1)
                        .orderByDesc(AiModelConfig::getIsDefault)
                        .orderByAsc(AiModelConfig::getCreatedAt)
        );

        return configs.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public ModelConfigVO getModel(Long id) {
        Long userId = StpUtil.getLoginIdAsLong();

        AiModelConfig config = modelConfigMapper.selectById(id);
        if (config == null || !config.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.MODEL_NOT_FOUND);
        }

        return toVO(config);
    }

    @Override
    @Transactional
    public void deleteModel(Long id) {
        Long userId = StpUtil.getLoginIdAsLong();

        AiModelConfig config = modelConfigMapper.selectById(id);
        if (config == null || !config.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.MODEL_NOT_FOUND);
        }

        modelConfigMapper.deleteById(id);
        log.info("Deleted model config: {}", id);
    }

    @Override
    @Transactional
    public void setDefaultModel(Long id) {
        Long userId = StpUtil.getLoginIdAsLong();

        AiModelConfig config = modelConfigMapper.selectById(id);
        if (config == null || !config.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.MODEL_NOT_FOUND);
        }

        // Set this as default
        config.setIsDefault(1);
        modelConfigMapper.updateById(config);

        // Unset others
        unsetOtherDefaults(userId, id);

        log.info("Set default model: {}", id);
    }

    @Override
    public ModelConfigVO getDefaultModel() {
        Long userId = StpUtil.getLoginIdAsLong();

        AiModelConfig config = modelConfigMapper.selectOne(
                new LambdaQueryWrapper<AiModelConfig>()
                        .eq(AiModelConfig::getUserId, userId)
                        .eq(AiModelConfig::getIsDefault, 1)
                        .eq(AiModelConfig::getStatus, 1)
        );

        if (config == null) {
            // Return first available model or null
            config = modelConfigMapper.selectOne(
                    new LambdaQueryWrapper<AiModelConfig>()
                            .eq(AiModelConfig::getUserId, userId)
                            .eq(AiModelConfig::getStatus, 1)
                            .last("LIMIT 1")
            );
        }

        return config != null ? toVO(config) : null;
    }

    @Override
    public ModelConfigVO getModelForChat(String modelName) {
        Long userId = StpUtil.getLoginIdAsLong();

        if (modelName == null || modelName.isEmpty()) {
            return getDefaultModel();
        }

        AiModelConfig config = modelConfigMapper.selectOne(
                new LambdaQueryWrapper<AiModelConfig>()
                        .eq(AiModelConfig::getUserId, userId)
                        .eq(AiModelConfig::getModelName, modelName)
                        .eq(AiModelConfig::getStatus, 1)
        );

        if (config == null) {
            throw new BusinessException(ErrorCode.MODEL_NOT_FOUND);
        }

        return toVO(config);
    }

    private void unsetOtherDefaults(Long userId, Long excludeId) {
        modelConfigMapper.update(null,
                new LambdaUpdateWrapper<AiModelConfig>()
                        .eq(AiModelConfig::getUserId, userId)
                        .ne(AiModelConfig::getId, excludeId)
                        .set(AiModelConfig::getIsDefault, 0)
        );
    }

    private ModelConfigVO toVO(AiModelConfig entity) {
        ModelConfigVO vo = new ModelConfigVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}