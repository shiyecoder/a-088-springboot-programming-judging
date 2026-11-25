package com.oj.mapper;

import com.oj.entity.Role;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色 Mapper
 */
public interface RoleMapper {

    List<Role> selectList(@Param("roleName") String roleName);

    Role selectById(@Param("id") Long id);

    Role selectByKey(@Param("roleKey") String roleKey);

    int insert(Role role);

    int update(Role role);

    int deleteById(@Param("id") Long id);

    /** 删除角色菜单关联 */
    int deleteRoleMenus(@Param("roleId") Long roleId);

    /** 批量插入角色菜单关联 */
    int insertRoleMenus(@Param("roleId") Long roleId, @Param("menuIds") List<Long> menuIds);

    /** 查询角色已分配的菜单ID */
    List<Long> selectMenuIdsByRoleId(@Param("roleId") Long roleId);
}
