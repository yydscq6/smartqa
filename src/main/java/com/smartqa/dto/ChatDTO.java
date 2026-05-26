package com.smartqa.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChatDTO {

    /** Conversation ID (null = create new conversation) */
    private Long conversationId;

    @NotBlank(message = "message is required")
    private String message;

    /** Model name (optional, defaults to deepseek-chat) */
    private String model;
}
