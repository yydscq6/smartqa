package com.smartqa.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SystemConfigDTO {

    @NotBlank(message = "config key is required")
    @Size(max = 100, message = "key must be within 100 characters")
    private String configKey;

    @NotBlank(message = "config value is required")
    @Size(max = 2000, message = "value must be within 2000 characters")
    private String configValue;

    @Size(max = 20, message = "type must be within 20 characters")
    private String configType = "string";

    @Size(max = 500, message = "description must be within 500 characters")
    private String description;

    @Size(max = 50, message = "group must be within 50 characters")
    private String configGroup = "general";
}