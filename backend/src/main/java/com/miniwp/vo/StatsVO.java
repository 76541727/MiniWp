package com.miniwp.vo;

import com.miniwp.entity.Comment;
import com.miniwp.entity.Post;
import lombok.Data;

import java.util.List;

@Data
public class StatsVO {

    private Long postCount;

    private Long publishedCount;

    private Long draftCount;

    private Long commentCount;

    private Long pendingCommentCount;

    private Long mediaCount;

    private Long userCount;

    private Long totalViews;

    private List<Post> recentPosts;

    private List<Comment> recentComments;
}
