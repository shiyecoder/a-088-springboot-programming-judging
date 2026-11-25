package com.oj.controller;

import com.oj.common.PageResult;
import com.oj.common.Result;
import com.oj.common.UserContext;
import com.oj.entity.Menu;
import com.oj.service.MenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 菜单控制器
 */
@RestController
@RequestMapping("/api/menu")
public class MenuController {

    @Autowired
    private MenuService menuService;

    /** 当前用户的动态菜单（要求8） */
    @GetMapping("/nav")
    public Result<List<Menu>> nav() {
        return Result.success(menuService.getMenusByRole(UserContext.getRole()));
    }

    /** 菜单管理列表（要求12：隐藏菜单管理自身） */
    @GetMapping("/list")
    public Result<List<Menu>> list() {
        return Result.success(menuService.listForManage());
    }

    /** 分配菜单用的树（要求12：隐藏菜单管理） */
    @GetMapping("/tree")
    public Result<List<Menu>> tree() {
        return Result.success(menuService.treeForAssign());
    }

    @PostMapping
    public Result<Void> add(@RequestBody Menu menu) {
        menuService.add(menu);
        return Result.success("新增成功", null);
    }

    @PutMapping
    public Result<Void> update(@RequestBody Menu menu) {
        menuService.update(menu);
        return Result.success("修改成功", null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        menuService.delete(id);
        return Result.success("删除成功", null);
    }
}
