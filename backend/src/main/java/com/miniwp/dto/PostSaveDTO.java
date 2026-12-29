package com.miniwp.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.List;

@Data
public class PostSaveDTO {

    @NotBlank(message = "标题不能为空")
    @Size(max = 200, message = "标题不超过 200 字")
    private String title;

    @Size(max = 200, message = "别名不超过 200 字")
    private String slug;

    @Size(max = 500, message = "摘要不超过 500 字")
    private String summary;

    private String content;

    @Size(max = 255, message = "封面地址过长")
    private String cover;

    private Long categoryId;

    private List<Long> tagIds;

    /** draft / publish */
    private String status;

    private Integer isTop;
}
