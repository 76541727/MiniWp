package com.miniwp.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.miniwp.common.BizException;
import com.miniwp.dto.PostSaveDTO;
import com.miniwp.entity.Category;
import com.miniwp.entity.Comment;
import com.miniwp.entity.Post;
import com.miniwp.entity.PostTag;
import com.miniwp.entity.Tag;
import com.miniwp.entity.User;
import com.miniwp.mapper.CategoryMapper;
import com.miniwp.mapper.CommentMapper;
import com.miniwp.mapper.PostMapper;
import com.miniwp.mapper.PostTagMapper;
import com.miniwp.mapper.TagMapper;
import com.miniwp.mapper.UserMapper;
import com.miniwp.security.LoginUser;
import com.miniwp.security.UserContext;
import com.miniwp.vo.PostVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PostService {

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private TagMapper tagMapper;

    @Autowired
    private PostTagMapper postTagMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private CommentMapper commentMapper;

    // ==================== 管理端 ====================

    public Page<PostVO> adminPage(int page, int size, String keyword, String status, Long categoryId) {
        LoginUser loginUser = UserContext.get();
        QueryWrapper<Post> wrapper = new QueryWrapper<>();
        if ("AUTHOR".equals(loginUser.getRole())) {
            wrapper.eq("author_id", loginUser.getUid());
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like("title", keyword).or().like("summary", keyword));
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq("status", status);
        }
        if (categoryId != null && categoryId > 0) {
            wrapper.eq("category_id", categoryId);
        }
        wrapper.orderByDesc("is_top").orderByDesc("created_at");
        Page<Post> result = postMapper.selectPage(new Page<>(page, size), wrapper);
        return toVoPage(result, true);
    }

    public PostVO adminDetail(Long id) {
        Post post = postMapper.selectById(id);
        if (post == null) {
            throw new BizException("文章不存在");
        }
        checkOwner(post);
        return toVoList(Collections.singletonList(post), true).get(0);
    }

    @Transactional
    public Long save(Long id, PostSaveDTO dto) {
        LoginUser loginUser = UserContext.get();
        boolean create = (id == null);
        Post post;
        if (create) {
            post = new Post();
            post.setAuthorId(loginUser.getUid());
            post.setViewCount(0);
            post.setCommentCount(0);
        } else {
            post = postMapper.selectById(id);
            if (post == null) {
                throw new BizException("文章不存在");
            }
            checkOwner(post);
        }

        post.setTitle(dto.getTitle().trim());
        post.setSummary(buildSummary(dto));
        post.setContent(dto.getContent() == null ? "" : dto.getContent());
        post.setCover(dto.getCover() == null ? "" : dto.getCover().trim());
        post.setCategoryId(dto.getCategoryId() == null ? 0L : dto.getCategoryId());

        String rawSlug = StringUtils.hasText(dto.getSlug()) ? dto.getSlug().trim() : null;
        if (rawSlug != null && !rawSlug.matches("^[a-zA-Z0-9\\-_]+$")) {
            throw new BizException("别名只能包含字母、数字、中划线、下划线");
        }
        boolean generated = false;
        if (rawSlug == null) {
            if (create) {
                rawSlug = "post-" + System.currentTimeMillis();
                generated = true;
            } else {
                rawSlug = post.getSlug();
            }
        }
        post.setSlug(ensureUniqueSlug(rawSlug, create ? null : post.getId(), generated));

        String status = StringUtils.hasText(dto.getStatus()) ? dto.getStatus() : "draft";
        if (!"draft".equals(status) && !"publish".equals(status)) {
            throw new BizException("文章状态只能是 draft 或 publish");
        }
        post.setStatus(status);
        post.setIsTop(dto.getIsTop() == null ? 0 : (dto.getIsTop() > 0 ? 1 : 0));
        if ("publish".equals(status) && post.getPublishedAt() == null) {
            post.setPublishedAt(new Date());
        }

        if (create) {
            postMapper.insert(post);
        } else {
            postMapper.updateById(post);
        }
        savePostTags(post.getId(), dto.getTagIds());
        return post.getId();
    }

    @Transactional
    public void updateStatus(Long id, String status) {
        if (!"draft".equals(status) && !"publish".equals(status)) {
            throw new BizException("文章状态只能是 draft 或 publish");
        }
        Post post = postMapper.selectById(id);
        if (post == null) {
            throw new BizException("文章不存在");
        }
        checkOwner(post);
        Post update = new Post();
        update.setId(id);
        update.setStatus(status);
        if ("publish".equals(status) && post.getPublishedAt() == null) {
            update.setPublishedAt(new Date());
        }
        postMapper.updateById(update);
    }

    @Transactional
    public void remove(Long id) {
        Post post = postMapper.selectById(id);
        if (post == null) {
            throw new BizException("文章不存在");
        }
        checkOwner(post);
        postMapper.deleteById(id);
        postTagMapper.delete(new QueryWrapper<PostTag>().eq("post_id", id));
        commentMapper.delete(new QueryWrapper<Comment>().eq("post_id", id));
    }

    // ==================== 前台公开接口 ====================

    public Page<PostVO> publicPage(int page, int size, String categorySlug, String tagSlug, String keyword) {
        QueryWrapper<Post> wrapper = new QueryWrapper<>();
        wrapper.eq("status", "publish");

        if (StringUtils.hasText(categorySlug)) {
            Category category = categoryMapper.selectOne(new QueryWrapper<Category>().eq("slug", categorySlug));
            if (category == null) {
                return emptyPage(page, size);
            }
            wrapper.eq("category_id", category.getId());
        }

        if (StringUtils.hasText(tagSlug)) {
            Tag tag = tagMapper.selectOne(new QueryWrapper<Tag>().eq("slug", tagSlug));
            if (tag == null) {
                return emptyPage(page, size);
            }
            List<PostTag> relations = postTagMapper.selectList(new QueryWrapper<PostTag>().eq("tag_id", tag.getId()));
            if (relations.isEmpty()) {
                return emptyPage(page, size);
            }
            wrapper.in("id", relations.stream().map(PostTag::getPostId).collect(Collectors.toList()));
        }

        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like("title", keyword).or().like("summary", keyword));
        }
        wrapper.orderByDesc("is_top").orderByDesc("published_at");

        Page<Post> result = postMapper.selectPage(new Page<>(page, size), wrapper);
        return toVoPage(result, false);
    }

    public PostVO publicDetail(String slug) {
        Post post = postMapper.selectOne(new QueryWrapper<Post>().eq("slug", slug).eq("status", "publish"));
        if (post == null) {
            throw new BizException("文章不存在或已下线");
        }
        postMapper.incrementView(post.getId());
        post.setViewCount((post.getViewCount() == null ? 0 : post.getViewCount()) + 1);
        return toVoList(Collections.singletonList(post), true).get(0);
    }

    // ==================== 内部方法 ====================

    private void checkOwner(Post post) {
        LoginUser loginUser = UserContext.get();
        if ("AUTHOR".equals(loginUser.getRole()) && !loginUser.getUid().equals(post.getAuthorId())) {
            throw new BizException("只能操作自己的文章");
        }
    }

    private String buildSummary(PostSaveDTO dto) {
        if (StringUtils.hasText(dto.getSummary())) {
            return dto.getSummary().trim();
        }
        if (!StringUtils.hasText(dto.getContent())) {
            return "";
        }
        String plain = dto.getContent().replaceAll("<[^>]+>", " ").replaceAll("\\s+", " ").trim();
        return plain.length() > 120 ? plain.substring(0, 120) : plain;
    }

    private String ensureUniqueSlug(String slug, Long excludeId, boolean generated) {
        Post exist = postMapper.selectOne(new QueryWrapper<Post>().eq("slug", slug).last("limit 1"));
        if (exist == null || exist.getId().equals(excludeId)) {
            return slug;
        }
        if (generated) {
            return slug + "-" + (int) (Math.random() * 9000 + 1000);
        }
        throw new BizException("别名「" + slug + "」已被其它文章占用，请换一个");
    }

    private void savePostTags(Long postId, List<Long> tagIds) {
        postTagMapper.delete(new QueryWrapper<PostTag>().eq("post_id", postId));
        if (tagIds == null || tagIds.isEmpty()) {
            return;
        }
        Set<Long> distinct = new LinkedHashSet<>(tagIds);
        for (Long tagId : distinct) {
            if (tagId != null) {
                postTagMapper.insert(new PostTag(postId, tagId));
            }
        }
    }

    private Page<PostVO> emptyPage(int page, int size) {
        Page<PostVO> result = new Page<>(page, size, 0);
        result.setRecords(new ArrayList<>());
        return result;
    }

    private Page<PostVO> toVoPage(Page<Post> page, boolean withContent) {
        Page<PostVO> result = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        result.setRecords(toVoList(page.getRecords(), withContent));
        return result;
    }

    private List<PostVO> toVoList(List<Post> records, boolean withContent) {
        List<PostVO> vos = new ArrayList<>();
        if (records == null || records.isEmpty()) {
            return vos;
        }
        Set<Long> categoryIds = new HashSet<>();
        Set<Long> authorIds = new HashSet<>();
        List<Long> postIds = new ArrayList<>();
        for (Post post : records) {
            if (post.getCategoryId() != null) {
                categoryIds.add(post.getCategoryId());
            }
            if (post.getAuthorId() != null) {
                authorIds.add(post.getAuthorId());
            }
            postIds.add(post.getId());
        }

        Map<Long, Category> categoryMap = new HashMap<>();
        if (!categoryIds.isEmpty()) {
            for (Category category : categoryMapper.selectBatchIds(categoryIds)) {
                categoryMap.put(category.getId(), category);
            }
        }
        Map<Long, User> userMap = new HashMap<>();
        if (!authorIds.isEmpty()) {
            for (User user : userMapper.selectBatchIds(authorIds)) {
                userMap.put(user.getId(), user);
            }
        }
        Map<Long, List<Tag>> postTagMap = new HashMap<>();
        List<PostTag> relations = postTagMapper.selectList(new QueryWrapper<PostTag>().in("post_id", postIds));
        if (!relations.isEmpty()) {
            Set<Long> tagIds = relations.stream().map(PostTag::getTagId).collect(Collectors.toSet());
            Map<Long, Tag> tagMap = new LinkedHashMap<>();
            for (Tag tag : tagMapper.selectBatchIds(tagIds)) {
                tagMap.put(tag.getId(), tag);
            }
            for (PostTag relation : relations) {
                Tag tag = tagMap.get(relation.getTagId());
                if (tag != null) {
                    postTagMap.computeIfAbsent(relation.getPostId(), k -> new ArrayList<>()).add(tag);
                }
            }
        }

        for (Post post : records) {
            PostVO vo = new PostVO();
            BeanUtils.copyProperties(post, vo);
            if (!withContent) {
                vo.setContent(null);
            }
            Category category = categoryMap.get(post.getCategoryId());
            if (category != null) {
                vo.setCategoryName(category.getName());
                vo.setCategorySlug(category.getSlug());
            }
            User author = userMap.get(post.getAuthorId());
            if (author != null) {
                vo.setAuthorName(StringUtils.hasText(author.getNickname()) ? author.getNickname() : author.getUsername());
            }
            vo.setTags(postTagMap.getOrDefault(post.getId(), new ArrayList<>()));
            vos.add(vo);
        }
        return vos;
    }
}
