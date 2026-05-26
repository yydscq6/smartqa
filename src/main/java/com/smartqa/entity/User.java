package com.smartqa.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartqa.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * User Entity
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user")
public class User extends BaseEntity {

    private String username;

    private String password;

    private String nickname;

    private String email;

    private String avatar;

    /** Role: USER / VIP / ADMIN */
    private String role;

    /** Status: 0=disabled 1=normal */
    private Integer status;
}
