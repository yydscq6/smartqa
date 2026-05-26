package com.smartqa.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ModelConfigDTO {

    @NotBlank(message = "model name is required")
    @Size(max = 50, message = "model name must be within 50 characters")
    private String modelName;

    @NotBlank(message = "base URL is required")
    @Size(max = 200, message = "base URL must be within 200 characters")
    private String baseUrl;

    @NotBlank(message = "API key is required")
    @Size(max = 200, message = "API key must be within 200 characters")
    private String apiKey;

    @Size(max = 100, message = "display name must be within 100 characters")
    private String displayName;

    private Integer maxTokens = 4096;

    private Double temperature = 0.7;

    private Integer isDefault = 0;
}