package com.miniwp.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.miniwp.common.BizException;
import com.miniwp.dto.CategoryDTO;
import com.miniwp.entity.Category;
import com.miniwp.entity.Post;
import com.miniwp.mapper.CategoryMapper;
import com.miniwp.mapper.PostMapper;
import com.miniwp.vo.CategoryVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Service
public class CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private PostMapper postMapper;

    public List<CategoryVO> list() {
        List<Category> categories = categoryMapper.selectList(
                new QueryWrapper<Category>().orderByAsc("sort").orderByAsc("id"));
        List<CategoryVO> result = new ArrayList<>();
        for (Category category : categories) {
            CategoryVO vo = new CategoryVO();
            BeanUtils.copyProperties(category, vo);
            vo.setPostCount(countPosts(category.getId()));
            result.add(vo);
        }
        return result;
    }

    public Long create(CategoryDTO dto) {
        Category category = new Category();
        category.setName(dto.getName().trim());
        String slug = StringUtils.hasText(dto.getSlug()) ? dto.getSlug().trim() : "cat-" + System.currentTimeMillis();
        checkSlug(slug, null);
        category.setSlug(slug);
        category.setDescription(dto.getDescription() == null ? "" : dto.getDescription().trim());
        category.setParentId(dto.getParentId() == null ? 0L : dto.getParentId());
        category.setSort(dto.getSort() == null ? 0 : dto.getSort());
        categoryMapper.insert(category);
        return category.getId();
    }

    public void update(Long id, CategoryDTO dto) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BizException("分类不存在");
        }
        category.setName(dto.getName().trim());
        if (StringUtils.hasText(dto.getSlug())) {
            String slug = dto.getSlug().trim();
            checkSlug(slug, id);
            category.setSlug(slug);
        }
        category.setDescription(dto.getDescription() == null ? "" : dto.getDescription().trim());
        category.setParentId(dto.getParentId() == null ? 0L : dto.getParentId());
        category.setSort(dto.getSort() == null ? 0 : dto.getSort());
        categoryMapper.updateById(category);
    }

    public void remove(Long id) {
        if (countPosts(id) > 0) {
            throw new BizException("该分类下还有文章，请先移走文章再删除");
        }
        Long children = categoryMapper.selectCount(new QueryWrapper<Category>().eq("parent_id", id));
        if (children != null && children > 0) {
            throw new BizException("该分类下还有子分类，请先处理子分类");
        }
        categoryMapper.deleteById(id);
    }

    private int countPosts(Long categoryId) {
        Long count = postMapper.selectCount(new QueryWrapper<Post>().eq("category_id", categoryId).eq("status", "publish"));
        return count == null ? 0 : count.intValue();
    }

    private void checkSlug(String slug, Long excludeId) {
        if (!slug.matches("^[a-zA-Z0-9\\-_]+$")) {
            throw new BizException("别名只能包含字母、数字、中划线、下划线");
        }
        Category exist = categoryMapper.selectOne(new QueryWrapper<Category>().eq("slug", slug).last("limit 1"));
        if (exist != null && !exist.getId().equals(excludeId)) {
            throw new BizException("别名「" + slug + "」已被占用");
        }
    }
}
