package com.miniwp.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.miniwp.common.R;
import com.miniwp.dto.CommentSubmitDTO;
import com.miniwp.entity.Menu;
import com.miniwp.service.CategoryService;
import com.miniwp.service.CommentService;
import com.miniwp.service.MenuService;
import com.miniwp.service.PostService;
import com.miniwp.service.SettingService;
import com.miniwp.service.TagService;
import com.miniwp.vo.CategoryVO;
import com.miniwp.vo.CommentVO;
import com.miniwp.vo.PostVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 前台 HTML5 页面使用的公开接口，无需登录。
 */
@RestController
@RequestMapping("/api/public")
public class PublicController {

    @Autowired
    private PostService postService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private TagService tagService;

    @Autowired
    private CommentService commentService;

    @Autowired
    private SettingService settingService;

    @Autowired
    private MenuService menuService;

    @GetMapping("/posts")
    public R<Page<PostVO>> posts(@RequestParam(defaultValue = "1") int page,
                                 @RequestParam(defaultValue = "6") int size,
                                 @RequestParam(required = false) String category,
                                 @RequestParam(required = false) String tag,
                                 @RequestParam(required = false) String keyword) {
        int safeSize = Math.min(Math.max(size, 1), 50);
        return R.ok(postService.publicPage(Math.max(page, 1), safeSize, category, tag, keyword));
    }

    @GetMapping("/posts/{slug}")
    public R<PostVO> postDetail(@PathVariable String slug) {
        return R.ok(postService.publicDetail(slug));
    }

    @GetMapping("/categories")
    public R<List<CategoryVO>> categories() {
        return R.ok(categoryService.list());
    }

    @GetMapping("/tags")
    public R<List<CategoryVO>> tags() {
        return R.ok(tagService.list());
    }

    @GetMapping("/comments")
    public R<List<CommentVO>> comments(@RequestParam Long postId) {
        return R.ok(commentService.publicTree(postId));
    }

    @PostMapping("/comments")
    public R<Map<String, Object>> submitComment(@Valid @RequestBody CommentSubmitDTO dto, HttpServletRequest request) {
        String ip = clientIp(request);
        String ua = request.getHeader("User-Agent");
        com.miniwp.entity.Comment comment = commentService.submit(dto, ip, ua);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", comment.getId());
        data.put("status", comment.getStatus());
        data.put("needAudit", "pending".equals(comment.getStatus()));
        return R.ok(data);
    }

    @GetMapping("/settings")
    public R<Map<String, String>> settings() {
        Map<String, String> all = settingService.all();
        Map<String, String> result = new LinkedHashMap<>();
        String[] publicKeys = {"site_title", "site_subtitle", "site_description", "site_keywords",
                "site_footer", "icp", "comment_moderation", "posts_per_page"};
        for (String key : publicKeys) {
            if (all.containsKey(key)) {
                result.put(key, all.get(key));
            }
        }
        return R.ok(result);
    }

    @GetMapping("/menus")
    public R<List<Menu>> menus() {
        return R.ok(menuService.list(true));
    }

    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.trim().isEmpty()) {
            int comma = forwarded.indexOf(',');
            return (comma > 0 ? forwarded.substring(0, comma) : forwarded).trim();
        }
        return request.getRemoteAddr();
    }
}
