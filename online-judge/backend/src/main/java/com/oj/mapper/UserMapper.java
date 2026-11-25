package com.oj.mapper;

import com.oj.entity.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户 Mapper
 */
public interface UserMapper {

    /** 根据用户名查询 */
    User selectByUsername(@Param("username") String username);

    /** 根据ID查询 */
    User selectById(@Param("id") Long id);

    /** 条件分页查询 */
    List<User> selectList(@Param("username") String username,
                          @Param("role") String role,
                          @Param("status") Integer status);

    /** 新增 */
    int insert(User user);

    /** 更新 */
    int update(User user);

    /** 删除 */
    int deleteById(@Param("id") Long id);

    /** 统计总用户数 */
    long countAll();

    /** 按角色统计 */
    long countByRole(@Param("role") String role);
}
