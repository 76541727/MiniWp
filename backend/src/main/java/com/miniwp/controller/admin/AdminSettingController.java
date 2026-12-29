package com.miniwp.controller.admin;

import com.miniwp.common.R;
import com.miniwp.security.UserContext;
import com.miniwp.service.SettingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/admin/settings")
public class AdminSettingController {

    @Autowired
    private SettingService settingService;

    @GetMapping
    public R<Map<String, String>> all() {
        return R.ok(settingService.all());
    }

    @PutMapping
    public R<Map<String, String>> save(@RequestBody Map<String, String> body) {
        UserContext.requireAdmin();
        return R.ok(settingService.save(body));
    }
}
