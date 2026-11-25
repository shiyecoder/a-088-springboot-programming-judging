package com.oj.service;

import com.oj.entity.Menu;
import com.oj.mapper.MenuMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 菜单服务
 */
@Service
public class MenuService {

    @Autowired
    private MenuMapper menuMapper;

    /**
     * 查询菜单列表（管理页面用，要求12：隐藏“菜单管理”自身）
     */
    public List<Menu> listForManage() {
        List<Menu> all = menuMapper.selectAll();
        // 隐藏“菜单管理”选项（perms = system:menu）
        return all.stream()
                .filter(m -> !"system:menu".equals(m.getPerms()))
                .collect(Collectors.toList());
    }

    /** 查询全部菜单（分配菜单树用，同样隐藏菜单管理，要求12） */
    public List<Menu> treeForAssign() {
        List<Menu> all = menuMapper.selectAll().stream()
                .filter(m -> !"system:menu".equals(m.getPerms()))
                .collect(Collectors.toList());
        return buildTree(all);
    }

    /**
     * 根据角色标识动态获取菜单树（要求8：菜单按角色权限动态获取）
     * hidden=1 的菜单不在侧边栏展示（如菜单管理、个人信息）
     */
    public List<Menu> getMenusByRole(String roleKey) {
        List<Menu> menus = menuMapper.selectByRoleKey(roleKey).stream()
                .filter(m -> m.getHidden() == null || m.getHidden() == 0)
                // 要求12：侧边栏隐藏“菜单管理”
                .filter(m -> !"system:menu".equals(m.getPerms()))
                .collect(Collectors.toList());
        return buildTree(menus);
    }

    /** 构建树形结构 */
    private List<Menu> buildTree(List<Menu> menus) {
        List<Menu> roots = new ArrayList<>();
        for (Menu m : menus) {
            if (m.getParentId() == null || m.getParentId() == 0) {
                roots.add(m);
            }
        }
        for (Menu root : roots) {
            root.setChildren(menus.stream()
                    .filter(c -> root.getId().equals(c.getParentId()))
                    .collect(Collectors.toList()));
        }
        return roots;
    }

    public void add(Menu menu) {
        menu.setCreateTime(new Date());
        if (menu.getHidden() == null) menu.setHidden(0);
        if (menu.getParentId() == null) menu.setParentId(0L);
        menuMapper.insert(menu);
    }

    public void update(Menu menu) {
        menuMapper.update(menu);
    }

    public void delete(Long id) {
        menuMapper.deleteById(id);
    }
}
