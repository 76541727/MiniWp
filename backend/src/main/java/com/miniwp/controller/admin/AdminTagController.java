package com.miniwp.controller.admin;

import com.miniwp.common.R;
import com.miniwp.dto.TagDTO;
import com.miniwp.service.TagService;
import com.miniwp.vo.CategoryVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/admin/tags")
public class AdminTagController {

    @Autowired
    private TagService tagService;

    @GetMapping
    public R<List<CategoryVO>> list() {
        return R.ok(tagService.list());
    }

    @PostMapping
    public R<Long> create(@Valid @RequestBody TagDTO dto) {
        return R.ok(tagService.create(dto));
    }

    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody TagDTO dto) {
        tagService.update(id, dto);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> remove(@PathVariable Long id) {
        tagService.remove(id);
        return R.ok();
    }
}
