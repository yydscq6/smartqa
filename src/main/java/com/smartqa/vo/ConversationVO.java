package com.smartqa.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ConversationVO {

    private Long id;
    private String title;
    private String modelName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
