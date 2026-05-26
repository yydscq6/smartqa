package com.smartqa.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ModelConfigVO {

    private Long id;
    private String modelName;
    private String displayName;
    private String baseUrl;
    private Integer maxTokens;
    private Double temperature;
    private Integer isDefault;
    private Integer status;
    private LocalDateTime createdAt;
}