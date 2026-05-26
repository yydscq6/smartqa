package com.smartqa.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class KnowledgeBaseDTO {

    @NotBlank(message = "knowledge base name is required")
    @Size(max = 100, message = "name must be within 100 characters")
    private String name;

    @Size(max = 500, message = "description must be within 500 characters")
    private String description;
}
