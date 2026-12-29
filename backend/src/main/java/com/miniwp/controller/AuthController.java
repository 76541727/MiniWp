package com.miniwp.controller;

import com.miniwp.common.R;
import com.miniwp.dto.LoginDTO;
import com.miniwp.service.AuthService;
import com.miniwp.vo.LoginVO;
import com.miniwp.vo.UserInfoVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.Map;

/**
 * 登录相关接口，路径与返回结构对齐 soybean-admin 默认约定。
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public R<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return R.ok(authService.login(dto));
    }

    @GetMapping("/getUserInfo")
    public R<UserInfoVO> getUserInfo() {
        return R.ok(authService.currentUserInfo());
    }

    @PostMapping("/refreshToken")
    public R<LoginVO> refreshToken(@RequestBody Map<String, String> body) {
        return R.ok(authService.refresh(body.get("refreshToken")));
    }
}
