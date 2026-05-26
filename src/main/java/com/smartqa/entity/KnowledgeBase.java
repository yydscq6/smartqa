package com.smartqa.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartqa.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Knowledge Base Entity
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("knowledge_base")
public class KnowledgeBase extends BaseEntity {

    private Long userId;

    /** Knowledge base name */
    private String name;

    /** Description */
    private String description;

    /** Document count */
    private Integer docCount;

    /** Status: 0=disabled 1=active */
    private Integer status;
}
