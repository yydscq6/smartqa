package com.smartqa.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartqa.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * AI Model Configuration Entity
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ai_model_config")
public class AiModelConfig extends BaseEntity {

    private Long userId;

    /** Model name (e.g., MiMo-v2.5-pro, deepseek-chat) */
    private String modelName;

    /** API base URL */
    private String baseUrl;

    /** API key (encrypted) */
    private String apiKey;

    /** Model display name */
    private String displayName;

    /** Max tokens */
    private Integer maxTokens;

    /** Temperature */
    private Double temperature;

    /** Is default model */
    private Integer isDefault;

    /** Status: 0=disabled 1=active */
    private Integer status;
}