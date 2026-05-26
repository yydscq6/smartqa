package com.smartqa.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PromptTemplateDTO {

    @NotBlank(message = "template name is required")
    @Size(max = 100, message = "name must be within 100 characters")
    private String name;

    @NotBlank(message = "template content is required")
    @Size(max = 5000, message = "content must be within 5000 characters")
    private String content;

    @Size(max = 50, message = "category must be within 50 characters")
    private String category = "general";

    @Size(max = 500, message = "description must be within 500 characters")
    private String description;
}