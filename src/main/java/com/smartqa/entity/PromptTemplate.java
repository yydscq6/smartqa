package com.smartqa.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartqa.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Prompt Template Entity
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("prompt_template")
public class PromptTemplate extends BaseEntity {

    private Long userId;

    /** Template name */
    private String name;

    /** Template content with placeholders like {question}, {context} */
    private String content;

    /** Category: general/translate/code/creative/analysis */
    private String category;

    /** Description */
    private String description;

    /** Usage count */
    private Long useCount;

    /** Status: 0=disabled 1=active */
    private Integer status;
}