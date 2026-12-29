package com.miniwp.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.miniwp.common.BizException;
import com.miniwp.dto.TagDTO;
import com.miniwp.entity.Post;
import com.miniwp.entity.PostTag;
import com.miniwp.entity.Tag;
import com.miniwp.mapper.PostMapper;
import com.miniwp.mapper.PostTagMapper;
import com.miniwp.mapper.TagMapper;
import com.miniwp.vo.CategoryVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Service
public class TagService {

    @Autowired
    private TagMapper tagMapper;

    @Autowired
    private PostTagMapper postTagMapper;

    @Autowired
    private PostMapper postMapper;

    public List<CategoryVO> list() {
        List<Tag> tags = tagMapper.selectList(new QueryWrapper<Tag>().orderByAsc("id"));
        List<CategoryVO> result = new ArrayList<>();
        for (Tag tag : tags) {
            CategoryVO vo = new CategoryVO();
            BeanUtils.copyProperties(tag, vo);
            vo.setPostCount(countPosts(tag.getId()));
            result.add(vo);
        }
        return result;
    }

    public Long create(TagDTO dto) {
        Tag tag = new Tag();
        tag.setName(dto.getName().trim());
        String slug = StringUtils.hasText(dto.getSlug()) ? dto.getSlug().trim() : "tag-" + System.currentTimeMillis();
        checkSlug(slug, null);
        tag.setSlug(slug);
        tagMapper.insert(tag);
        return tag.getId();
    }

    public void update(Long id, TagDTO dto) {
        Tag tag = tagMapper.selectById(id);
        if (tag == null) {
            throw new BizException("标签不存在");
        }
        tag.setName(dto.getName().trim());
        if (StringUtils.hasText(dto.getSlug())) {
            String slug = dto.getSlug().trim();
            checkSlug(slug, id);
            tag.setSlug(slug);
        }
        tagMapper.updateById(tag);
    }

    public void remove(Long id) {
        Long used = postTagMapper.selectCount(new QueryWrapper<PostTag>().eq("tag_id", id));
        if (used != null && used > 0) {
            throw new BizException("还有 " + used + " 篇文章在使用该标签，请先取消关联");
        }
        postTagMapper.delete(new QueryWrapper<PostTag>().eq("tag_id", id));
        tagMapper.deleteById(id);
    }

    private int countPosts(Long tagId) {
        List<PostTag> relations = postTagMapper.selectList(new QueryWrapper<PostTag>().eq("tag_id", tagId));
        int count = 0;
        for (PostTag relation : relations) {
            Long published = postMapper.selectCount(new QueryWrapper<Post>().eq("id", relation.getPostId()).eq("status", "publish"));
            if (published != null && published > 0) {
                count++;
            }
        }
        return count;
    }

    private void checkSlug(String slug, Long excludeId) {
        if (!slug.matches("^[a-zA-Z0-9\\-_]+$")) {
            throw new BizException("别名只能包含字母、数字、中划线、下划线");
        }
        Tag exist = tagMapper.selectOne(new QueryWrapper<Tag>().eq("slug", slug).last("limit 1"));
        if (exist != null && !exist.getId().equals(excludeId)) {
            throw new BizException("别名「" + slug + "」已被占用");
        }
    }
}
