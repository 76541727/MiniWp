package com.miniwp.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
public class CategoryDTO {

    @NotBlank(message = "分类名不能为空")
    @Size(max = 50, message = "分类名不超过 50 字")
    private String name;

    @Size(max = 80, message = "别名不超过 80 字")
    private String slug;

    @Size(max = 255, message = "描述不超过 255 字")
    private String description;

    private Long parentId;

    private Integer sort;
}
