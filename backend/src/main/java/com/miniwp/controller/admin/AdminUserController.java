package com.miniwp.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.miniwp.common.R;
import com.miniwp.dto.UserSaveDTO;
import com.miniwp.entity.User;
import com.miniwp.security.UserContext;
import com.miniwp.service.UserService;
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

@RestController
@RequestMapping("/admin/users")
public class AdminUserController {

    @Autowired
    private UserService userService;

    @GetMapping
    public R<Page<User>> page(@RequestParam(defaultValue = "1") int page,
                              @RequestParam(defaultValue = "10") int size,
                              @RequestParam(required = false) String keyword) {
        UserContext.requireAdmin();
        return R.ok(userService.page(Math.max(page, 1), Math.min(Math.max(size, 1), 100), keyword));
    }

    @PostMapping
    public R<Long> create(@Valid @RequestBody UserSaveDTO dto) {
        UserContext.requireAdmin();
        return R.ok(userService.create(dto));
    }

    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody UserSaveDTO dto) {
        UserContext.requireAdmin();
        // 编辑时登录名不可改，校验注解里的 @NotBlank 仍需通过，所以这里放宽处理
        userService.update(id, dto);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> remove(@PathVariable Long id) {
        UserContext.requireAdmin();
        userService.remove(id);
        return R.ok();
    }
}
