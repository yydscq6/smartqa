package com.smartqa.controller;

import com.smartqa.common.Result;
import com.smartqa.dto.PromptTemplateDTO;
import com.smartqa.service.PromptTemplateService;
import com.smartqa.vo.PromptTemplateVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Prompt Template Controller
 */
@RestController
@RequestMapping("/templates")
@RequiredArgsConstructor
public class PromptTemplateController {

    private final PromptTemplateService promptTemplateService;

    /**
     * Create a prompt template
     */
    @PostMapping
    public Result<PromptTemplateVO> create(@Valid @RequestBody PromptTemplateDTO dto) {
        PromptTemplateVO vo = promptTemplateService.createTemplate(dto);
        return Result.success(vo);
    }

    /**
     * Update a prompt template
     */
    @PutMapping("/{id}")
    public Result<PromptTemplateVO> update(
            @PathVariable("id") Long id,
            @Valid @RequestBody PromptTemplateDTO dto) {
        PromptTemplateVO vo = promptTemplateService.updateTemplate(id, dto);
        return Result.success(vo);
    }

    /**
     * List templates (optionally filter by category)
     */
    @GetMapping
    public Result<List<PromptTemplateVO>> list(
            @RequestParam(value = "category", required = false) String category) {
        List<PromptTemplateVO> list = promptTemplateService.listTemplates(category);
        return Result.success(list);
    }

    /**
     * Get template by ID
     */
    @GetMapping("/{id}")
    public Result<PromptTemplateVO> get(@PathVariable("id") Long id) {
        PromptTemplateVO vo = promptTemplateService.getTemplate(id);
        return Result.success(vo);
    }

    /**
     * Delete a template
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable("id") Long id) {
        promptTemplateService.deleteTemplate(id);
        return Result.success();
    }

    /**
     * Apply template with variables
     */
    @PostMapping("/{id}/apply")
    public Result<String> apply(
            @PathVariable("id") Long id,
            @RequestBody Map<String, String> variables) {
        String content = promptTemplateService.applyTemplate(id, variables);
        promptTemplateService.incrementUseCount(id);
        return Result.success(content);
    }
}