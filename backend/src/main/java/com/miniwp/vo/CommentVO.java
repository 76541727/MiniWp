package com.miniwp.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Data
public class CommentVO {

    private Long id;

    private Long postId;

    private Long parentId;

    private String author;

    private String email;

    private String content;

    /** pending / approved / rejected */
    private String status;

    private String postTitle;

    private Date createdAt;

    private List<CommentVO> children = new ArrayList<>();
}
