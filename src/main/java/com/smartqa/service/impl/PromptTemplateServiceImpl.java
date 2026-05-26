package com.smartqa.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartqa.common.BusinessException;
import com.smartqa.common.ErrorCode;
import com.smartqa.dto.PromptTemplateDTO;
import com.smartqa.entity.PromptTemplate;
import com.smartqa.mapper.PromptTemplateMapper;
import com.smartqa.service.PromptTemplateService;
import com.smartqa.vo.PromptTemplateVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Prompt Template Service Implementation
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PromptTemplateServiceImpl implements PromptTemplateService {

    private final PromptTemplateMapper promptTemplateMapper;

    @Override
    @Transactional
    public PromptTemplateVO createTemplate(PromptTemplateDTO dto) {
        Long userId = StpUtil.getLoginIdAsLong();

        // Check duplicate name for user
        Long count = promptTemplateMapper.selectCount(
                new LambdaQueryWrapper<PromptTemplate>()
                        .eq(PromptTemplate::getUserId, userId)
                        .eq(PromptTemplate::getName, dto.getName())
        );
        if (count > 0) {
            throw new BusinessException(ErrorCode.TEMPLATE_NAME_DUPLICATE);
        }

        PromptTemplate template = new PromptTemplate();
        template.setUserId(userId);
        template.setName(dto.getName());
        template.setContent(dto.getContent());
        template.setCategory(dto.getCategory());
        template.setDescription(dto.getDescription());
        template.setUseCount(0L);
        template.setStatus(1);
        promptTemplateMapper.insert(template);

        log.info("Created prompt template: {} for user: {}", template.getId(), userId);
        return toVO(template);
    }

    @Override
    @Transactional
    public PromptTemplateVO updateTemplate(Long id, PromptTemplateDTO dto) {
        Long userId = StpUtil.getLoginIdAsLong();

        PromptTemplate template = promptTemplateMapper.selectById(id);
        if (template == null || !template.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.TEMPLATE_NOT_FOUND);
        }

        // Check duplicate name (excluding current)
        Long count = promptTemplateMapper.selectCount(
                new LambdaQueryWrapper<PromptTemplate>()
                        .eq(PromptTemplate::getUserId, userId)
                        .eq(PromptTemplate::getName, dto.getName())
                        .ne(PromptTemplate::getId, id)
        );
        if (count > 0) {
            throw new BusinessException(ErrorCode.TEMPLATE_NAME_DUPLICATE);
        }

        template.setName(dto.getName());
        template.setContent(dto.getContent());
        template.setCategory(dto.getCategory());
        template.setDescription(dto.getDescription());
        promptTemplateMapper.updateById(template);

        log.info("Updated prompt template: {}", id);
        return toVO(template);
    }

    @Override
    public List<PromptTemplateVO> listTemplates(String category) {
        Long userId = StpUtil.getLoginIdAsLong();

        LambdaQueryWrapper<PromptTemplate> wrapper = new LambdaQueryWrapper<PromptTemplate>()
                .eq(PromptTemplate::getUserId, userId)
                .eq(PromptTemplate::getStatus, 1)
                .orderByDesc(PromptTemplate::getUseCount)
                .orderByDesc(PromptTemplate::getCreatedAt);

        if (category != null && !category.isEmpty()) {
            wrapper.eq(PromptTemplate::getCategory, category);
        }

        List<PromptTemplate> templates = promptTemplateMapper.selectList(wrapper);
        return templates.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public PromptTemplateVO getTemplate(Long id) {
        Long userId = StpUtil.getLoginIdAsLong();

        PromptTemplate template = promptTemplateMapper.selectById(id);
        if (template == null || !template.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.TEMPLATE_NOT_FOUND);
        }

        return toVO(template);
    }

    @Override
    @Transactional
    public void deleteTemplate(Long id) {
        Long userId = StpUtil.getLoginIdAsLong();

        PromptTemplate template = promptTemplateMapper.selectById(id);
        if (template == null || !template.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.TEMPLATE_NOT_FOUND);
        }

        promptTemplateMapper.deleteById(id);
        log.info("Deleted prompt template: {}", id);
    }

    @Override
    public String applyTemplate(Long templateId, Map<String, String> variables) {
        Long userId = StpUtil.getLoginIdAsLong();

        PromptTemplate template = promptTemplateMapper.selectById(templateId);
        if (template == null || !template.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.TEMPLATE_NOT_FOUND);
        }

        String content = template.getContent();
        for (Map.Entry<String, String> entry : variables.entrySet()) {
            String placeholder = "{" + entry.getKey() + "}";
            content = content.replace(placeholder, entry.getValue());
        }

        log.info("Applied template: {}, variables: {}", templateId, variables.keySet());
        return content;
    }

    @Override
    @Transactional
    public void incrementUseCount(Long templateId) {
        promptTemplateMapper.update(null,
                new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<PromptTemplate>()
                        .eq(PromptTemplate::getId, templateId)
                        .setSql("use_count = use_count + 1")
        );
    }

    private PromptTemplateVO toVO(PromptTemplate entity) {
        PromptTemplateVO vo = new PromptTemplateVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}