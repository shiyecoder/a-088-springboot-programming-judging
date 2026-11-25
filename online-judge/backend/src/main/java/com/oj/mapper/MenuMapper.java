package com.oj.mapper;

import com.oj.entity.Menu;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 菜单 Mapper
 */
public interface MenuMapper {

    /** 查询全部菜单（按排序） */
    List<Menu> selectAll();

    Menu selectById(@Param("id") Long id);

    int insert(Menu menu);

    int update(Menu menu);

    int deleteById(@Param("id") Long id);

    /** 根据角色标识查询菜单（动态菜单） */
    List<Menu> selectByRoleKey(@Param("roleKey") String roleKey);
}
