package com.miniwp.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.miniwp.common.BizException;
import com.miniwp.dto.MenuDTO;
import com.miniwp.entity.Menu;
import com.miniwp.mapper.MenuMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MenuService {

    @Autowired
    private MenuMapper menuMapper;

    public List<Menu> list(boolean onlyEnabled) {
        QueryWrapper<Menu> wrapper = new QueryWrapper<>();
        if (onlyEnabled) {
            wrapper.eq("status", 1);
        }
        wrapper.orderByAsc("sort").orderByAsc("id");
        return menuMapper.selectList(wrapper);
    }

    public Long create(MenuDTO dto) {
        Menu menu = new Menu();
        menu.setTitle(dto.getTitle().trim());
        menu.setUrl(dto.getUrl().trim());
        menu.setTarget(dto.getTarget() == null || dto.getTarget().isEmpty() ? "_self" : dto.getTarget());
        menu.setSort(dto.getSort() == null ? 0 : dto.getSort());
        menu.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        menuMapper.insert(menu);
        return menu.getId();
    }

    public void update(Long id, MenuDTO dto) {
        Menu menu = menuMapper.selectById(id);
        if (menu == null) {
            throw new BizException("菜单不存在");
        }
        menu.setTitle(dto.getTitle().trim());
        menu.setUrl(dto.getUrl().trim());
        menu.setTarget(dto.getTarget() == null || dto.getTarget().isEmpty() ? "_self" : dto.getTarget());
        menu.setSort(dto.getSort() == null ? 0 : dto.getSort());
        menu.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        menuMapper.updateById(menu);
    }

    public void remove(Long id) {
        menuMapper.deleteById(id);
    }
}
