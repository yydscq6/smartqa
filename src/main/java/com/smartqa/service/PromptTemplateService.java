package com.smartqa.service;

import com.smartqa.dto.PromptTemplateDTO;
import com.smartqa.vo.PromptTemplateVO;

import java.util.List;

/**
 * Prompt Template Service
 */
public interface PromptTemplateService {

    /**
     * Create a prompt template
     */
    PromptTemplateVO createTemplate(PromptTemplateDTO dto);

    /**
     * Update a prompt template
     */
    PromptTemplateVO updateTemplate(Long id, PromptTemplateDTO dto);

    /**
     * List templates for current user
     */
    List<PromptTemplateVO> listTemplates(String category);

    /**
     * Get template by ID
     */
    PromptTemplateVO getTemplate(Long id);

    /**
     * Delete a template
     */
    void deleteTemplate(Long id);

    /**
     * Apply template: replace placeholders with values
     */
    String applyTemplate(Long templateId, java.util.Map<String, String> variables);

    /**
     * Increment usage count
     */
    void incrementUseCount(Long templateId);
}