package com.miniwp.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
public class TagDTO {

    @NotBlank(message = "标签名不能为空")
    @Size(max = 50, message = "标签名不超过 50 字")
    private String name;

    @Size(max = 80, message = "别名不超过 80 字")
    private String slug;
}
