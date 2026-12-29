package com.miniwp.vo;

import lombok.Data;

import java.util.List;

/**
 * 字段名对齐 soybean-admin 的 Api.Auth.UserInfo。
 */
@Data
public class UserInfoVO {

    private String userId;

    private String userName;

    private String nickname;

    private String role;

    private List<String> roles;

    private List<String> buttons;
}
