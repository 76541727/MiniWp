package com.miniwp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("wp_comment")
public class Comment {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long postId;

    private Long parentId;

    private String author;

    private String email;

    private String content;

    /** pending / approved / rejected */
    private String status;

    private String ip;

    private String userAgent;

    private Date createdAt;
}
