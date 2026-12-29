package com.miniwp.dto;

import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Data
public class CommentSubmitDTO {

    @NotNull(message = "文章 ID 不能为空")
    private Long postId;

    private Long parentId;

    @NotBlank(message = "请填写昵称")
    @Size(max = 30, message = "昵称不超过 30 字")
    private String author;

    @Email(message = "邮箱格式不正确")
    @Size(max = 100, message = "邮箱不超过 100 字")
    private String email;

    @NotBlank(message = "评论内容不能为空")
    @Size(max = 500, message = "评论内容不超过 500 字")
    private String content;
}
