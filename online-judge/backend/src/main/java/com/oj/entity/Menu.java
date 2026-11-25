package com.oj.entity;

import lombok.Data;
import java.util.Date;
import java.util.ArrayList;
import java.util.List;

/**
 * 菜单实体
 */
@Data
public class Menu {
    private Long id;
    private Long parentId;        // 父菜单ID
    private String menuName;      // 菜单名称
    private String path;          // 路由路径
    private String component;     // 前端组件
    private String icon;          // 图标
    private String menuType;      // 类型 M目录 C菜单
    private String perms;         // 权限标识
    private Integer orderNum;     // 排序
    private Integer hidden;       // 是否隐藏 1隐藏 0显示
    private Date createTime;      // 创建时间
    /** 子菜单（非数据库字段，用于树形结构） */
    private List<Menu> children = new ArrayList<>();
}
