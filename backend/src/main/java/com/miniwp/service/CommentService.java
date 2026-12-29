package com.miniwp.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.miniwp.common.BizException;
import com.miniwp.dto.CommentSubmitDTO;
import com.miniwp.entity.Comment;
import com.miniwp.entity.Post;
import com.miniwp.entity.Setting;
import com.miniwp.mapper.CommentMapper;
import com.miniwp.mapper.PostMapper;
import com.miniwp.mapper.SettingMapper;
import com.miniwp.vo.CommentVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CommentService {

    public static final String PENDING = "pending";
    public static final String APPROVED = "approved";
    public static final String REJECTED = "rejected";

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private SettingMapper settingMapper;

    // ==================== 前台 ====================

    /** 返回已通过审核的评论树（根评论 + children 回复） */
    public List<CommentVO> publicTree(Long postId) {
        List<Comment> comments = commentMapper.selectList(new QueryWrapper<Comment>()
                .eq("post_id", postId).eq("status", APPROVED).orderByAsc("created_at"));
        List<CommentVO> roots = new ArrayList<>();
        Map<Long, CommentVO> map = new HashMap<>();
        for (Comment comment : comments) {
            CommentVO vo = toVo(comment);
            vo.setEmail(null);
            map.put(vo.getId(), vo);
        }
        for (CommentVO vo : map.values()) {
            CommentVO parent = vo.getParentId() == null || vo.getParentId() == 0 ? null : map.get(vo.getParentId());
            if (parent == null) {
                roots.add(vo);
            } else {
                parent.getChildren().add(vo);
            }
        }
        return roots;
    }

    @Transactional
    public Comment submit(CommentSubmitDTO dto, String ip, String userAgent) {
        Post post = postMapper.selectById(dto.getPostId());
        if (post == null || !"publish".equals(post.getStatus())) {
            throw new BizException("文章不存在或已下线，无法评论");
        }
        if (dto.getParentId() != null && dto.getParentId() > 0) {
            Comment parent = commentMapper.selectById(dto.getParentId());
            if (parent == null || !parent.getPostId().equals(dto.getPostId())) {
                throw new BizException("回复的评论不存在");
            }
        }
        boolean moderation = isModerationEnabled();
        Comment comment = new Comment();
        comment.setPostId(dto.getPostId());
        comment.setParentId(dto.getParentId() == null ? 0L : dto.getParentId());
        comment.setAuthor(dto.getAuthor().trim());
        comment.setEmail(dto.getEmail() == null ? "" : dto.getEmail().trim());
        comment.setContent(dto.getContent().trim());
        comment.setStatus(moderation ? PENDING : APPROVED);
        comment.setIp(ip == null ? "" : ip);
        comment.setUserAgent(userAgent == null ? "" : (userAgent.length() > 250 ? userAgent.substring(0, 250) : userAgent));
        commentMapper.insert(comment);
        if (!moderation) {
            postMapper.changeCommentCount(post.getId(), 1);
        }
        return comment;
    }

    // ==================== 管理端 ====================

    public Page<CommentVO> adminPage(int page, int size, String status, Long postId, String keyword) {
        QueryWrapper<Comment> wrapper = new QueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            wrapper.eq("status", status);
        }
        if (postId != null && postId > 0) {
            wrapper.eq("post_id", postId);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(w -> w.like("author", keyword.trim()).or().like("content", keyword.trim()));
        }
        wrapper.orderByDesc("created_at");
        Page<Comment> result = commentMapper.selectPage(new Page<>(page, size), wrapper);

        Map<Long, String> titleCache = new HashMap<>();
        List<CommentVO> vos = new ArrayList<>();
        for (Comment comment : result.getRecords()) {
            CommentVO vo = toVo(comment);
            if (!titleCache.containsKey(comment.getPostId())) {
                Post post = postMapper.selectById(comment.getPostId());
                titleCache.put(comment.getPostId(), post == null ? "（文章已删除）" : post.getTitle());
            }
            vo.setPostTitle(titleCache.get(comment.getPostId()));
            vos.add(vo);
        }
        Page<CommentVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(vos);
        return voPage;
    }

    @Transactional
    public void audit(Long id, String status) {
        if (!APPROVED.equals(status) && !REJECTED.equals(status) && !PENDING.equals(status)) {
            throw new BizException("审核状态不合法");
        }
        Comment comment = commentMapper.selectById(id);
        if (comment == null) {
            throw new BizException("评论不存在");
        }
        String old = comment.getStatus();
        if (status.equals(old)) {
            return;
        }
        Comment update = new Comment();
        update.setId(id);
        update.setStatus(status);
        commentMapper.updateById(update);

        if (!APPROVED.equals(old) && APPROVED.equals(status)) {
            postMapper.changeCommentCount(comment.getPostId(), 1);
        } else if (APPROVED.equals(old) && !APPROVED.equals(status)) {
            postMapper.changeCommentCount(comment.getPostId(), -1);
        }
    }

    @Transactional
    public void remove(Long id) {
        Comment comment = commentMapper.selectById(id);
        if (comment == null) {
            throw new BizException("评论不存在");
        }
        List<Comment> children = commentMapper.selectList(new QueryWrapper<Comment>().eq("parent_id", id));
        if (APPROVED.equals(comment.getStatus())) {
            postMapper.changeCommentCount(comment.getPostId(), -1);
        }
        for (Comment child : children) {
            if (APPROVED.equals(child.getStatus())) {
                postMapper.changeCommentCount(child.getPostId(), -1);
            }
            commentMapper.deleteById(child.getId());
        }
        commentMapper.deleteById(id);
    }

    // ==================== 内部 ====================

    private boolean isModerationEnabled() {
        Setting setting = settingMapper.selectOne(new QueryWrapper<Setting>().eq("setting_key", "comment_moderation"));
        return setting == null || !"0".equals(setting.getSettingValue());
    }

    private CommentVO toVo(Comment comment) {
        CommentVO vo = new CommentVO();
        BeanUtils.copyProperties(comment, vo);
        return vo;
    }
}
