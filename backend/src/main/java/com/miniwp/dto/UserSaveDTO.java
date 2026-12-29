package com.miniwp.dto;

import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
public class UserSaveDTO {

    @NotBlank(message = "登录名不能为空")
    @Size(min = 3, max = 50, message = "登录名 3~50 个字符")
    private String username;

    /** 新建必填；编辑时留空表示不修改密码 */
    @Size(min = 6, max = 50, message = "密码 6~50 位")
    private String password;

    @Size(max = 50, message = "昵称不超过 50 字")
    private String nickname;

    @Email(message = "邮箱格式不正确")
    @Size(max = 100, message = "邮箱不超过 100 字")
    private String email;

    /** ADMIN / EDITOR / AUTHOR */
    private String role;

    /** 1 启用 0 禁用 */
    private Integer status;
}
