package com.miniwp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("wp_post")
public class Post {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String slug;

    private String summary;

    private String content;

    private String cover;

    private Long categoryId;

    private Long authorId;

    /** draft / publish */
    private String status;

    /** 1 置顶 0 普通 */
    private Integer isTop;

    private Integer viewCount;

    private Integer commentCount;

    private Date publishedAt;

    private Date createdAt;

    private Date updatedAt;
}
