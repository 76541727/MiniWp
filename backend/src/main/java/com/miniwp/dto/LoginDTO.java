package com.miniwp.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class LoginDTO {

    @NotBlank(message = "请输入用户名")
    private String userName;

    @NotBlank(message = "请输入密码")
    private String password;
}
