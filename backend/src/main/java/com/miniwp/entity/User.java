package com.miniwp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.util.Date;

@Data
@TableName("wp_user")
public class User {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;

    /** 只存 BCrypt 哈希，永不序列化给前端 */
    @JsonIgnore
    private String password;

    private String nickname;

    private String email;

    private String avatar;

    /** ADMIN / EDITOR / AUTHOR */
    private String role;

    /** 1 启用 0 禁用 */
    private Integer status;

    private Date lastLoginAt;

    private Date createdAt;

    private Date updatedAt;
}
