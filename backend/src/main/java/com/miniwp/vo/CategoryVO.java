package com.miniwp.vo;

import lombok.Data;

@Data
public class CategoryVO {

    private Long id;

    private String name;

    private String slug;

    private String description;

    private Long parentId;

    private Integer sort;

    /** 该分类下已发布文章数 */
    private Integer postCount;
}
