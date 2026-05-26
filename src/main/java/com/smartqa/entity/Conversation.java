package com.smartqa.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartqa.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Conversation Entity
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("conversation")
public class Conversation extends BaseEntity {

    private Long userId;

    private String title;

    /** Model name: deepseek-chat / gpt-4o etc. */
    private String modelName;

    /** Associated knowledge base ID (nullable for normal chat) */
    private Long kbId;
}
