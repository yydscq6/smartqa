package com.smartqa.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PromptTemplateVO {

    private Long id;
    private String name;
    private String content;
    private String category;
    private String description;
    private Long useCount;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}