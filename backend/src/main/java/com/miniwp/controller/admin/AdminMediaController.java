package com.miniwp.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.miniwp.common.R;
import com.miniwp.entity.Media;
import com.miniwp.service.MediaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/admin/media")
public class AdminMediaController {

    @Autowired
    private MediaService mediaService;

    @GetMapping
    public R<Page<Media>> page(@RequestParam(defaultValue = "1") int page,
                               @RequestParam(defaultValue = "12") int size) {
        return R.ok(mediaService.page(Math.max(page, 1), Math.min(Math.max(size, 1), 100)));
    }

    @PostMapping("/upload")
    public R<Media> upload(@RequestPart("file") MultipartFile file) {
        return R.ok(mediaService.upload(file));
    }

    @DeleteMapping("/{id}")
    public R<Void> remove(@PathVariable Long id) {
        mediaService.remove(id);
        return R.ok();
    }
}
