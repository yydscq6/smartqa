package com.smartqa.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartqa.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * System Configuration Entity
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("system_config")
public class SystemConfig extends BaseEntity {

    private Long userId;

    /** Config key */
    private String configKey;

    /** Config value */
    private String configValue;

    /** Config type: string/number/boolean/json */
    private String configType;

    /** Description */
    private String description;

    /** Group: general/ai/chat/ui */
    private String configGroup;
}