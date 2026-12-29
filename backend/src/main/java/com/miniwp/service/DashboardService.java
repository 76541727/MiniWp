package com.miniwp.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.miniwp.entity.Comment;
import com.miniwp.entity.Post;
import com.miniwp.mapper.CommentMapper;
import com.miniwp.mapper.MediaMapper;
import com.miniwp.mapper.PostMapper;
import com.miniwp.mapper.UserMapper;
import com.miniwp.vo.StatsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class DashboardService {

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private MediaMapper mediaMapper;

    @Autowired
    private UserMapper userMapper;

    public StatsVO stats() {
        StatsVO vo = new StatsVO();
        List<Post> posts = postMapper.selectList(new QueryWrapper<Post>().orderByDesc("created_at"));
        long published = 0;
        long views = 0;
        for (Post post : posts) {
            if ("publish".equals(post.getStatus())) {
                published++;
            }
            views += post.getViewCount() == null ? 0 : post.getViewCount();
        }
        vo.setPostCount((long) posts.size());
        vo.setPublishedCount(published);
        vo.setDraftCount(posts.size() - published);
        vo.setTotalViews(views);
        vo.setCommentCount(count(commentMapper.selectCount(null)));
        vo.setPendingCommentCount(count(commentMapper.selectCount(new QueryWrapper<Comment>().eq("status", "pending"))));
        vo.setMediaCount(count(mediaMapper.selectCount(null)));
        vo.setUserCount(count(userMapper.selectCount(null)));
        vo.setRecentPosts(posts.size() > 5 ? posts.subList(0, 5) : posts);
        List<Comment> comments = commentMapper.selectList(
                new QueryWrapper<Comment>().orderByDesc("created_at").last("limit 5"));
        vo.setRecentComments(comments);
        return vo;
    }

    private long count(Long value) {
        return Objects.isNull(value) ? 0L : value;
    }
}
