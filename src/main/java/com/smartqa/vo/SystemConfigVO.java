package com.smartqa.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SystemConfigVO {

    private Long id;
    private String configKey;
    private String configValue;
    private String configType;
    private String description;
    private String configGroup;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}