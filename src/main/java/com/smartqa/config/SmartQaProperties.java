package com.smartqa.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "smartqa.ai")
public class SmartQaProperties {

    /** Max history messages to send to AI for context */
    private int maxHistoryMessages = 20;

    /** System prompt for AI */
    private String systemPrompt = "You are SmartQA, a helpful AI assistant.";

    /** Fallback model names (comma-separated) */
    private String fallbackModels = "";
}
