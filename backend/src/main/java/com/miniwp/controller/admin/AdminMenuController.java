package com.miniwp.controller.admin;

import com.miniwp.common.R;
import com.miniwp.dto.MenuDTO;
import com.miniwp.entity.Menu;
import com.miniwp.security.UserContext;
import com.miniwp.service.MenuService;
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
@RequestMapping("/admin/menus")
public class AdminMenuController {

    @Autowired
    private MenuService menuService;

    @GetMapping
    public R<List<Menu>> list() {
        return R.ok(menuService.list(false));
    }

    @PostMapping
    public R<Long> create(@Valid @RequestBody MenuDTO dto) {
        UserContext.requireAdmin();
        return R.ok(menuService.create(dto));
    }

    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody MenuDTO dto) {
        UserContext.requireAdmin();
        menuService.update(id, dto);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> remove(@PathVariable Long id) {
        UserContext.requireAdmin();
        menuService.remove(id);
        return R.ok();
    }
}
