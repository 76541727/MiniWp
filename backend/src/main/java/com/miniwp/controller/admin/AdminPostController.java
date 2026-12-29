package com.miniwp.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.miniwp.common.R;
import com.miniwp.dto.PostSaveDTO;
import com.miniwp.service.PostService;
import com.miniwp.vo.PostVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/admin/posts")
public class AdminPostController {

    @Autowired
    private PostService postService;

    @GetMapping
    public R<Page<PostVO>> page(@RequestParam(defaultValue = "1") int page,
                                @RequestParam(defaultValue = "10") int size,
                                @RequestParam(required = false) String keyword,
                                @RequestParam(required = false) String status,
                                @RequestParam(required = false) Long categoryId) {
        return R.ok(postService.adminPage(Math.max(page, 1), Math.min(Math.max(size, 1), 100), keyword, status, categoryId));
    }

    @GetMapping("/{id}")
    public R<PostVO> detail(@PathVariable Long id) {
        return R.ok(postService.adminDetail(id));
    }

    @PostMapping
    public R<Long> create(@Valid @RequestBody PostSaveDTO dto) {
        return R.ok(postService.save(null, dto));
    }

    @PutMapping("/{id}")
    public R<Long> update(@PathVariable Long id, @Valid @RequestBody PostSaveDTO dto) {
        return R.ok(postService.save(id, dto));
    }

    @PutMapping("/{id}/status")
    public R<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        postService.updateStatus(id, body.get("status"));
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> remove(@PathVariable Long id) {
        postService.remove(id);
        return R.ok();
    }
}
