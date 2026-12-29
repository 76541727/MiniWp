package com.miniwp.vo;

import com.miniwp.entity.Tag;
import lombok.Data;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Data
public class PostVO {

    private Long id;

    private String title;

    private String slug;

    private String summary;

    private String content;

    private String cover;

    private Long categoryId;

    private String categoryName;

    private String categorySlug;

    private Long authorId;

    private String authorName;

    /** draft / publish */
    private String status;

    private Integer isTop;

    private Integer viewCount;

    private Integer commentCount;

    private Date publishedAt;

    private Date createdAt;

    private Date updatedAt;

    private List<Tag> tags = new ArrayList<>();
}
