package com.miniwp.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
public class MenuDTO {

    @NotBlank(message = "菜单名称不能为空")
    @Size(max = 50, message = "菜单名称不超过 50 字")
    private String title;

    @NotBlank(message = "跳转地址不能为空")
    @Size(max = 255, message = "跳转地址过长")
    private String url;

    private String target;

    private Integer sort;

    private Integer status;
}
