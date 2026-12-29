package com.miniwp.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.miniwp.common.R;
import com.miniwp.service.CommentService;
import com.miniwp.vo.CommentVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/admin/comments")
public class AdminCommentController {

    @Autowired
    private CommentService commentService;

    @GetMapping
    public R<Page<CommentVO>> page(@RequestParam(defaultValue = "1") int page,
                                   @RequestParam(defaultValue = "10") int size,
                                   @RequestParam(required = false) String status,
                                   @RequestParam(required = false) Long postId,
                                   @RequestParam(required = false) String keyword) {
        return R.ok(commentService.adminPage(Math.max(page, 1), Math.min(Math.max(size, 1), 100), status, postId, keyword));
    }

    @PutMapping("/{id}/status")
    public R<Void> audit(@PathVariable Long id, @RequestBody Map<String, String> body) {
        commentService.audit(id, body.get("status"));
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> remove(@PathVariable Long id) {
        commentService.remove(id);
        return R.ok();
    }
}
