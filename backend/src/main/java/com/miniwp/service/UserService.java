package com.miniwp.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.miniwp.common.BizException;
import com.miniwp.dto.UserSaveDTO;
import com.miniwp.entity.User;
import com.miniwp.mapper.UserMapper;
import com.miniwp.security.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.List;

@Service
public class UserService {

    private static final List<String> ROLES = Arrays.asList("ADMIN", "EDITOR", "AUTHOR");

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    public Page<User> page(int page, int size, String keyword) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like("username", keyword).or().like("nickname", keyword));
        }
        wrapper.orderByAsc("id");
        return userMapper.selectPage(new Page<>(page, size), wrapper);
    }

    public Long create(UserSaveDTO dto) {
        String username = dto.getUsername().trim();
        if (!StringUtils.hasText(dto.getPassword())) {
            throw new BizException("新建用户必须设置密码");
        }
        Long exists = userMapper.selectCount(new QueryWrapper<User>().eq("username", username));
        if (exists != null && exists > 0) {
            throw new BizException("登录名已存在");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(StringUtils.hasText(dto.getNickname()) ? dto.getNickname().trim() : username);
        user.setEmail(dto.getEmail() == null ? "" : dto.getEmail().trim());
        user.setAvatar("");
        user.setRole(normalizeRole(dto.getRole()));
        user.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        userMapper.insert(user);
        return user.getId();
    }

    public void update(Long id, UserSaveDTO dto) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        String role = normalizeRole(dto.getRole());
        Integer status = dto.getStatus() == null ? user.getStatus() : dto.getStatus();
        boolean wasActiveAdmin = "ADMIN".equals(user.getRole()) && Integer.valueOf(1).equals(user.getStatus());
        boolean willActiveAdmin = "ADMIN".equals(role) && Integer.valueOf(1).equals(status);
        if (wasActiveAdmin && !willActiveAdmin && countActiveAdmins() <= 1) {
            throw new BizException("至少需要保留一个可用的管理员账号");
        }
        User update = new User();
        update.setId(id);
        update.setNickname(dto.getNickname() == null ? user.getNickname() : dto.getNickname().trim());
        update.setEmail(dto.getEmail() == null ? user.getEmail() : dto.getEmail().trim());
        update.setRole(role);
        update.setStatus(status);
        if (StringUtils.hasText(dto.getPassword())) {
            update.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        userMapper.updateById(update);
    }

    public void remove(Long id) {
        if (id.equals(UserContext.get().getUid())) {
            throw new BizException("不能删除当前登录的账号");
        }
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        if ("ADMIN".equals(user.getRole()) && countActiveAdmins() <= 1) {
            throw new BizException("至少需要保留一个可用的管理员账号");
        }
        userMapper.deleteById(id);
    }

    private long countActiveAdmins() {
        Long count = userMapper.selectCount(new QueryWrapper<User>().eq("role", "ADMIN").eq("status", 1));
        return count == null ? 0 : count;
    }

    private String normalizeRole(String role) {
        String value = StringUtils.hasText(role) ? role.trim().toUpperCase() : "AUTHOR";
        if (!ROLES.contains(value)) {
            throw new BizException("角色只能是 ADMIN / EDITOR / AUTHOR");
        }
        return value;
    }
}
