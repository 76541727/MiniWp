package com.miniwp.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.miniwp.common.BizException;
import com.miniwp.dto.LoginDTO;
import com.miniwp.entity.User;
import com.miniwp.mapper.UserMapper;
import com.miniwp.security.JwtUtil;
import com.miniwp.security.LoginUser;
import com.miniwp.security.UserContext;
import com.miniwp.vo.LoginVO;
import com.miniwp.vo.UserInfoVO;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.Date;

@Service
public class AuthService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    public LoginVO login(LoginDTO dto) {
        User user = userMapper.selectOne(new QueryWrapper<User>().eq("username", dto.getUserName()));
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BizException("用户名或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BizException("账号已被禁用，请联系管理员");
        }
        User update = new User();
        update.setId(user.getId());
        update.setLastLoginAt(new Date());
        userMapper.updateById(update);
        return issueToken(user);
    }

    public LoginVO refresh(String refreshToken) {
        if (!StringUtils.hasText(refreshToken)) {
            throw new BizException("缺少刷新令牌");
        }
        try {
            Claims claims = jwtUtil.parse(refreshToken);
            if (!JwtUtil.TYPE_REFRESH.equals(claims.get("type"))) {
                throw new BizException("8888", "登录已过期，请重新登录");
            }
            User user = userMapper.selectById(Long.valueOf(claims.getSubject()));
            if (user == null || user.getStatus() == null || user.getStatus() != 1) {
                throw new BizException("8888", "账号不可用，请重新登录");
            }
            return issueToken(user);
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            throw new BizException("8888", "登录已过期，请重新登录");
        }
    }

    public UserInfoVO currentUserInfo() {
        LoginUser loginUser = UserContext.get();
        User user = userMapper.selectById(loginUser.getUid());
        if (user == null) {
            throw new BizException("8888", "账号不存在，请重新登录");
        }
        UserInfoVO vo = new UserInfoVO();
        vo.setUserId(String.valueOf(user.getId()));
        vo.setUserName(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setRole(user.getRole());
        // 静态路由模式下，超级角色可访问全部菜单
        vo.setRoles(Collections.singletonList("ADMIN".equals(user.getRole()) ? "R_SUPER" : "R_ADMIN"));
        vo.setButtons(Collections.emptyList());
        return vo;
    }

    private LoginVO issueToken(User user) {
        String access = jwtUtil.createAccessToken(user.getId(), user.getUsername(), user.getRole());
        String refresh = jwtUtil.createRefreshToken(user.getId(), user.getUsername(), user.getRole());
        return new LoginVO(access, refresh);
    }
}
