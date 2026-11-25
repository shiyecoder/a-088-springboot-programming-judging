package com.oj.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.oj.common.PageResult;
import com.oj.entity.Role;
import com.oj.mapper.RoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 角色服务
 */
@Service
public class RoleService {

    @Autowired
    private RoleMapper roleMapper;

    public PageResult<Role> page(int pageNum, int pageSize, String roleName) {
        PageHelper.startPage(pageNum, pageSize);
        List<Role> list = roleMapper.selectList(roleName);
        PageInfo<Role> info = new PageInfo<>(list);
        return new PageResult<>(info.getTotal(), list);
    }

    /** 查询全部角色（下拉用） */
    public List<Role> listAll() {
        return roleMapper.selectList(null);
    }

    public void add(Role role) {
        role.setCreateTime(new Date());
        roleMapper.insert(role);
    }

    public void update(Role role) {
        roleMapper.update(role);
    }

    public void delete(Long id) {
        roleMapper.deleteRoleMenus(id);
        roleMapper.deleteById(id);
    }

    /** 查询角色已分配的菜单ID（要求8） */
    public List<Long> getMenuIds(Long roleId) {
        return roleMapper.selectMenuIdsByRoleId(roleId);
    }

    /** 为角色分配菜单（要求8） */
    @Transactional
    public void assignMenus(Long roleId, List<Long> menuIds) {
        roleMapper.deleteRoleMenus(roleId);
        if (menuIds != null && !menuIds.isEmpty()) {
            roleMapper.insertRoleMenus(roleId, menuIds);
        }
    }
}
